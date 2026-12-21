package pl.edu.agh.to.travelagency.frontend;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

import javafx.stage.Stage;

import pl.edu.agh.to.travelagency.frontend.service.ApiClient;
import pl.edu.agh.to.travelagency.frontend.view.*;

public class MainApp extends Application {

    private final ApiClient apiClient = new ApiClient();

    private final Label statusLabel = new Label("Gotowy");

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane();

        tabs.getTabs().addAll(
                createTab("Agencje",
                        new AgencyView(apiClient, statusLabel).getView()),

                createTab("Osoby",
                        new PersonView(apiClient, statusLabel).getView()),

                createTab("Klienci",
                        new ClientView(apiClient, statusLabel).getView()),

                createTab("Usługi",
                        new ServiceView(apiClient, statusLabel).getView()),

                createTab("Cennik",
                        new PriceView(apiClient, statusLabel).getView()),

                createTab("Płatności",
                        new PaymentView(apiClient, statusLabel).getView()),

                createTab("Umowy",
                        new ContractView(apiClient, statusLabel).getView()),

                createTab("Wypoczynek",
                        new VacationView(apiClient, statusLabel).getView()),

                createTab("Opcje usług",
                        new ServiceOptionView(apiClient, statusLabel).getView())
        );

        statusLabel.setStyle("""
                -fx-font-size: 12px;
                -fx-text-fill: #64748B;
                """);

        BorderPane root = new BorderPane();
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
