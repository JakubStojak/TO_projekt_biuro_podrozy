
package pl.edu.agh.to.travelagency.frontend.view;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import pl.edu.agh.to.travelagency.frontend.model.PriceDto;
import pl.edu.agh.to.travelagency.frontend.service.ApiClient;

import java.text.NumberFormat;
import java.util.Locale;

public class PriceView {

    private final ApiClient api;
    private final Label status;
    private final TableView<PriceDto> table =
            ViewSupport.table("Brak pozycji cennika");

    public PriceView(ApiClient api, Label status) {
        this.api = api;
        this.status = status;
    }

    public VBox getView() {
        ViewSupport.addColumn(table, "Agencja", PriceDto::agency, 160);
        ViewSupport.addColumn(table, "Usługa", PriceDto::service, 160);
        ViewSupport.addColumn(table, "Typ wypoczynku", PriceDto::type, 140);
        ViewSupport.addColumn(
                table,
                "Cena",
                price -> price.price() == null
                        ? ""
                        : NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("pl-PL")
                ).format(price.price()),
                130
        );
        ViewSupport.addColumn(
                table,
                "W pakiecie",
                price -> price.includedInPackage() ? "Tak" : "Nie",
                120
        );

        Button refresh = ViewSupport.button("Odśwież");
        refresh.setOnAction(e -> load());

        load();

        return ViewSupport.createView(
                "Cennik",
                "Ceny usług i pakietów",
                table,
                refresh
        );
    }

    private void load() {
        ViewSupport.loadData(
                table, api::getPrices, "Cennik", status
        );
    }
}
