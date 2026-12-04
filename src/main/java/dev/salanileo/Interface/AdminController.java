package dev.salanileo.Interface;

import java.io.IOException;
import java.sql.SQLException;

import dev.salanileo.db.ManageMenu;
import dev.salanileo.logic.Records;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

public class AdminController {

    @FXML
    private StackPane adminViewStackPane;
    @FXML
    private Pane addItemPane;
    @FXML
    private Pane listOrdersPane;
    @FXML
    private FlowPane menuBox;
    @FXML
    private TextField menuEntryName;
    @FXML
    private TextField menuEntryPrice;
    @FXML
    private TextField menuEntryDescription;
    @FXML
    private TextField menuEntryQuantity;
    @FXML
    private Button saveMenuEntryButton;
    @FXML
    private Text menuFormTitle;

    private Integer editingMenuItemId;

    @FXML
    private void initialize() {
        refreshMenu();
    }

    private void refreshMenu() {
        try {
            menuBox.getChildren().clear();
            for (var item : ManageMenu.getMenu()) {
                var card = MenuCard.build(item);

                var editBtn = new Button("Edit");
                editBtn.setStyle("-fx-background-color: #f1e6d4;");
                var deleteBtn = new Button("Delete");
                deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: #f1e6d4;");

                editBtn.setMaxWidth(Double.MAX_VALUE);
                deleteBtn.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(editBtn, Priority.ALWAYS);
                HBox.setHgrow(deleteBtn, Priority.ALWAYS);

                editBtn.setOnAction(e -> editMenuEntry(item));
                deleteBtn.setOnAction(e -> deleteMenuEntry(item));

                card.getChildren().add(new HBox(8, editBtn, deleteBtn));
                menuBox.getChildren().add(card);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load menu items", e);
        }
    }

    private void editMenuEntry(Records.MenuItem item) {
        menuEntryName.setText(item.name());
        menuEntryDescription.setText(item.description());
        menuEntryPrice.setText(String.valueOf(item.price()));
        menuEntryQuantity.setText(String.valueOf(item.quantity()));
        editingMenuItemId = item.id();
        menuFormTitle.setText("Edit Menu Item");
        saveMenuEntryButton.setText("Update");
    }

    private void deleteMenuEntry(Records.MenuItem item) {
        boolean success = ManageMenu.delEntry(item.id());
        if (success) {
            if (editingMenuItemId != null && editingMenuItemId == item.id()) {
                clearMenuEntryForm();
            }
            refreshMenu();
        }
    }

    @FXML
    void addMenuEntry(ActionEvent event) throws IOException {
        String name = menuEntryName.getText().trim();
        String priceText = menuEntryPrice.getText().trim().replace(',', '.');
        String quantityText = menuEntryQuantity.getText().trim();

        if (name.isEmpty()) {
            showError("Inserisci il nome del prodotto.");
            return;
        }
        if (priceText.isEmpty()) {
            showError("Inserisci il prezzo.");
            return;
        }

        float price;
        try {
            price = Float.parseFloat(priceText);
        } catch (NumberFormatException e) {
            showError("Prezzo non valido: \"" + menuEntryPrice.getText() + "\".");
            return;
        }
        if (price < 0 || Float.isNaN(price) || Float.isInfinite(price)) {
            showError("Il prezzo deve essere un numero positivo.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            showError("La quantità deve essere un numero intero non negativo.");
            return;
        }
        if (quantity < 0) {
            showError("La quantità deve essere un numero intero non negativo.");
            return;
        }

        boolean success;
        if (editingMenuItemId == null) {
            success = ManageMenu.addEntry(name, menuEntryDescription.getText(), price, quantity);
        } else {
            success = ManageMenu.updateMenuItem(editingMenuItemId, name, menuEntryDescription.getText(), price,
                    quantity);
        }

        if (success) {
            refreshMenu();
            clearMenuEntryForm();
        } else {
            showError("Impossibile salvare il prodotto. Verifica che il nome non sia già in uso.");
        }
    }

    private void clearMenuEntryForm() {
        menuEntryName.clear();
        menuEntryDescription.clear();
        menuEntryPrice.clear();
        menuEntryQuantity.clear();
        editingMenuItemId = null;
        menuFormTitle.setText("Add Menu Item");
        saveMenuEntryButton.setText("Add");
    }

    private void showError(String message) {
        var alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML
    void SwitchToAddMenuItem(ActionEvent event) throws IOException {
        addItemPane.toFront();
    }

    @FXML
    void switchToOrdini(ActionEvent event) throws IOException {
        listOrdersPane.toFront();
    }

    @FXML
    void switchToReport(ActionEvent event) throws IOException {
        App.setRoot("reportView");
    }

    @FXML
    void switchToPrimary(ActionEvent event) throws IOException {
        App.setRoot("primary");
    }
}
