package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.TravelService;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.util.List;

public class PriceView {

    private final ApiClient api;
    private final Label status;
    private final TableView<PriceDetailsDto> table =
            ViewSupport.table("Brak cen");

    public PriceView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Agencja", PriceDetailsDto::agency, 130);
        ViewSupport.addColumn(table, "Usługa", PriceDetailsDto::service, 130);
        ViewSupport.addColumn(table, "Typ", PriceDetailsDto::vacationType, 125);
        ViewSupport.addColumn(table, "Cena", v -> ViewSupport.money(v.unitPrice()), 90);
        ViewSupport.addColumn(table, "Dostępność", PriceDetailsDto::availability, 100);
        ViewSupport.addColumn(table, "Limit dzienny", v -> String.valueOf(v.includedDailyLimit()), 90);
        ViewSupport.addColumn(table, "Od", v -> ViewSupport.format(v.validFrom()), 90);
        ViewSupport.addColumn(table, "Do", v -> ViewSupport.format(v.validTo()), 90);

        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());

        Button add = ViewSupport.greenButton("Dodaj cenę");
        Button edit = ViewSupport.button("Edytuj");
        add.setOnAction(e -> ViewSupport.execute("Pobieranie agencji i usług", add,
                () -> new PriceData(api.getAgencies(), api.getServices()), data ->
                        DialogFactory.showPriceDialog(null, data.agencies(), data.services()).ifPresent(dto ->
                                ViewSupport.execute("Dodawanie ceny", add, () -> api.addPrice(dto), result -> load(), status)), status));
        edit.setOnAction(e -> {
            PriceDetailsDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            DialogFactory.showPriceDialog(selected, List.of(), List.of()).ifPresent(dto ->
                    ViewSupport.execute("Edycja ceny", edit, () -> api.updatePrice(selected.id(), dto), result -> load(), status));
        });
        if (api.canEdit()) ViewSupport.addDeleteColumn(table, PriceDetailsDto::service,
                price -> api.deletePrice(price.id()), this::load, status);

        load();

        return ViewSupport.createView(
                "Cennik",
                "Ceny usług i pakietów",
                table,
                api.canEdit() ? new Button[]{refresh, add, edit} : new Button[]{refresh}
        );
    }

    private void load() {
        ViewSupport.loadData(table, api::getPriceDetails, "Cennik", status);
    }

    private record PriceData(List<AgencyDto> agencies, List<TravelService> services) {}
}
