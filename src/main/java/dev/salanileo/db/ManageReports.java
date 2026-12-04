package dev.salanileo.db;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dev.salanileo.logic.Records;

public class ManageReports {

    public static List<Records.SoldItem> getSoldItems(LocalDate from, LocalDate to) throws SQLException {
        String sql = """
                    SELECT m.name, SUM(o.quantita) AS sold, SUM(COALESCE(o.prezzo, m.price * o.quantita)) AS revenue
                    FROM orders o
                    JOIN menuitems m ON m.id = o.menuitem_id
                    WHERE o.created_at >= ? AND o.created_at < ?
                    GROUP BY m.id, m.name
                    ORDER BY sold DESC, revenue DESC
                """;
        var soldItems = new ArrayList<Records.SoldItem>();

        try (var conn = Database.getConnection();
                var ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));

            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    soldItems.add(new Records.SoldItem(
                            rs.getString("name"),
                            rs.getInt("sold"),
                            rs.getFloat("revenue")));
                }
            }
        }

        return List.copyOf(soldItems);
    }

    public static int countOrders(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT ordine_id) FROM orders WHERE created_at >= ? AND created_at < ?";

        try (var conn = Database.getConnection();
                var ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));

            try (var rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
