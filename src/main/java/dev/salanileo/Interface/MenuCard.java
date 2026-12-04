package dev.salanileo.Interface;

import dev.salanileo.logic.Records;
import dev.salanileo.logic.currentOrder;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

final class MenuCard {

    private MenuCard() {
    }

    static VBox build(Records.MenuItem item) {
        var name = new Label(item.name());
        var price = new Label(String.format("€ %.2f", item.price()));
        var description = new Label(item.description());
        int quantita = item.quantity() - currentOrder.getItems().stream()
                .filter(line -> line.menuItem().id() == item.id())
                .mapToInt(line -> line.quantity())
                .sum();
        var quantity = new Label("Quantità: " + quantita);
        name.setStyle("-fx-text-fill: #f1e6d4; -fx-font-size: 18px");
        price.setStyle("-fx-text-fill: #f1e6d4; -fx-font-size: 18px; -fx-font-weight: bold");
        description.setStyle("-fx-text-fill: #f1e6d4;");
        quantity.setStyle("-fx-text-fill: #f1e6d4;");
        description.setWrapText(true);

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        var header = new HBox(8, name, spacer, price);
        header.setAlignment(Pos.CENTER_LEFT);

        var card = new VBox(8, header, description, quantity);
        card.setPadding(new Insets(12));
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color: #2b1b00; -fx-background-radius: 6;");
        return card;
    }
}
