package dev.salanileo.db;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dev.salanileo.logic.Records;

public class ManageMenu {

    public static Optional<Records.MenuItem> getMenuEntry(int id) throws SQLException {
        String sql = "SELECT id, name, description, price, quantity, created_at FROM menuitems WHERE id = ?";

        try (var conn = Database.getConnection();
                var ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (var rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                return Optional.of(new Records.MenuItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getFloat("price"),
                        rs.getInt("quantity"),
                        rs.getString("created_at")));
            }
        }
    }

    public static Records.MenuItem getMenuItem(int id) throws SQLException {
        return getMenuEntry(id)
                .orElseThrow(() -> new SQLException("Menu item not found: " + id));
    }

    public static boolean addEntry(String name, String description, Float price, int quantity) {
        if (quantity < 0) {
            return false;
        }
        String sql = "INSERT INTO menuitems (name, description, price, quantity) VALUES (?, ?, ?, ?)";

        try (var conn = Database.getConnection();
                var ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setFloat(3, price);
            ps.setInt(4, quantity);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Failed to add item: " + e.getMessage());
            return false;
        }
    }

    public static boolean delEntry(int id) {
        String sql = "DELETE FROM menuitems WHERE id = ?";

        try (var conn = Database.getConnection(); var ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Failed to delete item: " + e.getMessage());
            return false;
        }

    }

    public static List<Records.MenuItem> getMenu() throws SQLException {
        String sql = "SELECT id, name, description, price, quantity, created_at FROM menuitems";
        var menuItems = new ArrayList<Records.MenuItem>();

        try (var conn = Database.getConnection();
                var ps = conn.prepareStatement(sql);
                var rs = ps.executeQuery()) {
            while (rs.next()) {
                menuItems.add(new Records.MenuItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getFloat("price"),
                        rs.getInt("quantity"),
                        rs.getString("created_at")));
            }
        }

        return List.copyOf(menuItems);
    }

    public static boolean updateMenuItem(int id, String name, String description, float price, int quantity) {
        if (quantity < 0) {
            return false;
        }

        String sql = "UPDATE menuitems SET name = ?, description = ?, price = ?, quantity = ? WHERE id = ?";
        try (var conn = Database.getConnection(); var ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setFloat(3, price);
            ps.setInt(4, quantity);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Failed to update item: " + e.getMessage());
            return false;
        }
    }
}
