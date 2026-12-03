package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.SeanceRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.format.DateTimeFormatter;

/** <<Controller>> Liste des séances */
public class SeanceConsutlationController {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_HEURE = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private TableView<Seance> ListSeance;
    @FXML private TableColumn<Seance, Integer> colloneId;
    @FXML private TableColumn<Seance, String> colloneFilm;
    @FXML private TableColumn<Seance, String> colloneSalle;
    @FXML private TableColumn<Seance, String> colloneDate;
    @FXML private TableColumn<Seance, String> colloneHeure;
    @FXML private TableColumn<Seance, Integer> collonePlaces;
    @FXML private TableColumn<Seance, Void> colloneAction;
    @FXML private Button AjouterSeance;
    @FXML private TextField bar_de_recherche;

    private final ObservableList<Seance> seances = FXCollections.observableArrayList();
    private FilteredList<Seance> filtrees;
    private SeanceRepository repository;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerRecherche();

        // La page s'affiche même si la base de données est indisponible
        try {
            repository = new SeanceRepository(new DataBaseConnexion());
            charger();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurerColonnes() {
        colloneId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdSeance()).asObject());
        colloneFilm.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFilm() != null ? c.getValue().getFilm().getTitre() : ""));
        colloneSalle.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSalle() != null ? c.getValue().getSalle().getNom() : ""));
        colloneDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateSeance() != null ? c.getValue().getDateSeance().format(FORMAT_DATE) : ""));
        colloneHeure.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getHeure() != null ? c.getValue().getHeure().format(FORMAT_HEURE) : ""));
        collonePlaces.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPlacesDispo()).asObject());

        colloneAction.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnModifier, btnSupprimer);

            {
                btnModifier.getStyleClass().add("btn-modifier");
                btnSupprimer.getStyleClass().add("btn-supprimer");
                conteneur.getStyleClass().add("box-actions");
                btnModifier.setOnAction(e -> modifier(getTableView().getItems().get(getIndex())));
                btnSupprimer.setOnAction(e -> supprimer(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : conteneur);
            }
        });

        filtrees = new FilteredList<>(seances, s -> true);
        ListSeance.setItems(filtrees);
    }

    private void configurerRecherche() {
        bar_de_recherche.textProperty().addListener((obs, ancien, nouveau) -> recherche());
    }

    private void charger() {
        seances.setAll(repository.findAll());
    }

    @FXML
    public void recherche() {
        String q = bar_de_recherche.getText() == null ? "" : bar_de_recherche.getText().toLowerCase().trim();
        filtrees.setPredicate(s -> q.isEmpty()
                || (s.getFilm() != null && s.getFilm().getTitre().toLowerCase().contains(q))
                || (s.getSalle() != null && s.getSalle().getNom().toLowerCase().contains(q))
                || (s.getDateSeance() != null && s.getDateSeance().toString().contains(q)));
    }

    @FXML
    public void ajouterAction() {
        SeanceFromController.setSeanceAModifier(null);
        ouvrirFormulaire();
    }

    private void modifier(Seance seance) {
        SeanceFromController.setSeanceAModifier(seance);
        ouvrirFormulaire();
    }

    private void ouvrirFormulaire() {
        try {
            MainController.changePage("Seance/SeanceAjouter");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void supprimer(Seance seance) {
        if (seance == null) return;
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer cette séance ?", ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);
        confirmation.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.YES) {
                try {
                    repository.supprimer(seance.getIdSeance());
                    seances.remove(seance);
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Suppression impossible : " + e.getMessage()).show();
                }
            }
        });
    }
}
