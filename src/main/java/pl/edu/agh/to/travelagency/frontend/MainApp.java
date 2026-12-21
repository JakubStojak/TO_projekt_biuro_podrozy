package pl.edu.agh.to.travelagency.frontend;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.stage.Stage;

import pl.edu.agh.to.travelagency.security.UserRole;
import pl.edu.agh.to.travelagency.dto.UserDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;
import pl.edu.agh.to.travelagency.frontend.view.*;

public class MainApp extends Application {

    private final ApiClient apiClient = new ApiClient();
    private final Label statusLabel = new Label("Gotowy");
    private final TabPane tabs = new TabPane();

    @Override
    public void start(Stage stage) {
        UserDto office = apiClient.getUser();
        ComboBox<UserDto> users = DialogFactory.choices(java.util.List.of(office), office, UserDto::displayName);
        Button refreshUsers = ViewSupport.button("Odśwież użytkowników");
        users.setOnAction(e -> {
            if (users.getValue() != null) showTabs(new ApiClient(users.getValue()));
        });
        refreshUsers.setOnAction(e -> ViewSupport.execute("Pobieranie użytkowników", refreshUsers, apiClient::getUsers, list -> {
            UserDto selected = users.getValue();
            users.getItems().setAll(list);
            users.setValue(list.contains(selected) ? selected : list.stream().findFirst().orElse(office));
        }, statusLabel));
        HBox userBar = new HBox(10, new Label("Użytkownik:"), users, refreshUsers);
        userBar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        showTabs(apiClient);
        refreshUsers.fire();

        statusLabel.setStyle("""
                -fx-font-size: 12px;
                -fx-text-fill: #64748B;
                """);

        BorderPane root = new BorderPane();
        root.setTop(userBar);
        BorderPane.setMargin(userBar, new Insets(0, 0, 12, 0));
        root.setCenter(tabs);
        root.setBottom(statusLabel);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #F1F5F9;");

        BorderPane.setMargin(statusLabel, new Insets(12, 0, 0, 4));
        Scene scene = new Scene(root, 1200, 750);
        stage.setTitle("Travel Agency");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    private void showTabs(ApiClient api) {
        tabs.getTabs().clear();
        if (api.getUser().role() == UserRole.PROVIDER) {
            tabs.getTabs().add(createTab("Zamówienia", new ProviderView(api, statusLabel).getView()));
            return;
        }
        tabs.getTabs().addAll(
                createTab("Agencje", new AgencyView(api, statusLabel).getView()),
                createTab("Osoby", new PersonView(api, statusLabel).getView()),
                createTab("Klienci", new ClientView(api, statusLabel).getView()),
                createTab("Usługi", new ServiceView(api, statusLabel).getView()),
                createTab("Cennik", new PriceView(api, statusLabel).getView()),
                createTab("Płatności", new PaymentView(api, statusLabel).getView()),
                createTab("Umowy", new ContractView(api, statusLabel).getView()),
                createTab("Wypoczynek", new VacationView(api, statusLabel).getView()),
                createTab("Opcje usług", new ServiceOptionView(api, statusLabel).getView()),
                createTab("Dostawcy", new ProviderView(api, statusLabel).getView())
        );
    }

    private Tab createTab(String name, VBox content) {
        Tab tab = new Tab(name);
        tab.setClosable(false);
        tab.setContent(content);
        return tab;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
