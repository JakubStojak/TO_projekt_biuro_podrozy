package pl.edu.agh.to.travelagency.frontend.view;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ViewSupport {

    private ViewSupport() {}

    public static final String BUTTON_STYLE = """
            -fx-background-color: #2563EB;
            -fx-text-fill: white;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-padding: 9px 16px;
            -fx-background-radius: 6px;
            -fx-cursor: hand;
            """;

    public static final String GREEN_BUTTON_STYLE = """
            -fx-background-color: #15803D;
            -fx-text-fill: white;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-padding: 9px 16px;
            -fx-background-radius: 6px;
            -fx-cursor: hand;
            """;

    public static Button button(String text) {
        Button button = new Button(text);
        button.setStyle(BUTTON_STYLE);
        return button;
    }

    public static Button greenButton(String text) {
        Button button = new Button(text);
        button.setStyle(GREEN_BUTTON_STYLE);
        return button;
    }

    public static <T> TableView<T> table(String placeholder) {
        TableView<T> table = new TableView<>();
        table.setPlaceholder(new Label(placeholder));
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
        table.setFixedCellSize(45);
        table.setStyle("""
                -fx-font-size: 13px;
                -fx-background-color: white;
                -fx-border-color: #E2E8F0;
                -fx-border-radius: 6px;
                -fx-background-radius: 6px;
                """);
        return table;
    }

    public static <T> void addColumn(
            TableView<T> table,
            String title,
            Function<T, ?> valueProvider,
            double minWidth
    ) {
        TableColumn<T, String> column = new TableColumn<>(title);

        column.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        java.util.Objects.toString(valueProvider.apply(data.getValue()), "")
                )
        );

        column.setMinWidth(minWidth);
        table.getColumns().add(column);
    }

    public static VBox createView(
            String title,
            String subtitle,
            TableView<?> table,
            Button... buttons
    ) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("""
                -fx-font-size: 24px;
                -fx-font-weight: bold;
                -fx-text-fill: #1E293B;
                """);

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setStyle("""
                -fx-font-size: 13px;
                -fx-text-fill: #64748B;
                """);

        VBox heading = new VBox(5, titleLabel, subtitleLabel);

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(heading, spacer);
        toolbar.getChildren().addAll(buttons);

        VBox root = new VBox(20, toolbar, table);
        root.setPadding(new Insets(15));
        VBox.setVgrow(table, Priority.ALWAYS);

        return root;
    }

    public static <T> void loadData(
            TableView<T> table,
            Callable<java.util.List<T>> loader,
            String resourceName,
            Label statusLabel
    ) {
        statusLabel.setText("Pobieranie danych: " + resourceName + "...");

        Task<java.util.List<T>> task = new Task<>() {
            @Override
            protected java.util.List<T> call() throws Exception {
                return loader.call();
            }
        };

        task.setOnSucceeded(event -> {
            table.getItems().setAll(task.getValue());
            statusLabel.setText(
                    resourceName + ": " + task.getValue().size() + " rekordów"
            );
        });

        task.setOnFailed(event -> {
            statusLabel.setText("Błąd pobierania: " + resourceName);
            showError("Nie udało się pobrać danych", task.getException());
        });

        startTask(task);
    }

    public static <T> void execute(
            String description,
            Button button,
            Callable<T> action,
            Consumer<T> onSuccess,
            Label statusLabel
    ) {
        button.setDisable(true);
        statusLabel.setText(description + "...");

        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return action.call();
            }
        };

        task.setOnSucceeded(event -> {
            button.setDisable(false);
            statusLabel.setText(description + " – zakończono");
            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(event -> {
            button.setDisable(false);
            statusLabel.setText(description + " – błąd");
            showError(description, task.getException());
        });

        startTask(task);
    }

    public static void confirmDelete(
            String recordName,
            Callable<Void> deleteAction,
            Runnable onSuccess,
            Label statusLabel
    ) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Potwierdzenie usunięcia");
        confirmation.setHeaderText("Czy na pewno usunąć ten rekord?");
        confirmation.setContentText(recordName);

        ButtonType delete = new ButtonType(
                "Usuń",
                ButtonBar.ButtonData.OK_DONE
        );

        confirmation.getButtonTypes().setAll(
                delete,
                ButtonType.CANCEL
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != delete) {
            return;
        }

        statusLabel.setText("Usuwanie...");

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                return deleteAction.call();
            }
        };

        task.setOnSucceeded(event -> {
            statusLabel.setText("Rekord został usunięty.");
            onSuccess.run();
        });

        task.setOnFailed(event -> {
            statusLabel.setText("Nie udało się usunąć rekordu.");
            showError("Błąd usuwania", task.getException());
        });

        startTask(task);
    }


    public static <T> void addDeleteColumn(
            TableView<T> table,
            Function<T, String> nameProvider,
            Consumer<T> deleteAction,
            Runnable refreshAction,
            Label statusLabel
    ) {
        TableColumn<T, Void> column = new TableColumn<>("Akcje");
        column.setMinWidth(100);
        column.setMaxWidth(120);

        column.setCellFactory(col -> new TableCell<>() {
            private final Button deleteButton = new Button("Usuń");

            {
                deleteButton.setStyle("""
                    -fx-background-color: #DC2626;
                    -fx-text-fill: white;
                    -fx-background-radius: 5px;
                    -fx-cursor: hand;
                    """);

                deleteButton.setOnAction(event -> {
                    T item = getTableView().getItems().get(getIndex());

                    confirmDelete(
                            nameProvider.apply(item),
                            () -> {
                                deleteAction.accept(item);
                                return null;
                            },
                            refreshAction,
                            statusLabel
                    );
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });

        table.getColumns().add(column);
    }


    public static void showError(String title, Throwable exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(title);
        alert.setContentText(
                exception == null || exception.getMessage() == null
                        ? "Wystąpił nieznany błąd."
                        : exception.getMessage()
        );
        alert.showAndWait();
    }

    public static void showInformation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void startTask(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public static String format(Object value) {
        return value == null ? "" : value.toString();
    }

    public static String money(java.math.BigDecimal amount) {
        return amount == null ? "" : java.text.NumberFormat.getCurrencyInstance(
                java.util.Locale.forLanguageTag("pl-PL")).format(amount);
    }
}
