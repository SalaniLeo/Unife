package dev.salanileo.Interface;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

import dev.salanileo.db.ManageMenu;
import dev.salanileo.db.ManageReports;
import dev.salanileo.logic.Records;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class ReportController {

    @FXML
    private Pane dailySalesPane;
    @FXML
    private Pane inventoryPane;
    @FXML
    private Pane bestSellersPane;
    @FXML
    private DatePicker dailySalesDate;
    @FXML
    private VBox dailySalesBox;
    @FXML
    private Text dailyOrdersLabel;
    @FXML
    private Text dailyItemsLabel;
    @FXML
    private Text dailyRevenueLabel;
    @FXML
    private VBox inventoryBox;
    @FXML
    private DatePicker bestSellersFrom;
    @FXML
    private DatePicker bestSellersTo;
    @FXML
    private VBox bestSellersBox;

    @FXML
    private void initialize() {
        dailySalesDate.setValue(LocalDate.now());
        bestSellersFrom.setValue(LocalDate.now().minusDays(30));
        bestSellersTo.setValue(LocalDate.now());

        refreshDailySales();
        refreshInventory();
        refreshBestSellers();
    }

    private void refreshDailySales() {
        LocalDate day = dailySalesDate.getValue();
        if (day == null) {
            showError("Seleziona una data.");
            return;
        }

        try {
            var soldItems = ManageReports.getSoldItems(day, day);
            dailySalesBox.getChildren().clear();

            int itemsSold = 0;
            float revenue = 0;
            for (var item : soldItems) {
                itemsSold += item.quantity();
                revenue += item.revenue();
                dailySalesBox.getChildren().add(buildRow(item.name() + " x" + item.quantity(),
                        String.format("€ %.2f", item.revenue())));
            }
            if (soldItems.isEmpty()) {
                dailySalesBox.getChildren().add(new Text("Nessuna vendita in questa giornata."));
            }

            dailyOrdersLabel.setText(String.valueOf(ManageReports.countOrders(day, day)));
            dailyItemsLabel.setText(String.valueOf(itemsSold));
            dailyRevenueLabel.setText(String.format("€ %.2f", revenue));
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load daily sales", e);
        }
    }

    private void refreshInventory() {
        try {
            inventoryBox.getChildren().clear();
            for (var item : ManageMenu.getMenu()) {
                var row = buildRow(item.name(), item.quantity() == 0 ? "Esaurito" : "Quantità: " + item.quantity());
                if (item.quantity() == 0) {
                    row.setStyle("-fx-background-color: #c0392b; -fx-background-radius: 6;");
                }
                inventoryBox.getChildren().add(row);
            }
            if (inventoryBox.getChildren().isEmpty()) {
                inventoryBox.getChildren().add(new Text("Nessun articolo nel menu."));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load inventory", e);
        }
    }

    private void refreshBestSellers() {
        LocalDate from = bestSellersFrom.getValue();
        LocalDate to = bestSellersTo.getValue();
        if (from == null || to == null) {
            showError("Seleziona entrambe le date.");
            return;
        }
        if (from.isAfter(to)) {
            showError("La data di inizio deve precedere la data di fine.");
            return;
        }

        try {
            bestSellersBox.getChildren().clear();
            int position = 1;
            for (Records.SoldItem item : ManageReports.getSoldItems(from, to)) {
                bestSellersBox.getChildren().add(buildRow(position + ". " + item.name(),
                        item.quantity() + " venduti · " + String.format("€ %.2f", item.revenue())));
                position++;
            }
            if (bestSellersBox.getChildren().isEmpty()) {
                bestSellersBox.getChildren().add(new Text("Nessuna vendita nel periodo selezionato."));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load best sellers", e);
        }
    }

    private HBox buildRow(String left, String right) {
        var name = new Label(left);
        name.setStyle("-fx-text-fill: #f1e6d4; -fx-font-size: 16px; -fx-font-weight: bold;");
        var value = new Label(right);
        value.setStyle("-fx-text-fill: #f1e6d4; -fx-font-size: 16px;");

        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        var row = new HBox(10, name, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 12, 8, 12));
        row.setStyle("-fx-background-color: #2b1b00; -fx-background-radius: 6;");
        return row;
    }

    private void showError(String message) {
        var alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML
    void updateDailySales(ActionEvent event) {
        refreshDailySales();
    }

    @FXML
    void updateBestSellers(ActionEvent event) {
        refreshBestSellers();
    }

    @FXML
    void switchToDailySales(ActionEvent event) throws IOException {
        refreshDailySales();
        dailySalesPane.toFront();
    }

    @FXML
    void switchToInventory(ActionEvent event) throws IOException {
        refreshInventory();
        inventoryPane.toFront();
    }

    @FXML
    void switchToBestSellers(ActionEvent event) throws IOException {
        refreshBestSellers();
        bestSellersPane.toFront();
    }

    @FXML
    void switchToAdmin(ActionEvent event) throws IOException {
        App.setRoot("adminView");
    }
}
