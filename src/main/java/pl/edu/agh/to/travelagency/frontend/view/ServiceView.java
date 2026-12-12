
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.frontend.model.TravelServiceDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class ServiceView {

    private final ApiClient api;
    private final Label status;
    private final TableView<TravelServiceDto> table =
            ViewSupport.table("Brak usług");

    public ServiceView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Nazwa", TravelServiceDto::name, 150);
        ViewSupport.addColumn(
                table, "Opis", TravelServiceDto::description, 220
        );
        ViewSupport.addColumn(
                table, "Kategoria", TravelServiceDto::category, 130
        );
        ViewSupport.addColumn(
                table,
                "Typ wypoczynku",
                TravelServiceDto::dedicatedVacationType,
                150
        );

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

        ViewSupport.addDeleteColumn(
                table,
                TravelServiceDto::name,
                service -> api.deleteService(service.id()),
                this::load,
                status
        );

        load();

        return ViewSupport.createView(
                "Usługi",
                "Usługi oferowane przez biuro podróży",
                table,
                refresh,
                add
        );
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getServices, "Usługi", status
        );
    }
}
