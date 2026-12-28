package com.main.cinetrack.controllers;

import com.main.cinetrack.main.App;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Role;
import com.main.cinetrack.model.Utilisateur;
import com.main.cinetrack.security.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.EnumSet;

public class ConnexionController {

    @FXML
    private TextField login;

    @FXML
    private PasswordField password;

    @FXML
    private Button button;

    @FXML
    public void login(ActionEvent actionEvent) {
        String nomSaisi = (login != null && login.getText() != null) ? login.getText().trim() : "";

        if (nomSaisi.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Le login est obligatoire.").showAndWait();
            return;
        }

        Utilisateur utilisateur = new Utilisateur(nomSaisi, "", Role.ADMIN);
        UserSession.login(utilisateur, EnumSet.allOf(Permission.class));

        changeRoot();
    }

    public void changeRoot() {
        try {
            App.setRoot("App");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
