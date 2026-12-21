package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.util.List;
import java.time.LocalDate;

public class ContractView {

    private final ApiClient api;
    private final Label status;
    private final TableView<ContractSummaryDto> table =
            ViewSupport.table("Brak zawartych umów");

    public ContractView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Numer umowy", ContractSummaryDto::contractNumber, 110);
        ViewSupport.addColumn(table, "Typ wypoczynku", ContractSummaryDto::vacationType, 140);
        ViewSupport.addColumn(table, "Klient", ContractSummaryDto::client, 130);
        ViewSupport.addColumn(table, "Uczestnicy", c -> c.participants() == null ? "" : String.join(", ", c.participants()), 150);
        ViewSupport.addColumn(table, "Agencja", ContractSummaryDto::agency, 110);
        ViewSupport.addColumn(table, "Kwota", c -> ViewSupport.money(c.totalAmount()), 100);
        ViewSupport.addColumn(table, "Status", ContractSummaryDto::status, 90);
        ViewSupport.addColumn(table, "Płatność", ContractSummaryDto::paymentStatus, 90);

        Button refresh = ViewSupport.button("Odśwież");
        Button add = ViewSupport.greenButton("Dodaj umowę");
        Button edit = ViewSupport.button("Edytuj");
        Button details = ViewSupport.button("Szczegóły");
        Button export = ViewSupport.greenButton("Eksportuj CSV");
        Button importButton = ViewSupport.greenButton("Importuj z CSV");

        refresh.setOnAction(e -> load());
        add.setOnAction(e -> ViewSupport.execute("Pobieranie danych umowy", add,
                () -> new ContractData(api.getClients(), api.getAgencies(), api.getVacations(), api.getPersons(), api.getPriceDetails()),
                data -> DialogFactory.showContractDialog(data.clients(), data.agencies(), data.vacations(), data.persons(), data.prices()).ifPresent(dto ->
                        ViewSupport.execute("Dodawanie umowy", add, () -> api.addContract(dto), result -> load(), status)), status));
        edit.setOnAction(e -> {
            ContractSummaryDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            ViewSupport.execute("Pobieranie danych umowy", edit, () -> new EditData(api.getContractDetails(selected.id()), api.getPersons(),
                    api.getAccountingEntries().stream().filter(p -> p.contractId().equals(selected.id())).map(AccountingEntryDto::dueDate).filter(java.util.Objects::nonNull).findFirst().orElse(null)),
                    data -> DialogFactory.showContractEditDialog(selected, data.details(), data.dueDate(), data.persons()).ifPresent(dto ->
                            ViewSupport.execute("Edycja umowy", edit, () -> api.updateContract(selected.id(), dto), result -> load(), status)), status);
        });
        details.setOnAction(e -> {
            ContractSummaryDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            ViewSupport.execute("Pobieranie szczegółów", details, () -> api.getContractDetails(selected.id()),
                    result -> new ContractDetailsView(api, status, result, this::load).show(), status);
        });
        export.setOnAction(e -> ViewSupport.execute("Eksport CSV", export, api::exportCsv,
                result -> ViewSupport.showInformation("Eksport CSV", "Pliki CSV zostały zapisane w katalogu csv_data."), status));
        importButton.setOnAction(e -> ViewSupport.execute("Import CSV", importButton, api::importCsv, result -> {
            ViewSupport.showInformation("Import CSV", "Dane zostały zaimportowane z katalogu csv_data.");
            load();
        }, status));

        if (api.canEdit()) ViewSupport.addDeleteColumn(table, ContractSummaryDto::contractNumber,
                contract -> api.deleteContract(contract.id()), this::load, status);
        load();

        VBox view = ViewSupport.createView("Zawarte umowy", "Przegląd wszystkich zawartych umów", table,
                api.canEdit() ? new Button[]{refresh, add, edit, details} : new Button[]{refresh, details});
        if (api.canEdit()) {
            javafx.scene.layout.HBox csv = new javafx.scene.layout.HBox(10, export, importButton);
            view.getChildren().add(1, csv);
        }
        return view;
    }

    private void load() {
        ViewSupport.loadData(table, api::getContractSummaries, "Umowy", status);
    }

    private record ContractData(List<ClientDto> clients, List<AgencyDto> agencies, List<VacationDto> vacations, List<PersonDto> persons, List<PriceDetailsDto> prices) {}
    private record EditData(ContractDetailsDto details, List<PersonDto> persons, LocalDate dueDate) {}
}
