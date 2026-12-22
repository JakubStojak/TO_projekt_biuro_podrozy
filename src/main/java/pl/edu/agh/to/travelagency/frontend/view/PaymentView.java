package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class PaymentView {

    private final ApiClient api;
    private final Label status;
    private final TableView<AccountingEntryDto> table = ViewSupport.table("Brak płatności");
    private final Label summary = new Label();
    private final Button refresh = ViewSupport.button("Odśwież");

    public PaymentView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Numer umowy", AccountingEntryDto::contractNumber, 110);
        ViewSupport.addColumn(table, "Klient", AccountingEntryDto::client, 130);
        ViewSupport.addColumn(table, "Kwota bazowa", p -> ViewSupport.money(p.baseAmount()), 100);
        ViewSupport.addColumn(table, "Usługi dodatkowe", p -> ViewSupport.money(p.extraServicesAmount()), 105);
        ViewSupport.addColumn(table, "Z portfela", p -> ViewSupport.money(p.walletCoveredAmount()), 90);
        ViewSupport.addColumn(table, "Kwota całkowita", p -> ViewSupport.money(p.totalAmount()), 100);
        ViewSupport.addColumn(table, "Wpłacono", p -> ViewSupport.money(p.paidAmount()), 90);
        ViewSupport.addColumn(table, "Pozostało", p -> ViewSupport.money(p.remainingAmount()), 90);
        ViewSupport.addColumn(table, "Termin", p -> ViewSupport.format(p.dueDate()), 95);
        ViewSupport.addColumn(table, "Status", p -> p.status() + (p.overdue() ? " (po terminie)" : ""), 120);

        Button payment = ViewSupport.greenButton("Zarejestruj wpłatę");
        Button history = ViewSupport.button("Historia wpłat");
        refresh.setOnAction(e -> load());
        payment.setOnAction(e -> {
            AccountingEntryDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            DialogFactory.showPaymentDialog().ifPresent(dto -> ViewSupport.execute("Rejestracja wpłaty", payment,
                    () -> api.registerPayment(selected.contractId(), dto), result -> load(), status));
        });
        history.setOnAction(e -> {
            AccountingEntryDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            ViewSupport.execute("Pobieranie historii wpłat", history, () -> api.getPaymentHistory(selected.contractId()), records -> {
                TableView<PaymentRecordDto> historyTable = ViewSupport.table("Brak wpłat");
                ViewSupport.addColumn(historyTable, "Kwota", p -> ViewSupport.money(p.amount()), 130);
                ViewSupport.addColumn(historyTable, "Data wpłaty", p -> ViewSupport.format(p.paymentDate()), 130);
                ViewSupport.addColumn(historyTable, "Uwagi", PaymentRecordDto::note, 200);
                historyTable.getItems().setAll(records);
                Dialog<Void> dialog = new Dialog<>();
                dialog.setTitle("Historia wpłat - " + selected.contractNumber());
                dialog.getDialogPane().setContent(historyTable);
                dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
                dialog.showAndWait();
            }, status);
        });
        summary.setWrapText(true);
        VBox view = ViewSupport.createView("Płatności", "Zestawienie płatności za zawarte umowy", table, refresh, history, payment);
        view.getChildren().add(1, summary);
        load();
        return view;
    }

    private void load() {
        ViewSupport.execute("Pobieranie płatności", refresh, () -> new PaymentData(api.getAccountingEntries(), api.getAccountingSummary()), data -> {
            table.getItems().setAll(data.entries());
            AccountingSummaryDto s = data.summary();
            summary.setText("Umowy: " + s.contracts() + "   Należności: " + ViewSupport.money(s.totalDue())
                    + "   Wpłacono: " + ViewSupport.money(s.totalPaid()) + "   Pozostało: " + ViewSupport.money(s.totalRemaining())
                    + "\nPo terminie: " + s.overdueContracts() + " (" + ViewSupport.money(s.overdueAmount()) + ")   Z portfela: " + ViewSupport.money(s.walletCoveredTotal()));
        }, status);
    }

    private record PaymentData(java.util.List<AccountingEntryDto> entries, AccountingSummaryDto summary) {}
}
