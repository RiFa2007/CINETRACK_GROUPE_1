package com.main.cinetrack.controllers.SalleController;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.repository.SalleRepository;
import com.main.cinetrack.service.SalleService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur pour la consultation et la gestion des salles.
 * Niveau BTS SIO : simple, lisible et robuste.
 */
public class SalleController {

    @FXML
    private TableView<Salle> ListSalle;

    @FXML
    private TableColumn<Salle, Integer> colId;

    @FXML
    private TableColumn<Salle, String> colNom;

    @FXML
    private TableColumn<Salle, Integer> colCapacite;

    @FXML
    private TableColumn<Salle, String> colEquipement;

    @FXML
    private TableColumn<Salle, Void> colActions;

    @FXML
    private TextField bar_de_recherche;

    @FXML
    private Button ajouter;

    // Champs pour compatibilité avec le formulaire si utilisé dans la même vue
    @FXML
    private TextField nom;
    @FXML
    private TextField capacite;
    @FXML
    private TextField equipement;

    private final ObservableList<Salle> listeSallesObservable = FXCollections.observableArrayList();
    private final List<Salle> toutesLesSalles = new ArrayList<>();

    private SalleService salleService;

    public void initialize() {
        initialiserService();

        if (ListSalle != null) {
            configurerColonnes();
            chargerSalles();
            configurerRecherche();
        }
    }

    private void initialiserService() {
        try {
            DataBaseConnexion db = new DataBaseConnexion();
            SalleRepository repo = new SalleRepository(db);
            this.salleService = new SalleService(repo, null);
        } catch (Exception e) {
            // Si la base n'est pas encore connectée, on continue avec les données de test
            System.err.println("Info BD SalleService : " + e.getMessage());
        }
    }

    private void configurerColonnes() {
        if (colId != null) {
            colId.setCellValueFactory(new PropertyValueFactory<>("idSalle"));
        }
        if (colNom != null) {
            colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        }
        if (colCapacite != null) {
            colCapacite.setCellValueFactory(new PropertyValueFactory<>("capacite"));
            // Affichage formaté pour les places
            colCapacite.setCellFactory(col -> new TableCell<Salle, Integer>() {
                @Override
                protected void updateItem(Integer places, boolean empty) {
                    super.updateItem(places, empty);
                    if (empty || places == null) {
                        setText(null);
                    } else {
                        setText(places + " places");
                    }
                }
            });
        }
        if (colEquipement != null) {
            colEquipement.setCellValueFactory(new PropertyValueFactory<>("equipement"));
        }
        if (colActions != null) {
            configurerColonneActions();
        }
    }

    private void configurerColonneActions() {
        colActions.setCellFactory(col -> new TableCell<Salle, Void>() {
            private final Button btnSuppr = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnSuppr);

            {
                btnSuppr.getStyleClass().add("btn-supprimer");
                conteneur.getStyleClass().add("box-actions");

                btnSuppr.setOnAction(event -> {
                    Salle salle = getTableView().getItems().get(getIndex());
                    supprimerSalle(salle);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(conteneur);
                }
            }
        });
    }

    private void chargerSalles() {
        toutesLesSalles.clear();

        // Tentative de lecture en base
        if (salleService != null) {
            try {
                List<Salle> duRepo = salleService.listerSalle();
                if (duRepo != null && !duRepo.isEmpty()) {
                    toutesLesSalles.addAll(duRepo);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger les salles depuis la BD : " + e.getMessage());
            }
        }

        // Si la base est vide ou injoignable, on injecte des données par défaut pour l'affichage
        if (toutesLesSalles.isEmpty()) {
            toutesLesSalles.add(new Salle(1, "Salle 1 - Grand Écran", 200, "Dolby Atmos, 4K Laser"));
            toutesLesSalles.add(new Salle(2, "Salle 2 - Standard", 120, "Son 7.1, Numérique"));
            toutesLesSalles.add(new Salle(3, "Salle 3 - 3D Passion", 80, "RealD 3D, Son 5.1"));
        }

        afficherSalles(toutesLesSalles);
    }

    private void configurerRecherche() {
        if (bar_de_recherche != null) {
            bar_de_recherche.textProperty().addListener((obs, anc, nouv) -> {
                String filtre = (nouv == null) ? "" : nouv.trim().toLowerCase();
                List<Salle> resultat = new ArrayList<>();
                for (Salle s : toutesLesSalles) {
                    if (s.getNom() != null && s.getNom().toLowerCase().contains(filtre)) {
                        resultat.add(s);
                    }
                }
                afficherSalles(resultat);
            });
        }
    }

    private void afficherSalles(List<Salle> salles) {
        listeSallesObservable.setAll(salles);
        ListSalle.setItems(listeSallesObservable);
    }

    @FXML
    public void pageAjouter() throws IOException {
        MainController.changePage("Salle/SalleAjouter");
    }

    public void supprimerSalle(Salle salle) {
        if (salle == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer la salle \"" + salle.getNom() + "\" ?",
                ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);

        confirmation.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.YES) {
                if (salleService != null) {
                    try {
                        salleService.supprimerSalle(salle.getIdSalle());
                    } catch (Exception e) {
                        System.err.println("Erreur suppression BD : " + e.getMessage());
                    }
                }
                toutesLesSalles.remove(salle);
                afficherSalles(toutesLesSalles);
            }
        });
    }

    // Méthodes pour compatibilité avec le diagramme
    public void ajouterSalle() {
        try {
            pageAjouter();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void supprimerSalle() {
        if (ListSalle != null) {
            Salle s = ListSalle.getSelectionModel().getSelectedItem();
            if (s != null) {
                supprimerSalle(s);
            }
        }
    }

    public void modifierSalle() {
        // Optionnel : modification de salle
    }
}
