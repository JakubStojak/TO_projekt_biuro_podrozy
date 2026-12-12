
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.frontend.model.PersonDto;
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

        ViewSupport.addDeleteColumn(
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
                refresh,
                add
        );
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getPersons, "Osoby", status
        );
    }
}
