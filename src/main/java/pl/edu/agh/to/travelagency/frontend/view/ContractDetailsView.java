package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class ContractDetailsView {

    private final ApiClient api;
    private final Label status;
    private ContractDetailsDto details;
    private final Runnable refreshContracts;
    private final Label information = new Label();
    private final TableView<OrderedServiceDto> table = ViewSupport.table("Brak zamówionych usług");

    public ContractDetailsView(ApiClient api, Label status, ContractDetailsDto details, Runnable refreshContracts) {
        this.api = api;
        this.status = status;
        this.details = details;
        this.refreshContracts = refreshContracts;
    }

    public void show() {
        ViewSupport.addColumn(table, "Usługa", OrderedServiceDto::service, 120);
        ViewSupport.addColumn(table, "Kategoria", OrderedServiceDto::category, 100);
        ViewSupport.addColumn(table, "Dostawca", OrderedServiceDto::provider, 100);
        ViewSupport.addColumn(table, "Ilość", s -> String.valueOf(s.quantity()), 60);
        ViewSupport.addColumn(table, "Data", s -> ViewSupport.format(s.serviceDate()), 90);
        ViewSupport.addColumn(table, "Cena", s -> ViewSupport.money(s.price()), 80);
        ViewSupport.addColumn(table, "Z portfela", s -> ViewSupport.money(s.walletCovered()), 90);
        ViewSupport.addColumn(table, "Do zapłaty", s -> ViewSupport.money(s.outOfPocket()), 90);
        ViewSupport.addColumn(table, "Dodatkowo płatna", s -> s.extraPaid() ? "Tak" : "Nie", 100);

        Button refresh = ViewSupport.button("Odśwież");
        Button add = ViewSupport.greenButton("Zamów usługę");
        refresh.setOnAction(e -> ViewSupport.execute("Pobieranie szczegółów", refresh,
                () -> api.getContractDetails(details.id()), this::update, status));
        add.setOnAction(e -> ViewSupport.execute("Pobieranie dostępnych usług", add,
                () -> api.getAvailableServices(details.id()), services -> DialogFactory.showOrderDialog(services).ifPresent(dto ->
                        ViewSupport.execute("Zamawianie usługi", add, () -> api.orderService(details.id(), dto), this::update, status)), status));
        if (api.canEdit()) ViewSupport.addDeleteColumn(table, OrderedServiceDto::service,
                service -> api.cancelService(details.id(), service.itemId()),
                () -> ViewSupport.execute("Pobieranie szczegółów", refresh, () -> api.getContractDetails(details.id()), this::update, status), status);

        information.setWrapText(true);
        VBox view = ViewSupport.createView("Szczegóły umowy", details.contractNumber(), table,
                api.canEdit() ? new Button[]{refresh, add} : new Button[]{refresh});
        view.getChildren().add(1, information);
        view.setPrefSize(1050, 550);
        update(details);
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Szczegóły umowy");
        dialog.getDialogPane().setContent(view);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.setResizable(true);
        dialog.showAndWait();
    }

    private void update(ContractDetailsDto result) {
        details = result;
        table.getItems().setAll(result.services());
        information.setText("Klient: " + result.client() + "   Agencja: " + result.agency() + "\n"
                + "Wypoczynek: " + result.offeringName() + " - " + result.location() + "   " + result.startDate() + " - " + result.endDate() + "\n"
                + "Uczestnicy: " + String.join(", ", result.participants()) + "\n"
                + "Kwota bazowa: " + ViewSupport.money(result.baseAmount()) + "   Dodatkowe usługi: " + ViewSupport.money(result.extraServicesAmount()) + "\n"
                + "Portfel: " + ViewSupport.money(result.walletLimit()) + "   Wykorzystano: " + ViewSupport.money(result.walletUsed()) + "   Pozostało: " + ViewSupport.money(result.walletRemaining()) + "\n"
                + "Łącznie: " + ViewSupport.money(result.totalAmount()) + "   Wpłacono: " + ViewSupport.money(result.paidAmount()) + "   Status: " + result.paymentStatus());
        refreshContracts.run();
    }
}
