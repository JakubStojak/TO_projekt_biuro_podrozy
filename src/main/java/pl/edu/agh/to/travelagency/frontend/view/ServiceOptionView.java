package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.dto.ServiceOptionDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class ServiceOptionView {

    private final ApiClient api;
    private final Label status;
    private final TableView<ServiceOptionDto> table = ViewSupport.table("Brak opcji usług");
    private final ComboBox<VacationType> type = new ComboBox<>();

    public ServiceOptionView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Opcja", ServiceOptionDto::option, 130);
        ViewSupport.addColumn(table, "Nazwa", ServiceOptionDto::name, 180);
        ViewSupport.addColumn(table, "Kategoria", ServiceOptionDto::category, 130);
        ViewSupport.addColumn(table, "Dostępność", ServiceOptionDto::availability, 130);
        ViewSupport.addColumn(table, "Limit dzienny", s -> String.valueOf(s.includedDailyLimit()), 100);
        ViewSupport.addColumn(table, "Dostawca", ServiceOptionDto::provider, 130);
        ViewSupport.addColumn(table, "Zewnętrzna", s -> s.external() ? "Tak" : "Nie", 100);
        type.getItems().addAll(VacationType.values());
        type.setValue(VacationType.ALL_INCLUSIVE);
        type.setOnAction(e -> load());
        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());
        VBox view = ViewSupport.createView("Opcje usług", "Dostępność usług według typu wypoczynku", table, refresh);
        view.getChildren().add(1, type);
        load();
        return view;
    }

    private void load() {
        VacationType selected = type.getValue();
        ViewSupport.loadData(table, () -> api.getServiceOptions(selected), "Opcje usług", status);
    }
}
