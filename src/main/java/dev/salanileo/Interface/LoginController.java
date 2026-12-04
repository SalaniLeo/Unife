package dev.salanileo.Interface;

import java.io.IOException;

import dev.salanileo.db.ManageUsers;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameTextField;
    @FXML
    private TextField passwordTextField;

    @FXML
    void executeLogin(ActionEvent event) throws IOException {
        String username = usernameTextField.getText();
        String password = passwordTextField.getText();
        ManageUsers users = new ManageUsers();
        if (username != null || password != null) {
            try {
                boolean loggedIn = users.checkLogin(username, password);
                if (loggedIn) {
                    App.setRoot("adminView");
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }

    @FXML
    void switchToPrimary(ActionEvent event) throws IOException {
        App.setRoot("primary");
    }
}
