package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.SeanceRepository;
import com.main.cinetrack.service.SeanceService;

import java.time.LocalDate;
import java.time.LocalTime;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur pour la consultation et la gestion des séances.
 */
public class SeanceConsutlationController {

    @FXML
    private TableView<Seance> ListSeance;

    @FXML
    private TableColumn<Seance, Integer> colloneId;

    @FXML
    private TableColumn<Seance, String> colloneFilm;

    @FXML
    private TableColumn<Seance, String> colloneSalle;

    @FXML
    private TableColumn<Seance, String> colloneDate;

    @FXML
    private TableColumn<Seance, String> colloneHeure;

    @FXML
    private TableColumn<Seance, Integer> collonePlaces;

    @FXML
    private TableColumn<Seance, Void> colloneAction;

    @FXML
    private Button AjouterSeance;

    @FXML
    private TextField bar_de_recherche;

    private final ObservableList<Seance> listeSeancesObservable = FXCollections.observableArrayList();
    private final List<Seance> toutesLesSeances = new ArrayList<>();

    private SeanceService seanceService;

    @FXML
    public void initialize() {
        try {
            seanceService = new SeanceService(new SeanceRepository(new DataBaseConnexion()));
        } catch (Exception e) {
            System.err.println("Info BD SeanceService : " + e.getMessage());
        }

        if (ListSeance != null) {
            configurerColonnes();
            chargerSeances();
            configurerRecherche();
        }
    }

    private void configurerColonnes() {
        colloneId.setCellValueFactory(new PropertyValueFactory<>("idSeance"));

        colloneFilm.setCellValueFactory(cell -> {
            Seance s = cell.getValue();
            String titre = (s.getFilm() != null) ? s.getFilm().getTitre() : null;
            return new SimpleStringProperty(titre != null ? titre : "");
        });

        colloneSalle.setCellValueFactory(cell -> {
            Seance s = cell.getValue();
            String nom = (s.getSalle() != null) ? s.getSalle().getNom() : null;
            return new SimpleStringProperty(nom != null ? nom : "");
        });

        colloneDate.setCellValueFactory(new PropertyValueFactory<>("dateSeance"));
        colloneHeure.setCellValueFactory(new PropertyValueFactory<>("heure"));
        collonePlaces.setCellValueFactory(new PropertyValueFactory<>("placesDispo"));

        ajouterAction();
    }

    public void ajouterAction() {
        colloneAction.setCellFactory(col -> new TableCell<Seance, Void>() {
            private final Button btnSuppr = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnSuppr);

            {
                btnSuppr.getStyleClass().add("btn-supprimer");
                conteneur.getStyleClass().add("box-actions");

                btnSuppr.setOnAction(event -> {
                    Seance seance = getTableView().getItems().get(getIndex());
                    supprimerSeance(seance);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : conteneur);
            }
        });
    }

    private void chargerSeances() {
        toutesLesSeances.clear();

        if (seanceService != null) {
            try {
                List<Seance> duRepo = seanceService.listerSeance();
                if (duRepo != null && !duRepo.isEmpty()) {
                    toutesLesSeances.addAll(duRepo);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger les séances depuis la BD : " + e.getMessage());
            }
        }

        // Données par défaut si la base est fermée ou vide
        if (toutesLesSeances.isEmpty()) {
            Film film1 = new Film("Inception", "Sci-Fi", 148, 9, "", null);
            Salle salle1 = new Salle("Salle 1 - Grand Écran", 150, "");
            Seance s1 = new Seance(1, salle1, film1, LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 120);

            Film film2 = new Film("Interstellar", "Sci-Fi", 169, 9, "", null);
            Salle salle2 = new Salle("Salle 2 - Standard", 100, "");
            Seance s2 = new Seance(2, salle2, film2, LocalDate.parse("2026-12-01"), LocalTime.parse("20:30"), 80);

            toutesLesSeances.add(s1);
            toutesLesSeances.add(s2);
        }

        afficherSeances(toutesLesSeances);
    }

    private void configurerRecherche() {
        if (bar_de_recherche != null) {
            bar_de_recherche.textProperty().addListener((obs, anc, nouv) -> recherche());
        }
    }

    @FXML
    public void recherche() {
        String filtre = (bar_de_recherche != null && bar_de_recherche.getText() != null)
                ? bar_de_recherche.getText().trim().toLowerCase()
                : "";
        List<Seance> resultat = new ArrayList<>();
        for (Seance s : toutesLesSeances) {
            String titre = (s.getFilm() != null && s.getFilm().getTitre() != null) ? s.getFilm().getTitre().toLowerCase() : "";
            String nomSalle = (s.getSalle() != null && s.getSalle().getNom() != null) ? s.getSalle().getNom().toLowerCase() : "";
            String date = (s.getDateSeance() != null) ? s.getDateSeance().toString().toLowerCase() : "";
            boolean matchFilm = titre.contains(filtre);
            boolean matchSalle = nomSalle.contains(filtre);
            boolean matchDate = date.contains(filtre);
            if (filtre.isEmpty() || matchFilm || matchSalle || matchDate) {
                resultat.add(s);
            }
        }
        afficherSeances(resultat);
    }

    private void afficherSeances(List<Seance> seances) {
        listeSeancesObservable.setAll(seances);
        ListSeance.setItems(listeSeancesObservable);
    }

    @FXML
    public void pageAjouter() throws IOException {
        MainController.changePage("Seance/SeanceAjouter");
    }

    private void supprimerSeance(Seance seance) {
        if (seance == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer cette séance ?",
                ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);

        confirmation.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.YES) {
                if (seanceService != null) {
                    try {
                        seanceService.supprimerSeance(seance.getIdSeance());
                    } catch (Exception e) {
                        System.err.println("Erreur suppression séance BD : " + e.getMessage());
                    }
                }
                toutesLesSeances.remove(seance);
                afficherSeances(toutesLesSeances);
            }
        });
    }
}
