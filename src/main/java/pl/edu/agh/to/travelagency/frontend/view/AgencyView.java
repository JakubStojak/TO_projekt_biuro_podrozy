
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.frontend.model.AgencyDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class AgencyView {

    private final ApiClient api;
    private final Label status;
    private final TableView<AgencyDto> table =
            ViewSupport.table("Brak agencji");

    public AgencyView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Nazwa", AgencyDto::name, 160);
        ViewSupport.addColumn(table, "NIP", AgencyDto::taxId, 120);
        ViewSupport.addColumn(table, "E-mail", AgencyDto::email, 170);
        ViewSupport.addColumn(table, "Telefon", AgencyDto::phone, 120);
        ViewSupport.addColumn(table, "Adres", AgencyDto::address, 180);

        Button refresh = ViewSupport.button("Odśwież");
        Button add = ViewSupport.greenButton("Dodaj agencję");

        refresh.setOnAction(e -> load());

        add.setOnAction(e ->
                DialogFactory.showAgencyDialog().ifPresent(dto ->
                        ViewSupport.execute(
                                "Dodawanie agencji",
                                add,
                                () -> api.addAgency(dto),
                                result -> load(),
                                status
                        )
                )
        );

        ViewSupport.addDeleteColumn(
                table,
                AgencyDto::name,
                agency -> api.deleteAgency(agency.id()),
                this::load,
                status
        );

        load();

        return ViewSupport.createView(
                "Agencje",
                "Lista biur podróży",
                table,
                refresh,
                add
        );
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getAgencies, "Agencje", status
        );
    }
}
