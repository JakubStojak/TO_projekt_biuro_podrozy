
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import pl.edu.agh.to.travelagency.model.vacation.VacationType;
import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.model.ServiceProvider;
import pl.edu.agh.to.travelagency.model.ServiceAvailability;
import pl.edu.agh.to.travelagency.model.ServiceOption;
import pl.edu.agh.to.travelagency.model.TravelService;

import java.util.*;
import java.util.function.Function;
import java.math.BigDecimal;
import java.time.LocalDate;
import javafx.util.StringConverter;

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

    public static Optional<AgencyRequest> showAgencyDialog() {
        return showAgencyDialog(null);
    }

    public static Optional<AgencyRequest> showAgencyDialog(AgencyDto selected) {
        TextField taxId = new TextField(selected == null ? "" : selected.taxId());
        TextField name = new TextField(selected == null ? "" : selected.name());
        TextField email = new TextField(selected == null ? "" : selected.email());
        TextField phone = new TextField(selected == null ? "" : selected.phone());
        TextField address = new TextField(selected == null ? "" : selected.address());

        GridPane grid = createGrid();
        addRow(grid, 0, "NIP:", taxId);
        addRow(grid, 1, "Nazwa:", name);
        addRow(grid, 2, "E-mail:", email);
        addRow(grid, 3, "Telefon:", phone);
        addRow(grid, 4, "Adres:", address);

        Dialog<AgencyRequest> dialog = createDialog(
                selected == null ? "Dodawanie agencji" : "Edycja agencji",
                "Wprowadź dane nowej agencji",
                grid
        );

        dialog.setResultConverter(button ->
                button == ButtonType.OK
                        ? new AgencyRequest(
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

    public static Optional<PersonRequest> showPersonDialog() {
        return showPersonDialog(null);
    }

    public static Optional<PersonRequest> showPersonDialog(PersonDto selected) {
        TextField personalId = new TextField(selected == null ? "" : selected.personalId());
        TextField firstName = new TextField(selected == null ? "" : selected.firstName());
        TextField lastName = new TextField(selected == null ? "" : selected.lastName());
        DatePicker dateOfBirth = new DatePicker(selected == null ? null : selected.dateOfBirth());

        GridPane grid = createGrid();
        addRow(grid, 0, "PESEL:", personalId);
        addRow(grid, 1, "Imię:", firstName);
        addRow(grid, 2, "Nazwisko:", lastName);
        addRow(grid, 3, "Data urodzenia:", dateOfBirth);

        Dialog<PersonRequest> dialog = createDialog(
                selected == null ? "Dodawanie osoby" : "Edycja osoby",
                "Wprowadź dane osoby",
                grid
        );

        dialog.setResultConverter(button ->
                button == ButtonType.OK
                        && dateOfBirth.getValue() != null
                        ? new PersonRequest(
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

    public static Optional<ServiceRequest> showServiceDialog() {
        return showServiceDialog(null);
    }

    public static Optional<ServiceRequest> showServiceDialog(TravelService selected) {
        TextField name = new TextField(selected == null ? "" : selected.getName());
        TextField description = new TextField(selected == null ? "" : selected.getDescription());
        TextField category = new TextField(selected == null ? "" : selected.getCategory());

        ComboBox<String> vacationType = new ComboBox<>();
        vacationType.getItems().addAll("", "ALL_INCLUSIVE", "CRUISE_SHIP", "DYNAMIC_PACKAGING");
        vacationType.setValue(selected == null || selected.getDedicatedVacationType() == null ? "" : selected.getDedicatedVacationType().name());
        ComboBox<String> provider = choices(List.of("AIRLINE", "HOTEL", "SHIP", "RESTAURANT", "SPA", "LOCAL_TOUR_COMPANY", "INSURER", "CAR_RENTAL"), selected == null ? "LOCAL_TOUR_COMPANY" : selected.getServiceProvider().name(), Function.identity());
        ComboBox<String> option = choices(List.of("", "FLIGHT", "ACCOMMODATION", "MEALS", "SNACKS", "DRINKS", "FITNESS", "MASSAGE", "POOL_BEACH", "EXCURSIONS", "SHOP", "BASIC_INSURANCE", "PASSENGER_WALLET", "CAR_RENTAL"), selected == null || selected.getServiceOption() == null ? "" : selected.getServiceOption().name(), Function.identity());
        if (selected != null && selected.getDedicatedVacationType() != null) vacationType.getItems().remove("");
        if (selected != null && selected.getServiceOption() != null) option.getItems().remove("");

        GridPane grid = createGrid();
        addRow(grid, 0, "Nazwa:", name);
        addRow(grid, 1, "Opis:", description);
        addRow(grid, 2, "Kategoria:", category);
        addRow(grid, 3, "Typ wypoczynku:", vacationType);
        addRow(grid, 4, "Dostawca:", provider);
        addRow(grid, 5, "Opcja usługi:", option);

        Dialog<ServiceRequest> dialog = createDialog(
                selected == null ? "Dodawanie usługi" : "Edycja usługi",
                "Wprowadź dane usługi",
                grid
        );

        dialog.setResultConverter(button ->
                button == ButtonType.OK
                        ? new ServiceRequest(
                        name.getText().trim(),
                        description.getText().trim(),
                        category.getText().trim(),
                        vacationType.getValue() == null || vacationType.getValue().isBlank()
                                ? null
                                : VacationType.valueOf(vacationType.getValue()),
                        ServiceProvider.valueOf(provider.getValue()),
                        option.getValue() == null || option.getValue().isBlank() ? null : ServiceOption.valueOf(option.getValue())
                )
                        : null
        );

        return dialog.showAndWait().filter(dto ->
                !dto.name().isBlank() && !dto.category().isBlank()
        );
    }

    public static <T> ComboBox<T> choices(List<T> items, T selected, Function<T, String> label) {
        ComboBox<T> box = new ComboBox<>();
        box.getItems().setAll(items);
        box.setConverter(new StringConverter<>() {
            public String toString(T item) {
                return item == null ? "" : label.apply(item);
            }
            public T fromString(String text) {
                return null;
            }
        });
        box.setValue(selected);
        return box;
    }

    private static BigDecimal money(TextField field) {
        return field.getText().isBlank() ? null : new BigDecimal(field.getText().trim().replace(',', '.'));
    }

    private static <T> Optional<T> result(Dialog<T> dialog) {
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                if (dialog.getResultConverter().call(ButtonType.OK) == null) {
                    event.consume();
                    ViewSupport.showInformation("Brak danych", "Uzupełnij wymagane pola.");
                }
            } catch (RuntimeException e) {
                event.consume();
                ViewSupport.showError("Niepoprawne dane", e);
            }
        });
        return dialog.showAndWait();
    }

    public static Optional<ClientRequest> showClientDialog(ClientDto selected, List<PersonDto> persons) {
        ComboBox<PersonDto> person = choices(persons, null, p -> p.firstName() + " " + p.lastName() + " (" + p.personalId() + ")");
        TextField email = new TextField(selected == null ? "" : selected.email());
        TextField phone = new TextField(selected == null ? "" : selected.phone());
        TextField address = new TextField(selected == null ? "" : selected.address());
        GridPane grid = createGrid();
        if (selected == null) addRow(grid, 0, "Osoba:", person);
        addRow(grid, 1, "E-mail:", email);
        addRow(grid, 2, "Telefon:", phone);
        addRow(grid, 3, "Adres:", address);
        Dialog<ClientRequest> dialog = createDialog("Klient", "Wprowadź dane klienta", grid);
        dialog.setResultConverter(button -> button == ButtonType.OK && (selected != null || person.getValue() != null)
                ? new ClientRequest(selected == null ? person.getValue().id() : selected.id(), email.getText(), phone.getText(), address.getText()) : null);
        return result(dialog);
    }

    public static Optional<VacationRequest> showVacationDialog(VacationDto selected) {
        ComboBox<VacationType> type = choices(List.of(VacationType.values()), selected == null ? VacationType.ALL_INCLUSIVE : selected.type(), VacationType::name);
        type.setDisable(selected != null);
        TextField name = new TextField(selected == null ? "" : selected.offeringName());
        TextField location = new TextField(selected == null ? "" : selected.location());
        DatePicker start = new DatePicker(selected == null ? null : selected.startDate());
        DatePicker end = new DatePicker(selected == null ? null : selected.endDate());
        TextField wallet = new TextField(selected == null || selected.passengerWalletLimit() == null ? "" : selected.passengerWalletLimit().toPlainString());
        wallet.disableProperty().bind(type.valueProperty().isNotEqualTo(VacationType.CRUISE_SHIP));
        GridPane grid = createGrid();
        addRow(grid, 0, "Typ wypoczynku:", type);
        addRow(grid, 1, "Nazwa:", name);
        addRow(grid, 2, "Miejsce:", location);
        addRow(grid, 3, "Data od:", start);
        addRow(grid, 4, "Data do:", end);
        addRow(grid, 5, "Limit portfela:", wallet);
        Dialog<VacationRequest> dialog = createDialog("Wypoczynek", "Wprowadź dane wypoczynku", grid);
        dialog.setResultConverter(button -> button == ButtonType.OK && !name.getText().isBlank() && start.getValue() != null && end.getValue() != null
                ? new VacationRequest(type.getValue(), name.getText(), location.getText(), start.getValue(), end.getValue(), wallet.isDisabled() ? null : money(wallet)) : null);
        return result(dialog);
    }

    public static Optional<PriceRequest> showPriceDialog(PriceDetailsDto selected, List<AgencyDto> agencies, List<TravelService> services) {
        ComboBox<AgencyDto> agency = choices(agencies, null, AgencyDto::name);
        ComboBox<TravelService> service = choices(services, null, TravelService::getName);
        ComboBox<VacationType> type = choices(List.of(VacationType.values()), VacationType.ALL_INCLUSIVE, VacationType::name);
        ComboBox<ServiceAvailability> availability = choices(List.of(ServiceAvailability.values()), ServiceAvailability.PAID, ServiceAvailability::name);
        TextField limit = new TextField("0");
        TextField price = new TextField(selected == null ? "0" : selected.unitPrice().toPlainString());
        DatePicker from = new DatePicker(selected == null ? null : selected.validFrom());
        DatePicker to = new DatePicker(selected == null ? null : selected.validTo());
        service.valueProperty().addListener((obs, old, value) -> {
            boolean automatic = value != null && value.getServiceOption() != null;
            availability.setDisable(automatic);
            limit.setDisable(automatic);
        });
        GridPane grid = createGrid();
        if (selected == null) {
            addRow(grid, 0, "Agencja:", agency);
            addRow(grid, 1, "Usługa:", service);
            addRow(grid, 2, "Typ wypoczynku:", type);
            addRow(grid, 3, "Dostępność:", availability);
            addRow(grid, 4, "Limit dzienny:", limit);
        }
        addRow(grid, 5, "Cena:", price);
        addRow(grid, 6, "Ważna od:", from);
        addRow(grid, 7, "Ważna do:", to);
        Dialog<PriceRequest> dialog = createDialog("Cennik", "Wprowadź dane ceny", grid);
        dialog.setResultConverter(button -> button != ButtonType.OK ? null : selected != null
                ? new PriceRequest(null, null, null, money(price), from.getValue(), to.getValue(), null, null)
                : agency.getValue() == null || service.getValue() == null ? null
                : new PriceRequest(agency.getValue().id(), service.getValue().getId(), type.getValue(), money(price), from.getValue(), to.getValue(), availability.getValue(), Integer.parseInt(limit.getText())));
        return result(dialog);
    }
}
