package dev.salanileo.db;

import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

public class ManageUsers {
    public boolean checkLogin(String username, String password) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE username = ?";
        try (var conn = Database.getConnection();
                var ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (var rs = ps.executeQuery()) {
                return rs.next() && BCrypt.checkpw(password, rs.getString("password_hash"));
            }
        }
    }
}