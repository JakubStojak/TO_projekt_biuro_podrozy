package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.ContractOutputDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.text.NumberFormat;
import java.util.Locale;

public class ContractView {

    private final ApiClient api;
    private final javafx.scene.control.Label status;
    private final TableView<ContractOutputDto> table =
            ViewSupport.table("Brak zawartych umów");

    public ContractView(ApiClient api, javafx.scene.control.Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(
                table, "Numer umowy", ContractOutputDto::contractNumber, 140
        );
        ViewSupport.addColumn(
                table,
                "Typ wypoczynku",
                contract -> formatVacationType(contract.vacationType() == null ? null : contract.vacationType().name()),
                140
        );
        ViewSupport.addColumn(table, "Klient", ContractOutputDto::client, 160);
        ViewSupport.addColumn(
                table,
                "Uczestnicy",
                contract -> contract.participants() == null
                        ? ""
                        : String.join(", ", contract.participants()),
                220
        );
        ViewSupport.addColumn(
                table,
                "Kwota",
                contract -> formatMoney(contract.totalAmount()),
                130
        );

        Button refresh = ViewSupport.button("Odśwież");
        Button export = ViewSupport.greenButton("Eksportuj CSV");
        Button importButton = ViewSupport.greenButton("Importuj z CSV");

        refresh.setOnAction(e -> load());

        export.setOnAction(e ->
                ViewSupport.execute(
                        "Eksport CSV",
                        export,
                        api::exportCsv,
                        result -> ViewSupport.showInformation(
                                "Eksport CSV",
                                "Pliki CSV zostały zapisane w katalogu csv_data."
                        ),
                        status
                )
        );

        importButton.setOnAction(e ->
                ViewSupport.execute(
                        "Import CSV",
                        importButton,
                        api::importCsv,
                        result -> {
                            ViewSupport.showInformation(
                                    "Import CSV",
                                    "Dane zostały zaimportowane z katalogu csv_data."
                            );
                            load();
                        },
                        status
                )
        );

        load();

        return ViewSupport.createView(
                "Zawarte umowy",
                "Przegląd wszystkich zawartych umów",
                table,
                refresh,
                export,
                importButton
        );
    }

    private String formatVacationType(String type) {
        if (type == null) {
            return "";
        }

        return switch (type.toUpperCase(Locale.ROOT)) {
            case "SUMMER" -> "Letni";
            case "WINTER" -> "Zimowy";
            default -> type;
        };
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
                table, api::getContracts, "Umowy", status
        );
    }
}
