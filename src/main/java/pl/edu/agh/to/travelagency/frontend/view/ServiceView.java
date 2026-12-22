
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.model.TravelService;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class ServiceView {

    private final ApiClient api;
    private final Label status;
    private final TableView<TravelService> table =
            ViewSupport.table("Brak usług");

    public ServiceView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Nazwa", TravelService::getName, 150);
        ViewSupport.addColumn(
                table, "Opis", TravelService::getDescription, 220
        );
        ViewSupport.addColumn(
                table, "Kategoria", TravelService::getCategory, 130
        );
        ViewSupport.addColumn(
                table,
                "Typ wypoczynku",
                TravelService::getDedicatedVacationType,
                150
        );

        ViewSupport.addColumn(table, "Dostawca", TravelService::getServiceProvider, 130);
        ViewSupport.addColumn(table, "Opcja", TravelService::getServiceOption, 130);

        Button refresh = ViewSupport.button("Odśwież");
        Button add = ViewSupport.greenButton("Dodaj usługę");

        refresh.setOnAction(e -> load());

        add.setOnAction(e ->
                DialogFactory.showServiceDialog().ifPresent(dto ->
                        ViewSupport.execute(
                                "Dodawanie usługi",
                                add,
                                () -> api.addService(dto),
                                result -> load(),
                                status
                        )
                )
        );

        Button edit = ViewSupport.button("Edytuj");
        edit.setOnAction(e -> {
            TravelService selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            DialogFactory.showServiceDialog(selected).ifPresent(request ->
                    ViewSupport.execute(
                            "Edycja usługi", edit,
                            () -> api.updateService(selected.getId(), request),
                            result -> load(), status
                    )
            );
        });

        if (api.canEdit()) ViewSupport.addDeleteColumn(
                table,
                TravelService::getName,
                service -> api.deleteService(service.getId()),
                this::load,
                status
        );

        load();

        return ViewSupport.createView(
                "Usługi",
                "Usługi oferowane przez biuro podróży",
                table,
                api.canEdit() ? new Button[]{refresh, add, edit} : new Button[]{refresh}
        );
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getServices, "Usługi", status
        );
    }
}
