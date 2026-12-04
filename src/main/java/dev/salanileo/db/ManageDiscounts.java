package dev.salanileo.db;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dev.salanileo.logic.Records;

public class ManageDiscounts {

    public static List<Records.Discount> getDiscounts() throws SQLException {
        String sql = "SELECT id, name, menuitem_id, quantita, percentuale FROM sconti";
        var discounts = new ArrayList<Records.Discount>();

        try (var conn = Database.getConnection();
                var ps = conn.prepareStatement(sql);
                var rs = ps.executeQuery()) {
            while (rs.next()) {
                discounts.add(new Records.Discount(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("menuitem_id"),
                        rs.getInt("quantita"),
                        rs.getFloat("percentuale")));
            }
        }

        return List.copyOf(discounts);
    }
}
