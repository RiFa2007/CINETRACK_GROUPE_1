package com.main.cinetrack.controllers.BilletControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.BilletRepository;   // À VÉRIFIER : je ne connais pas cette classe
import com.main.cinetrack.service.BilletService;          // À VÉRIFIER : je ne connais pas cette classe

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.util.List;

/**
 * Contrôleur pour la consultation des billets.
 */
public class BilletConsultationController {

    @FXML
    private TableView<Billet> ListBillet;

    @FXML
    private TableColumn<Billet, String> colSeance;

    @FXML
    private TableColumn<Billet, String> colDate;

    @FXML
    private TableColumn<Billet, String> colNumero;

    @FXML
    private TableColumn<Billet, String> colFilmSalle;

    @FXML
    private TableColumn<Billet, String> colPlace;

    private final ObservableList<Billet> listeBilletsObservable = FXCollections.observableArrayList();

    private BilletService billetService;

    @FXML
    public void initialize() {
        try {
            // À ADAPTER : constructeur réel de BilletService
            billetService = new BilletService(new BilletRepository(new DataBaseConnexion()));
        } catch (Exception e) {
            System.err.println("Info BD BilletService : " + e.getMessage());
        }

        if (ListBillet != null) {
            configurerColonnes();
            chargerBillets();
        }
    }

    private void configurerColonnes() {
        // Séance (heure)
        colSeance.setCellValueFactory(cell -> {
            Seance s = cell.getValue().getSeance();
            String heure = (s != null && s.getHeure() != null) ? s.getHeure().toString() : "";
            return new SimpleStringProperty(heure);
        });

        // Date
        colDate.setCellValueFactory(cell -> {
            Seance s = cell.getValue().getSeance();
            String date = (s != null && s.getDateSeance() != null) ? s.getDateSeance().toString() : "";
            return new SimpleStringProperty(date);
        });

        // Numéro de ticket (UUID)
        colNumero.setCellValueFactory(cell -> {
            Billet b = cell.getValue();
            return new SimpleStringProperty(b.getNumero() != null ? b.getNumero().toString() : "");
        });

        // Film et salle
        colFilmSalle.setCellValueFactory(cell -> {
            Seance s = cell.getValue().getSeance();
            String titre = (s != null && s.getFilm() != null && s.getFilm().getTitre() != null)
                    ? s.getFilm().getTitre() : "";
            String salle = (s != null && s.getSalle() != null && s.getSalle().getNom() != null)
                    ? s.getSalle().getNom() : "";
            return new SimpleStringProperty(titre + " - " + salle);
        });

        // Place (ex : B7)
        colPlace.setCellValueFactory(cell ->
                new SimpleStringProperty(BilletSession.formaterPlace(cell.getValue().getPlace())));
    }

    private void chargerBillets() {
        listeBilletsObservable.clear();

        if (billetService != null) {
            try {
                // À ADAPTER : nom réel de la méthode de listing
                List<Billet> duRepo = billetService.listerBillet();
                if (duRepo != null && !duRepo.isEmpty()) {
                    listeBilletsObservable.addAll(duRepo);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger les billets depuis la BD : " + e.getMessage());
            }
        }

        ListBillet.setItems(listeBilletsObservable);
    }

    @FXML
    public void pageAjouter() throws IOException {
        BilletSession.reinitialiser();
        MainController.changePage("Billet/BilletAjouter");
    }
}
