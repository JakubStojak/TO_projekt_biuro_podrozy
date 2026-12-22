package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.dto.*;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.util.List;

public class ClientView {

    private final ApiClient api;
    private final Label status;
    private final TableView<ClientDto> table =
            ViewSupport.table("Brak klientów");

    public ClientView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Imię i nazwisko", ClientDto::fullName, 180);
        ViewSupport.addColumn(table, "E-mail", ClientDto::email, 180);
        ViewSupport.addColumn(table, "Telefon", ClientDto::phone, 130);
        ViewSupport.addColumn(table, "Adres", ClientDto::address, 200);

        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());

        Button add = ViewSupport.greenButton("Dodaj klienta");
        Button edit = ViewSupport.button("Edytuj");

        add.setOnAction(e -> ViewSupport.execute("Pobieranie osób", add, api::getPersons, persons ->
                DialogFactory.showClientDialog(null, persons).ifPresent(dto ->
                        ViewSupport.execute("Dodawanie klienta", add, () -> api.addClient(dto), result -> load(), status)), status));
        edit.setOnAction(e -> {
            ClientDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            DialogFactory.showClientDialog(selected, List.of()).ifPresent(dto ->
                    ViewSupport.execute("Edycja klienta", edit, () -> api.updateClient(selected.id(), dto), result -> load(), status));
        });
        if (api.canEdit()) ViewSupport.addDeleteColumn(table, ClientDto::fullName,
                client -> api.deleteClient(client.id()), this::load, status);

        load();

        return ViewSupport.createView(
                "Klienci",
                "Lista klientów biura podróży",
                table,
                api.canEdit() ? new Button[]{refresh, add, edit} : new Button[]{refresh}
        );
    }

    private void load() {
        ViewSupport.loadData(table, api::getClients, "Klienci", status);
    }
}
