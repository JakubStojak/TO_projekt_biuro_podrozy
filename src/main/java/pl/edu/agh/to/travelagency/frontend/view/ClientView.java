
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.frontend.model.ClientDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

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
        ViewSupport.addColumn(
                table, "Imię i nazwisko", ClientDto::fullName, 180
        );
        ViewSupport.addColumn(table, "E-mail", ClientDto::email, 180);
        ViewSupport.addColumn(table, "Telefon", ClientDto::phone, 130);
        ViewSupport.addColumn(table, "Adres", ClientDto::address, 200);

        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());

        ViewSupport.addDeleteColumn(
                table,
                ClientDto::fullName,
                client -> api.deleteClient(client.id()),
                this::load,
                status
        );

        load();

        return ViewSupport.createView(
                "Klienci",
                "Lista klientów biura podróży",
                table,
                refresh
        );
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getClients, "Klienci", status
        );
    }
}
