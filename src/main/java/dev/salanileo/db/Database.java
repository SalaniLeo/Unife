package dev.salanileo.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

import org.mindrot.jbcrypt.BCrypt;

public final class Database {

    private static final String URL = "jdbc:mysql://192.168.50.7/caffetteria";
    private static final String USER = "leo";
    private static final String PASSWORD = Objects.requireNonNullElse(System.getenv("DB_PASSWORD"), "");

    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "1234";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() {
        try (var conn = getConnection()) {
            boolean isNew = !tableExists(conn, "users");

            try (var stmt = conn.createStatement()) {
                stmt.execute("""
                            CREATE TABLE IF NOT EXISTS users (
                                id            INT AUTO_INCREMENT PRIMARY KEY,
                                username      VARCHAR(255) NOT NULL UNIQUE,
                                password_hash VARCHAR(255) NOT NULL,
                                created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                is_admin      BOOLEAN
                            )
                        """);

                stmt.execute("""
                            CREATE TABLE IF NOT EXISTS menuitems (
                                id            INT AUTO_INCREMENT PRIMARY KEY,
                                name          VARCHAR(255) NOT NULL UNIQUE,
                                description   TEXT NOT NULL,
                                price         FLOAT NOT NULL,
                                quantity      INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                                created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                            )
                        """);

                stmt.execute("""
                            CREATE TABLE IF NOT EXISTS orders (
                                id            INT AUTO_INCREMENT PRIMARY KEY,
                                ordine_id     VARCHAR(36) NOT NULL,
                                menuitem_id   INT NOT NULL,
                                quantita      INT NOT NULL DEFAULT 1 CHECK (quantita > 0),
                                prezzo        FLOAT,
                                created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                UNIQUE        (ordine_id, menuitem_id),
                                FOREIGN KEY   (menuitem_id) REFERENCES menuitems(id)
                            )
                        """);

                stmt.execute("""
                            CREATE TABLE IF NOT EXISTS sconti (
                                id            INT AUTO_INCREMENT PRIMARY KEY,
                                name          VARCHAR(255),
                                menuitem_id   INT NOT NULL,
                                quantita      INT NOT NULL DEFAULT 1 CHECK (quantita > 0),
                                percentuale   FLOAT NOT NULL DEFAULT 0 CHECK (percentuale >= 0 AND percentuale <= 100),
                                created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                UNIQUE        (menuitem_id),
                                FOREIGN KEY   (menuitem_id) REFERENCES menuitems(id)
                            )
                        """);
            }

            migrateMenuAvailability(conn);
            migrateDiscountPercentage(conn);
            migrateOrderPrice(conn);
            createDefaultUser(conn);

            System.out.println(isNew ? "A new database has been created." : "Opened existing database");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize database", e);
        }
    }

    private static boolean tableExists(Connection conn, String table) throws SQLException {
        try (var rs = conn.getMetaData().getTables(conn.getCatalog(), null, table, new String[] { "TABLE" })) {
            return rs.next();
        }
    }

    private static void migrateMenuAvailability(Connection conn) throws SQLException {
        boolean hasQuantity = columnExists(conn, "menuitems", "quantity");
        boolean hasAvailability = columnExists(conn, "menuitems", "availability");

        try (var stmt = conn.createStatement()) {
            if (!hasQuantity) {
                stmt.execute("ALTER TABLE menuitems ADD COLUMN quantity INT NOT NULL DEFAULT 0");
            }
            if (hasAvailability) {
                stmt.execute("""
                            UPDATE menuitems
                            SET quantity = CASE WHEN availability THEN GREATEST(quantity, 1) ELSE quantity END
                        """);
                stmt.execute("ALTER TABLE menuitems DROP COLUMN availability");
            }
        }
    }

    private static void migrateDiscountPercentage(Connection conn) throws SQLException {
        if (columnExists(conn, "sconti", "percentuale")) {
            return;
        }

        try (var stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE sconti ADD COLUMN percentuale FLOAT NOT NULL DEFAULT 0");
        }
    }

    private static void migrateOrderPrice(Connection conn) throws SQLException {
        if (columnExists(conn, "orders", "prezzo")) {
            return;
        }

        try (var stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE orders ADD COLUMN prezzo FLOAT");
        }
    }

    private static boolean columnExists(Connection conn, String table, String column) throws SQLException {
        try (var rs = conn.getMetaData().getColumns(conn.getCatalog(), null, table, column)) {
            return rs.next();
        }
    }

    private static void createDefaultUser(Connection conn) throws SQLException {
        try (var stmt = conn.createStatement();
                var rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String sql = "INSERT INTO users (username, password_hash, is_admin) VALUES (?, ?, ?)";
        try (var ps = conn.prepareStatement(sql)) {
            ps.setString(1, DEFAULT_USERNAME);
            ps.setString(2, BCrypt.hashpw(DEFAULT_PASSWORD, BCrypt.gensalt()));
            ps.setBoolean(3, true);
            ps.executeUpdate();
            System.out.println("Default user created: " + DEFAULT_USERNAME);
        }
    }
}
