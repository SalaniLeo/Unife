package dev.salanileo.Interface;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

import dev.salanileo.db.ManageDiscounts;
import dev.salanileo.db.ManageMenu;
import dev.salanileo.db.ManageOrders;
import dev.salanileo.logic.currentDiscounts;
import dev.salanileo.logic.currentOrder;
import dev.salanileo.logic.Records;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class MainController {

    @FXML
    private Button loginBtn;
    @FXML
    private FlowPane menuBox;
    @FXML
    private VBox orderBox;
    @FXML
    private Button executeOrderBtn;
    @FXML
    private Text totalDueLabel;
    @FXML
    private HBox totalDueBox;
    @FXML
    private ScrollPane menuScrollPane;
    @FXML
    private VBox paymentsPane;
    @FXML
    private Button backBtn;
    @FXML
    private Text noItemsInOrder;
    @FXML
    private VBox cashBox;
    @FXML
    private Label balanceText;

    @FXML
    private void initialize() {
        refreshDiscounts();
        refreshMenu();
        refreshOrder();
        updateCashBalance();
    }

    private void refreshMenu() {
        try {
            menuBox.getChildren().clear();
            for (var item : ManageMenu.getMenu()) {
                var card = MenuCard.build(item);

                var addBtn = new Button("+");
                addBtn.setStyle("-fx-background-color: #f1e6d4");
                addBtn.setMaxWidth(Double.MAX_VALUE);
                int orderedQuantity = currentOrder.getItems().stream()
                        .filter(line -> line.menuItem().id() == item.id())
                        .mapToInt(line -> line.quantity())
                        .sum();
                addBtn.setDisable(item.quantity() == 0 || orderedQuantity >= item.quantity());
                addBtn.setOnAction(e -> addEntryToOrder(item));
                card.getChildren().add(addBtn);

                menuBox.getChildren().add(card);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load menu items", e);
        }
    }

    private void refreshDiscounts() {
        try {
            currentDiscounts.set(ManageDiscounts.getDiscounts());
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load discounts", e);
        }
    }

    private void refreshOrder() {
        var items = Objects.requireNonNull(currentOrder.getItems(), "order items must not be null");
        orderBox.getChildren().clear();
        if (items.isEmpty()) {
            orderBox.getChildren().add(noItemsInOrder);
        } else {
            items.forEach(item -> {
                var name = new Label(item.menuItem().name() + " x" + item.quantity());
                name.setStyle("-fx-text-fill: #2b1b00; -fx-font-size: 16px; -fx-font-weight: bold;");
                var price = new Label(String.format("€ %.2f", item.menuItem().price() * item.quantity()));
                price.setStyle("-fx-text-fill: #2b1b00; -fx-font-size: 16px;");

                var spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                var delOrderItem = new Button("-");
                delOrderItem.setStyle("-fx-background-color: #2b1b00; -fx-text-fill: #f1e6d4; "
                        + "-fx-background-radius: 50%; -fx-min-width: 28px; -fx-min-height: 28px; "
                        + "-fx-max-width: 28px; -fx-max-height: 28px; -fx-padding: 0; -fx-font-weight: bold;");
                delOrderItem.setOnAction(e -> delEntryFromOrder(item.menuItem()));

                var row = new HBox(10, name, price, spacer, delOrderItem);
                row.setAlignment(Pos.CENTER_LEFT);

                var card = new VBox(4, row);
                currentDiscounts.getFor(item).ifPresent(discount -> {
                    var discountLabel = new Label(String.format("%s: - € %.2f",
                            discount.name() != null ? discount.name() : "Sconto",
                            currentDiscounts.getAmountFor(item)));
                    discountLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 13px;");
                    card.getChildren().add(discountLabel);
                });
                card.setPadding(new Insets(6, 8, 6, 10));
                card.setStyle("-fx-background-color: #f1e6d4; -fx-background-radius: 6;");
                orderBox.getChildren().add(card);
            });
        }

        totalDueLabel.setText(String.format("€ %.2f", currentOrder.getTotalPrice()));
        totalDueBox.setVisible(!items.isEmpty());

    }

    private void addEntryToOrder(Records.MenuItem item) {
        int orderedQuantity = currentOrder.getItems().stream()
                .filter(line -> line.menuItem().id() == item.id())
                .mapToInt(line -> line.quantity())
                .sum();
        if (orderedQuantity >= item.quantity()) {
            return;
        }
        currentOrder.addItem(item);
        refreshOrder();
        refreshMenu();
    }

    private void delEntryFromOrder(Records.MenuItem item) {
        currentOrder.removeItem(item);
        refreshOrder();
        refreshMenu();
    }

    @FXML
    void executeOrder(ActionEvent event) throws IOException {
        backBtn.setVisible(true);
        paymentsPane.toFront();
    }

    @FXML
    void backToMenu(ActionEvent event) throws IOException {
        backBtn.setVisible(false);
        menuScrollPane.toFront();
    }

    @FXML
    void switchToLoginView(ActionEvent event) throws IOException {
        App.setRoot("loginView");
    }

    @FXML
    void pay(ActionEvent event) throws IOException {
        Button button = (Button) event.getSource();
        currentOrder.setPaymentMethod(
                button.getId().contains("_") ? button.getId().replace("_", " ").trim() : button.getId());

        if (currentOrder.getPaymentMethod().equals("Cash")) {
            if (currentOrder.getUserCredit() >= currentOrder.getTotalPrice()) {
                generateReceipt();

            } else {
                cashBox.setVisible(!cashBox.isVisible());
            }

        } else {
            currentOrder.addUserCredit(currentOrder.getTotalPrice());
            generateReceipt();
        }
    }

    @FXML
    void addCash(ActionEvent event) {
        Button btn = (Button) event.getSource();
        currentOrder.addUserCredit(Float.parseFloat(btn.getText()));
        updateCashBalance();
    }

    private void updateCashBalance() {
        balanceText.setText(String.format("€ %.2f", currentOrder.getUserCredit()));
    }

    public void generateReceipt() throws IOException {
        var success = ManageOrders.saveOrder();
        if (success) {
            App.setRoot("receiptView");
            currentOrder.reset();
        }
    }
}
