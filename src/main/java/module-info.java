module dev.salanileo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires jbcrypt;

    opens dev.salanileo.Interface to javafx.fxml;
    exports dev.salanileo.Interface;
    exports dev.salanileo.db;
}
