
package pl.edu.agh.to.travelagency.frontend;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import pl.edu.agh.to.travelagency.frontend.model.ContractDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MainApp extends Application {

    private final ApiClient apiClient = new ApiClient();

    private final TableView<ContractDto> table = new TableView<>();
    private final Label statusLabel = new Label();

    @Override
    public void start(Stage stage) {

        Label title = new Label("Zawarte umowy");
        title.setStyle("""
            -fx-font-size: 26px;
            -fx-font-weight: bold;
            -fx-text-fill: #1E293B;
            """);

        Label subtitle = new Label("Przegląd wszystkich zawartych umów");
        subtitle.setStyle("""
            -fx-font-size: 13px;
            -fx-text-fill: #64748B;
            """);

        VBox heading = new VBox(5, title, subtitle);

        createTable();

        Button refreshButton = new Button("Odśwież");
        refreshButton.setStyle("""
            -fx-background-color: #2563EB;
            -fx-text-fill: white;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-padding: 10px 20px;
            -fx-background-radius: 6px;
            -fx-cursor: hand;
            """);

        refreshButton.setOnAction(e -> loadContracts(refreshButton));

        Button exportButton = new Button("Eksportuj CSV");

        exportButton.setStyle("""
        -fx-background-color: #15803D;
        -fx-text-fill: white;
        -fx-font-size: 13px;
        -fx-font-weight: bold;
        -fx-padding: 10px 20px;
        -fx-background-radius: 6px;
        -fx-cursor: hand;
        """);

        exportButton.setOnAction(e -> exportCsv(exportButton));

        Button importButton = new Button("Importuj z CSV");

        importButton.setStyle("""
        -fx-background-color: #15803D;
        -fx-text-fill: white;
        -fx-font-size: 13px;
        -fx-font-weight: bold;
        -fx-padding: 10px 20px;
        -fx-background-radius: 6px;
        -fx-cursor: hand;
        """);

        importButton.setOnAction(e -> importCsv(importButton, refreshButton));

        HBox toolbar = new HBox();
        toolbar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        toolbar.getChildren().addAll(heading);
        toolbar.setSpacing(12);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(spacer, refreshButton, exportButton, importButton);

        statusLabel.setStyle("""
            -fx-font-size: 12px;
            -fx-text-fill: #64748B;
            """);

        VBox root = new VBox(22, toolbar, table, statusLabel);
        root.setStyle("""
            -fx-background-color: #F1F5F9;
            -fx-padding: 30px;
            """);

        VBox.setVgrow(table, Priority.ALWAYS);

        Scene scene = new Scene(root, 1100, 650);

        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/css/table.css")).toExternalForm()
        );

        stage.setTitle("Travel Agency");
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();

        loadContracts(refreshButton);
    }


    private void createTable() {

        TableColumn<ContractDto, String> numberColumn =
                new TableColumn<>("Numer umowy");

        numberColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().contractNumber()
                )
        );
        numberColumn.setMinWidth(130);

        TableColumn<ContractDto, String> typeColumn =
                new TableColumn<>("Typ wypoczynku");

        typeColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        formatVacationType(data.getValue().vacationType())
                )
        );
        typeColumn.setMinWidth(140);

        TableColumn<ContractDto, String> clientColumn =
                new TableColumn<>("Klient");

        clientColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().client()
                )
        );
        clientColumn.setMinWidth(160);

        TableColumn<ContractDto, String> participantsColumn =
                new TableColumn<>("Wszyscy uczestnicy");

        participantsColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().participants() == null
                                ? ""
                                : String.join(", ", data.getValue().participants())
                )
        );
        participantsColumn.setMinWidth(220);

        TableColumn<ContractDto, String> amountColumn =
                new TableColumn<>("Kwota");

        amountColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        NumberFormat.getCurrencyInstance(
                                Locale.forLanguageTag("pl-PL")
                        ).format(data.getValue().totalAmount())
                )
        );
        amountColumn.setMinWidth(130);
        amountColumn.setStyle("-fx-alignment: CENTER-RIGHT;");

        table.getColumns().setAll(List.of(
                numberColumn,
                typeColumn,
                clientColumn,
                participantsColumn,
                amountColumn
        ));

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPlaceholder(
                new Label("Brak zawartych umów")
        );

        table.setFixedCellSize(48);
        table.setStyle("""
            -fx-font-size: 13px;
            -fx-background-color: white;
            -fx-border-color: #E2E8F0;
            -fx-border-radius: 6px;
            -fx-background-radius: 6px;
            """);
    }

    private String formatVacationType(String type) {
        if (type == null) {
            return "";
        }

        return switch (type.toUpperCase(Locale.ROOT)) {
            case "SUMMER" -> "Letni";
            case "WINTER" -> "Zimowy";
            default -> type;
        };
    }


    private void loadContracts(Button refreshButton) {

        refreshButton.setDisable(true);
        statusLabel.setText("Pobieranie umów...");

        Task<List<ContractDto>> task = new Task<>() {
            @Override
            protected List<ContractDto> call() {
                return apiClient.getContracts();
            }
        };

        task.setOnSucceeded(e -> {
            table.getItems().setAll(task.getValue());
            statusLabel.setText(
                    "Liczba umów: " + task.getValue().size()
            );
            refreshButton.setDisable(false);
        });

        task.setOnFailed(e -> {
            statusLabel.setText("Nie udało się pobrać umów.");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Błąd połączenia");
            alert.setHeaderText("Nie udało się pobrać umów z API");
            alert.setContentText(
                    task.getException().getMessage()
            );
            alert.showAndWait();

            refreshButton.setDisable(false);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void exportCsv(Button exportButton) {

        exportButton.setDisable(true);
        statusLabel.setText("Eksportowanie plików CSV...");

        Task<String> task = new Task<>() {
            @Override
            protected String call() {
                return apiClient.exportCsv();
            }
        };

        task.setOnSucceeded(e -> {
            exportButton.setDisable(false);

            statusLabel.setText("Eksport CSV zakończony pomyślnie.");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Eksport CSV");
            alert.setHeaderText("Eksport zakończony");
            alert.setContentText(
                    "Pliki CSV zostały zapisane w katalogu csv_data."
            );
            alert.showAndWait();
        });

        task.setOnFailed(e -> {
            exportButton.setDisable(false);

            statusLabel.setText("Nie udało się wyeksportować danych.");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Błąd eksportu");
            alert.setHeaderText("Eksport CSV nie powiódł się");
            alert.setContentText(
                    task.getException().getMessage()
            );
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void importCsv(Button importButton, Button refreshButton) {

        importButton.setDisable(true);
        statusLabel.setText("Importowanie plików CSV...");

        Task<String> task = new Task<>() {
            @Override
            protected String call() {
                return apiClient.importCsv();
            }
        };

        task.setOnSucceeded(e -> {
            importButton.setDisable(false);

            statusLabel.setText("Import z CSV zakończony pomyślnie.");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Import CSV");
            alert.setHeaderText("Import zakończony");
            alert.setContentText(
                    "Dane zostały zaimportowane z katalogu csv_data."
            );
            alert.showAndWait();
            loadContracts(refreshButton);
        });

        task.setOnFailed(e -> {
            importButton.setDisable(false);

            statusLabel.setText("Nie udało się importować danych.");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Błąd importu");
            alert.setHeaderText("Import CSV nie powiódł się");
            alert.setContentText(
                    task.getException().getMessage()
            );
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
