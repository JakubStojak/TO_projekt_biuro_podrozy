
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.PersonDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

public class PersonView {

    private final ApiClient api;
    private final Label status;
    private final TableView<PersonDto> table =
            ViewSupport.table("Brak osób");

    public PersonView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Imię", PersonDto::firstName, 130);
        ViewSupport.addColumn(table, "Nazwisko", PersonDto::lastName, 150);
        ViewSupport.addColumn(table, "PESEL", PersonDto::personalId, 130);
        ViewSupport.addColumn(
                table,
                "Data urodzenia",
                person -> person.dateOfBirth() == null
                        ? ""
                        : person.dateOfBirth().toString(),
                140
        );

        Button refresh = ViewSupport.button("Odśwież");
        Button add = ViewSupport.greenButton("Dodaj osobę");

        refresh.setOnAction(e -> load());

        add.setOnAction(e ->
                DialogFactory.showPersonDialog().ifPresent(dto ->
                        ViewSupport.execute(
                                "Dodawanie osoby",
                                add,
                                () -> api.addPerson(dto),
                                result -> load(),
                                status
                        )
                )
        );

        Button edit = ViewSupport.button("Edytuj");
        edit.setOnAction(e -> {
            PersonDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            DialogFactory.showPersonDialog(selected).ifPresent(request ->
                    ViewSupport.execute(
                            "Edycja osoby", edit,
                            () -> api.updatePerson(selected.id(), request),
                            result -> load(), status
                    )
            );
        });

        if (api.canEdit()) ViewSupport.addDeleteColumn(
                table,
                person -> person.firstName() + " " + person.lastName(),
                person -> api.deletePerson(person.id()),
                this::load,
                status
        );

        load();

        return ViewSupport.createView(
                "Osoby",
                "Lista osób zarejestrowanych w systemie",
                table,
                api.canEdit() ? new Button[]{refresh, add, edit} : new Button[]{refresh}
        );
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getPersons, "Osoby", status
        );
    }
}
