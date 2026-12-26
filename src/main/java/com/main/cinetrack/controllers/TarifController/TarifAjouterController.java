package com.main.cinetrack.controllers.TarifController;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.main.App;
import com.main.cinetrack.model.Tarif;
import com.main.cinetrack.service.TarifService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controleur pour le formulaire d'ajout d'un tarif.
 * Niveau BTS SIO : copie du pattern SalleAjouterController.
 */
public class TarifAjouterController {

    @FXML
    private TextField nom;

    @FXML
    private TextField prix;

    @FXML
    private Button btnAjouter;

    private TarifService tarifService;

    @FXML
    public void initialize() {
        try {
            this.tarifService = App.getTarifService();
        } catch (Exception e) {
            System.err.println("Info BD TarifAjouterController : " + e.getMessage());
        }
    }

    @FXML
    public void ajouterTarif() {
        String nomTxt = (nom != null && nom.getText() != null) ? nom.getText().trim() : "";
        String prixTxt = (prix != null && prix.getText() != null) ? prix.getText().trim() : "";

        if (nomTxt.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Le nom du tarif est obligatoire.").show();
            return;
        }

        float prixValeur;
        try {
            prixValeur = Float.parseFloat(prixTxt);
            if (prixValeur < 0) {
                new Alert(Alert.AlertType.WARNING, "Le prix ne peut pas etre negatif.").show();
                return;
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Le prix doit etre un nombre valide.").show();
            return;
        }

        if (tarifService == null) {
            new Alert(Alert.AlertType.ERROR, "Service Tarif indisponible.").showAndWait();
            return;
        }

        Tarif nouveauTarif = new Tarif(0, nomTxt, prixValeur);

        try {
            boolean ok = tarifService.ajouterTarif(nouveauTarif);
            if (!ok) {
                new Alert(Alert.AlertType.WARNING, "L'ajout du tarif a echoue.").showAndWait();
                return;
            }
        } catch (SecurityException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            return;
        } catch (DaoException e) {
            new Alert(Alert.AlertType.ERROR, "Erreur base de donnees : " + e.getMessage()).showAndWait();
            return;
        }

        Alert alerte = new Alert(Alert.AlertType.INFORMATION, "Le tarif \"" + nomTxt + "\" a ete ajoute avec succes !");
        alerte.setHeaderText(null);
        alerte.showAndWait();

        retourConsultation();
    }

    @FXML
    public void retourConsultation() {
        try {
            MainController.changePage("Tarif/TarifConsultation");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
