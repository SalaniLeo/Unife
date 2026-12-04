package dev.salanileo.db;

import java.util.UUID;

import dev.salanileo.logic.currentDiscounts;
import dev.salanileo.logic.currentOrder;

public class ManageOrders {

    public static boolean saveOrder() {
        String order_id = UUID.randomUUID().toString();
        for (var item : currentOrder.getItems()) {
            String sql = "INSERT INTO orders (ordine_id, menuitem_id, quantita, prezzo) VALUES (?, ?, ?, ?)";
            try (var conn = Database.getConnection(); var ps = conn.prepareStatement(sql)) {
                ps.setString(1, order_id);
                ps.setInt(2, item.menuItem().id());
                ps.setInt(3, item.quantity());
                ps.setFloat(4, item.menuItem().price() * item.quantity() - currentDiscounts.getAmountFor(item));
                if (ps.executeUpdate() == 0) {
                    return false;
                }
            } catch (Exception e) {
                System.err.println("Failed to add order: " + e.getMessage());
                return false;
            }
        }

        return true;
    }

}
