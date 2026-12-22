package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.util.List;

public class VacationView {

    private final ApiClient api;
    private final Label status;
    private final TableView<VacationDto> table =
            ViewSupport.table("Brak wypoczynków");

    public VacationView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Nazwa", VacationDto::offeringName, 160);
        ViewSupport.addColumn(table, "Typ", VacationDto::type, 140);
        ViewSupport.addColumn(table, "Miejsce", VacationDto::location, 140);
        ViewSupport.addColumn(table, "Od", v -> ViewSupport.format(v.startDate()), 100);
        ViewSupport.addColumn(table, "Do", v -> ViewSupport.format(v.endDate()), 100);
        ViewSupport.addColumn(table, "Portfel", v -> ViewSupport.money(v.passengerWalletLimit()), 100);
        ViewSupport.addColumn(table, "Umowa", VacationDto::contractNumber, 100);

        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());

        Button add = ViewSupport.greenButton("Dodaj wypoczynek");
        Button edit = ViewSupport.button("Edytuj");
        add.setOnAction(e -> DialogFactory.showVacationDialog(null).ifPresent(dto ->
                ViewSupport.execute("Dodawanie wypoczynku", add, () -> api.addVacation(dto), result -> load(), status)));
        edit.setOnAction(e -> {
            VacationDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            DialogFactory.showVacationDialog(selected).ifPresent(dto ->
                    ViewSupport.execute("Edycja wypoczynku", edit, () -> api.updateVacation(selected.id(), dto), result -> load(), status));
        });
        if (api.canEdit()) ViewSupport.addDeleteColumn(table, VacationDto::offeringName,
                vacation -> api.deleteVacation(vacation.id()), this::load, status);

        load();

        return ViewSupport.createView(
                "Wypoczynek",
                "Lista dostępnych wypoczynków",
                table,
                api.canEdit() ? new Button[]{refresh, add, edit} : new Button[]{refresh}
        );
    }

    private void load() {
        ViewSupport.loadData(table, api::getVacations, "Wypoczynek", status);
    }
}
