package com.main.cinetrack.controllers.TarifController;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.main.App;
import com.main.cinetrack.model.Tarif;
import com.main.cinetrack.service.TarifService;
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
 * Controleur pour la consultation et la gestion des tarifs.
 * Niveau BTS SIO : copie du pattern SalleController.
 */
public class TarifController {

    @FXML
    private TableView<Tarif> ListTarif;

    @FXML
    private TableColumn<Tarif, Integer> colId;

    @FXML
    private TableColumn<Tarif, String> colNom;

    @FXML
    private TableColumn<Tarif, Number> colPrix;

    @FXML
    private TableColumn<Tarif, Void> colActions;

    @FXML
    private TextField bar_de_recherche;

    @FXML
    private Button ajouter;

    private final ObservableList<Tarif> listeTarifsObservable = FXCollections.observableArrayList();
    private final List<Tarif> tousLesTarifs = new ArrayList<>();

    private TarifService tarifService;

    public void initialize() {
        initialiserService();

        if (ListTarif != null) {
            configurerColonnes();
            chargerTarifs();
            configurerRecherche();
        }
    }

    private void initialiserService() {
        try {
            this.tarifService = App.getTarifService();
        } catch (Exception e) {
            System.err.println("Info BD TarifService : " + e.getMessage());
        }
    }

    private void configurerColonnes() {
        if (colId != null) {
            colId.setCellValueFactory(new PropertyValueFactory<>("idTarif"));
        }
        if (colNom != null) {
            colNom.setCellValueFactory(new PropertyValueFactory<>("typeTarif"));
        }
        if (colPrix != null) {
            colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
            colPrix.setCellFactory(col -> new TableCell<Tarif, Number>() {
                @Override
                protected void updateItem(Number prix, boolean empty) {
                    super.updateItem(prix, empty);
                    if (empty || prix == null) {
                        setText(null);
                    } else {
                        setText(String.format("%.2f RS", prix.doubleValue()));
                    }
                }
            });
        }
        if (colActions != null) {
            configurerColonneActions();
        }
    }

    private void configurerColonneActions() {
        colActions.setCellFactory(col -> new TableCell<Tarif, Void>() {
            private final Button btnSuppr = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnSuppr);

            {
                btnSuppr.getStyleClass().add("btn-supprimer");
                conteneur.getStyleClass().add("box-actions");

                btnSuppr.setOnAction(event -> {
                    Tarif tarif = getTableView().getItems().get(getIndex());
                    supprimerTarif(tarif);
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

    private void chargerTarifs() {
        tousLesTarifs.clear();

        if (tarifService != null) {
            try {
                List<Tarif> duRepo = tarifService.listerTarif();
                if (duRepo != null && !duRepo.isEmpty()) {
                    tousLesTarifs.addAll(duRepo);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger les tarifs depuis la BD : " + e.getMessage());
            }
        }

        afficherTarifs(tousLesTarifs);
    }

    private void configurerRecherche() {
        if (bar_de_recherche != null) {
            bar_de_recherche.textProperty().addListener((obs, anc, nouv) -> {
                String filtre = (nouv == null) ? "" : nouv.trim().toLowerCase();
                List<Tarif> resultat = new ArrayList<>();
                for (Tarif t : tousLesTarifs) {
                    if (t.getTypeTarif() != null && t.getTypeTarif().toLowerCase().contains(filtre)) {
                        resultat.add(t);
                    }
                }
                afficherTarifs(resultat);
            });
        }
    }

    private void afficherTarifs(List<Tarif> tarifs) {
        listeTarifsObservable.setAll(tarifs);
        ListTarif.setItems(listeTarifsObservable);
    }

    @FXML
    public void pageAjouter() throws IOException {
        MainController.changePage("Tarif/TarifAjouter");
    }

    public void supprimerTarif(Tarif tarif) {
        if (tarif == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer le tarif \"" + tarif.getTypeTarif() + "\" ?",
                ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);

        confirmation.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.YES) {
                if (tarifService != null) {
                    try {
                        tarifService.supprimerTarif(tarif.getIdTarif());
                    } catch (Exception e) {
                        System.err.println("Erreur suppression BD : " + e.getMessage());
                    }
                }
                tousLesTarifs.remove(tarif);
                afficherTarifs(tousLesTarifs);
            }
        });
    }
}
