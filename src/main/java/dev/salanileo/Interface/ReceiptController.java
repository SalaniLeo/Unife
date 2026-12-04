package dev.salanileo.Interface;

import java.io.IOException;

import dev.salanileo.logic.currentDiscounts;
import dev.salanileo.logic.currentOrder;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class ReceiptController {

    @FXML
    private VBox receiptBox;

    @FXML
    private void initialize() {
        populateData();
    }

    private void populateData() {
        currentOrder.getItems().forEach((item) -> {
            HBox hbox = new HBox();
            hbox.setSpacing(12);
            hbox.setAlignment(Pos.TOP_CENTER);
            Text name = new Text(item.menuItem().name());
            Text price = new Text(String.valueOf(item.menuItem().price() * item.quantity()) + "€");

            hbox.getChildren().add(name);
            hbox.getChildren().add(price);
            receiptBox.getChildren().add(hbox);

            currentDiscounts.getFor(item).ifPresent(discount -> receiptBox.getChildren().add(new Text(
                    (discount.name() != null ? discount.name() : "Sconto") + ": -"
                            + String.format("%.2f", currentDiscounts.getAmountFor(item)) + "€")));
        });

        if (currentOrder.getDiscountTotal() > 0) {
            receiptBox.getChildren().add(new Text("Subtotal: " + String.format("%.2f", currentOrder.getSubtotal()) + "€"));
            receiptBox.getChildren().add(new Text("Discount: -" + String.format("%.2f", currentOrder.getDiscountTotal()) + "€"));
        }

        if (currentOrder.getPaymentMethod().equals("Register")) {
            receiptBox.getChildren().add(new Text("Total: " + String.valueOf(currentOrder.getTotalPrice()) + "€"));
            receiptBox.getChildren().add(new Text(
                    "Show " + String.valueOf((int) (Math.random() * 9000) + 1000) + " at the register to pay"));

        } else {
            receiptBox.getChildren().add(new Text("Total: " + String.valueOf(currentOrder.getTotalPrice()) + "€"));
            receiptBox.getChildren().add(new Text(
                    "Change: " + String.valueOf(currentOrder.getUserCredit() - currentOrder.getTotalPrice())));
            receiptBox.getChildren().add(new Text("Payment successful via " + currentOrder.getPaymentMethod()));
        }

    }

    @FXML
    void switchToPrimary(ActionEvent event) throws IOException {
        App.setRoot("primary");
    }

}