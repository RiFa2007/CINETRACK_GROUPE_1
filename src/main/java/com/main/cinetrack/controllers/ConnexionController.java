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
import java.util.Set;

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

        // Le mot de passe est ignore tant qu'il n'y a pas d'utilisateurs en base.
        // Le role est choisi selon le login tape : admin / caissier / gestionnaire.
        Role role = roleDepuisLogin(nomSaisi);
        Set<Permission> permissions = permissionsDuRole(role);

        Utilisateur utilisateur = new Utilisateur(nomSaisi, "", role);
        UserSession.login(utilisateur, permissions);

        changeRoot();
    }

    private Role roleDepuisLogin(String login) {
        String nom = login.toLowerCase();
        if (nom.equals("caissier")) {
            return Role.CAISSIER;
        }
        if (nom.equals("gestionnaire")) {
            return Role.GESTIONNAIRE;
        }
        return Role.ADMIN;
    }

    private Set<Permission> permissionsDuRole(Role role) {
        switch (role) {
            case ADMIN:
                return EnumSet.allOf(Permission.class);
            case GESTIONNAIRE:
                return EnumSet.of(
                        Permission.CONSULTER_FILM,
                        Permission.CONSULTER_SALLE,
                        Permission.CONSULTER_SEANCE,
                        Permission.CONSULTER_PLACE,
                        Permission.CONSULTER_TARIF,
                        Permission.CONSULTER_BILLET,
                        Permission.CONSULTER_UTILISATEUR
                );
            case CAISSIER:
                return EnumSet.of(
                        Permission.CONSULTER_FILM,
                        Permission.CONSULTER_SALLE,
                        Permission.CONSULTER_SEANCE,
                        Permission.CONSULTER_PLACE,
                        Permission.CONSULTER_TARIF,
                        Permission.CONSULTER_BILLET,
                        Permission.AJOUTER_BILLET,
                        Permission.AJOUTER_SEANCE
                );
            default:
                return EnumSet.noneOf(Permission.class);
        }
    }

    public void changeRoot() {
        try {
            App.setRoot("App");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
