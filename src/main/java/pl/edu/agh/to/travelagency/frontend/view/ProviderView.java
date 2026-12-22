package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.security.UserRole;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.ServiceProvider;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class ProviderView {

    private final ApiClient api;
    private final Label status;
    private final TableView<ProviderOrderDto> table = ViewSupport.table("Brak zamówień");
    private final ComboBox<ProviderDto> provider = DialogFactory.choices(java.util.List.of(), null, p -> p.displayName() + " (" + p.orders() + ")");

    public ProviderView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Numer umowy", ProviderOrderDto::contractNumber, 110);
        ViewSupport.addColumn(table, "Klient", ProviderOrderDto::client, 120);
        ViewSupport.addColumn(table, "Uczestnicy", p -> String.valueOf(p.participants()), 80);
        ViewSupport.addColumn(table, "Usługa", ProviderOrderDto::service, 130);
        ViewSupport.addColumn(table, "Ilość", p -> String.valueOf(p.quantity()), 70);
        ViewSupport.addColumn(table, "Od", p -> ViewSupport.format(p.dateFrom()), 95);
        ViewSupport.addColumn(table, "Do", p -> ViewSupport.format(p.dateTo()), 95);
        ViewSupport.addColumn(table, "Miejsce", ProviderOrderDto::location, 120);
        ViewSupport.addColumn(table, "Typ", ProviderOrderDto::vacationType, 130);
        ViewSupport.addColumn(table, "W pakiecie", p -> p.includedInPackage() ? "Tak" : "Nie", 90);
        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());
        VBox view = ViewSupport.createView("Zamówienia dostawców", "Lista zamówionych usług", table, refresh);
        if (api.getUser().role() == UserRole.PROVIDER) {
            view.getChildren().add(1, new Label(api.getUser().displayName()));
            load();
        } else {
            view.getChildren().add(1, provider);
            provider.setOnAction(e -> load());
            ViewSupport.execute("Pobieranie dostawców", refresh, api::getProviders, providers -> {
                provider.getItems().setAll(providers);
                if (!providers.isEmpty()) provider.getSelectionModel().selectFirst();
            }, status);
        }
        return view;
    }

    private void load() {
        ServiceProvider selected = api.getUser().role() == UserRole.PROVIDER ? api.getUser().provider()
                : provider.getValue() == null ? null : provider.getValue().provider();
        if (selected != null) ViewSupport.loadData(table, () -> api.getProviderOrders(selected), "Zamówienia", status);
    }
}
