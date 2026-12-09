package com.main.cinetrack.controllers.SalleController;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.CapaciteNegativeException;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.exception.NomInvalideException;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.repository.SalleRepository;
import com.main.cinetrack.service.SalleService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Contrôleur pour le formulaire d'ajout d'une salle.
 * Niveau BTS SIO.
 */
public class SalleAjouterController {

    @FXML
    private TextField nom;

    @FXML
    private TextField capacite;

    @FXML
    private TextField equipement;

    @FXML
    private Button btnAjouter;

    private SalleService salleService;

    @FXML
    public void initialize() {
        try {
            DataBaseConnexion db = new DataBaseConnexion();
            SalleRepository repo = new SalleRepository(db);
            this.salleService = new SalleService(repo, null);
        } catch (Exception e) {
            System.err.println("Info BD SalleAjouterController : " + e.getMessage());
        }
    }

    @FXML
    public void ajouterSalle() {
        String nomTxt = (nom != null && nom.getText() != null) ? nom.getText().trim() : "";
        String capTxt = (capacite != null && capacite.getText() != null) ? capacite.getText().trim() : "";
        String equipTxt = (equipement != null && equipement.getText() != null) ? equipement.getText().trim() : "";

        // Validation nom
        if (nomTxt.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Le nom de la salle est obligatoire.").show();
            return;
        }

        // Validation capacité (places)
        int cap;
        try {
            cap = Integer.parseInt(capTxt);
            if (cap <= 0) {
                new Alert(Alert.AlertType.WARNING, "La capacité doit être strictement positive.").show();
                return;
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "La capacité doit être un nombre entier valide.").show();
            return;
        }

        Salle nouvelleSalle = new Salle(0, nomTxt, cap, equipTxt);

        if (salleService == null) {
            new Alert(Alert.AlertType.ERROR, "Service Salle indisponible.").showAndWait();
            return;
        }

        try {
            salleService.ajouterSalle(nouvelleSalle);
        } catch (NomInvalideException | CapaciteNegativeException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            return;
        } catch (DaoException e) {
            new Alert(Alert.AlertType.ERROR, "Erreur base de données : " + e.getMessage()).showAndWait();
            return;
        }

        Alert alerte = new Alert(Alert.AlertType.INFORMATION, "La salle \"" + nomTxt + "\" a été ajoutée avec succès !");
        alerte.setHeaderText(null);
        alerte.showAndWait();

        // Retour à la consultation des salles
        retourConsultation();
    }

    @FXML
    public void retourConsultation() {
        try {
            MainController.changePage("Salle/SalleConsultation");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
