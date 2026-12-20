
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.frontend.model.PaymentDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.text.NumberFormat;
import java.util.Locale;

public class PaymentView {

    private final ApiClient api;
    private final javafx.scene.control.Label status;
    private final TableView<PaymentDto> table =
            ViewSupport.table("Brak płatności");

    public PaymentView(ApiClient api, javafx.scene.control.Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(
                table, "Numer umowy", PaymentDto::contractNumber, 150
        );
        ViewSupport.addColumn(
                table,
                "Kwota całkowita",
                payment -> formatMoney(payment.totalAmount()),
                150
        );
        ViewSupport.addColumn(
                table,
                "Wpłacono",
                payment -> formatMoney(payment.paidAmount()),
                130
        );
        ViewSupport.addColumn(
                table,
                "Termin płatności",
                payment -> payment.dueDate() == null
                        ? ""
                        : payment.dueDate().toString(),
                140
        );
        ViewSupport.addColumn(table, "Status", PaymentDto::status, 130);

        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());

        load();

        return ViewSupport.createView(
                "Płatności",
                "Zestawienie płatności za zawarte umowy",
                table,
                refresh
        );
    }

    private String formatMoney(java.math.BigDecimal amount) {
        return amount == null
                ? ""
                : NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pl-PL")
        ).format(amount);
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getPayments, "Płatności", status
        );
    }
}
