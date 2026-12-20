
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import pl.edu.agh.to.travelagency.frontend.model.*;

import java.util.Optional;

public final class DialogFactory {

    private DialogFactory() {}

    private static GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));
        return grid;
    }

    private static void addRow(
            GridPane grid,
            int row,
            String label,
            Control control
    ) {
        grid.add(new Label(label), 0, row);
        grid.add(control, 1, row);
        control.setPrefWidth(280);
    }

    private static <T> Dialog<T> createDialog(
            String title,
            String header,
            GridPane content
    ) {
        Dialog<T> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );
        return dialog;
    }

    public static Optional<AgencyRequestDto> showAgencyDialog() {
        TextField taxId = new TextField();
        TextField name = new TextField();
        TextField email = new TextField();
        TextField phone = new TextField();
        TextField address = new TextField();

        GridPane grid = createGrid();
        addRow(grid, 0, "NIP:", taxId);
        addRow(grid, 1, "Nazwa:", name);
        addRow(grid, 2, "E-mail:", email);
        addRow(grid, 3, "Telefon:", phone);
        addRow(grid, 4, "Adres:", address);

        Dialog<AgencyRequestDto> dialog = createDialog(
                "Dodawanie agencji",
                "Wprowadź dane nowej agencji",
                grid
        );

        dialog.setResultConverter(button ->
                button == ButtonType.OK
                        ? new AgencyRequestDto(
                        taxId.getText().trim(),
                        name.getText().trim(),
                        email.getText().trim(),
                        phone.getText().trim(),
                        address.getText().trim()
                )
                        : null
        );

        return dialog.showAndWait().filter(dto ->
                !dto.taxId().isBlank() && !dto.name().isBlank()
        );
    }

    public static Optional<PersonRequestDto> showPersonDialog() {
        TextField personalId = new TextField();
        TextField firstName = new TextField();
        TextField lastName = new TextField();
        DatePicker dateOfBirth = new DatePicker();

        GridPane grid = createGrid();
        addRow(grid, 0, "PESEL:", personalId);
        addRow(grid, 1, "Imię:", firstName);
        addRow(grid, 2, "Nazwisko:", lastName);
        addRow(grid, 3, "Data urodzenia:", dateOfBirth);

        Dialog<PersonRequestDto> dialog = createDialog(
                "Dodawanie osoby",
                "Wprowadź dane osoby",
                grid
        );

        dialog.setResultConverter(button ->
                button == ButtonType.OK
                        && dateOfBirth.getValue() != null
                        ? new PersonRequestDto(
                        personalId.getText().trim(),
                        firstName.getText().trim(),
                        lastName.getText().trim(),
                        dateOfBirth.getValue()
                )
                        : null
        );

        return dialog.showAndWait().filter(dto ->
                !dto.personalId().isBlank()
                        && !dto.firstName().isBlank()
                        && !dto.lastName().isBlank()
        );
    }

    public static Optional<TravelServiceDto> showServiceDialog() {
        TextField name = new TextField();
        TextField description = new TextField();
        TextField category = new TextField();

        ComboBox<String> vacationType = new ComboBox<>();
        vacationType.getItems().addAll("", "ALL_INCLUSIVE", "CRUISE_SHIP", "DYNAMIC_PACKAGING");
        vacationType.setValue("");

        GridPane grid = createGrid();
        addRow(grid, 0, "Nazwa:", name);
        addRow(grid, 1, "Opis:", description);
        addRow(grid, 2, "Kategoria:", category);
        addRow(grid, 3, "Typ wypoczynku:", vacationType);

        Dialog<TravelServiceDto> dialog = createDialog(
                "Dodawanie usługi",
                "Wprowadź dane usługi",
                grid
        );

        dialog.setResultConverter(button ->
                button == ButtonType.OK
                        ? new TravelServiceDto(
                        null,
                        name.getText().trim(),
                        description.getText().trim(),
                        category.getText().trim(),
                        vacationType.getValue().isBlank()
                                ? null
                                : vacationType.getValue()
                )
                        : null
        );

        return dialog.showAndWait().filter(dto ->
                !dto.name().isBlank() && !dto.category().isBlank()
        );
    }
}
