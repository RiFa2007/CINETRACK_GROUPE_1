package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
<<<<<<< HEAD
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
=======
import com.main.cinetrack.enums.FiltreSeance;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.SeanceRepository;
import com.main.cinetrack.service.SeanceService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** <<Controller>> Consultation des séances (recherche avec filtre par date). */
public class SeanceConsutlationController {

    private static final DateTimeFormatter FORMAT_AFFICHAGE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private TableView<Seance> ListSeance;
    @FXML
    private TableColumn<Seance, Integer> colloneId;
    @FXML
    private TableColumn<Seance, String> colloneFilm;
    @FXML
    private TableColumn<Seance, Integer> colloneSalle;
    @FXML
    private TableColumn<Seance, LocalDate> colloneDate;
    @FXML
    private TableColumn<Seance, Integer> colloneNbPlaces;
    @FXML
    private TableColumn<Seance, Void> colloneModifier;
    @FXML
    private TableColumn<Seance, Void> colloneSupprimer;

    @FXML
    private Button AjouterSeance;
    @FXML
    private TextField bar_de_recherche;
    @FXML
    private Button btnFiltre;
    @FXML
    private HBox boiteFiltre;
    @FXML
    private ToggleButton btnDate;
    @FXML
    private DatePicker datePickerFiltre;
    @FXML
    private Button btnEffacer;

    private final List<Seance> toutesLesSeances = new ArrayList<>();
    private SeanceService seanceService;

    @FXML
    public void initialize() {
        try {
            seanceService = new SeanceService(new SeanceRepository(new DataBaseConnexion()));
        } catch (Exception e) {
            System.err.println("Info BD SeanceService : " + e.getMessage());
        }

        configurerColonnes();
        chargerSeances();

        // Le seul filtre disponible est la date
        datePickerFiltre.setConverter(new javafx.util.converter.LocalDateStringConverter(FORMAT_AFFICHAGE, FORMAT_AFFICHAGE));
        bar_de_recherche.textProperty().addListener((obs, ancien, nouveau) -> recherche());
        datePickerFiltre.valueProperty().addListener((obs, ancien, nouveau) -> recherche());
        btnDate.selectedProperty().addListener((obs, ancien, nouveau) -> recherche());
        // Empêche de désélectionner la pastille (un seul filtre : la date)
        btnDate.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, e -> {
            if (btnDate.isSelected()) e.consume();
        });
    }

    private void configurerColonnes() {
        colloneId.setCellValueFactory(cd ->
                new ReadOnlyObjectWrapper<>(cd.getValue().getIdSeance()));

        colloneFilm.setCellValueFactory(cd ->
                new ReadOnlyStringWrapper(cd.getValue().getFilm().getTitre()));

        colloneSalle.setCellValueFactory(cd ->
                new ReadOnlyObjectWrapper<>(cd.getValue().getSalle().getIdSalle()));

        colloneDate.setCellValueFactory(cd ->
                new ReadOnlyObjectWrapper<>(cd.getValue().getDateSeance()));

        colloneNbPlaces.setCellValueFactory(cd ->
                new ReadOnlyObjectWrapper<>(cd.getValue().getPlacesDispo()));

        colloneSalle.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer idSalle, boolean empty) {
                super.updateItem(idSalle, empty);
                setText(empty || idSalle == null ? null : "Salle " + idSalle);
            }
        });

        colloneDate.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : date.format(FORMAT_AFFICHAGE));
            }
        });

        // Pas de tri sur les colonnes de boutons
        colloneModifier.setSortable(false);
        colloneSupprimer.setSortable(false);

        ListSeance.setPlaceholder(new Label("Aucune séance"));

        ajouterAction();
    }
    /** Ajoute les boutons « Modifier » et « Supprimer » dans leurs colonnes. */
    public void ajouterAction() {
        colloneModifier.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Modifier");
            {
                btn.getStyleClass().add("btn-modifier");
                btn.setOnAction(e -> modifierSeance(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        colloneSupprimer.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Supprimer");
            {
                btn.getStyleClass().add("btn-supprimer");
                btn.setOnAction(e -> supprimerSeance(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void chargerSeances() {
        toutesLesSeances.clear();
        if (seanceService != null) {
            try {
                List<Seance> duRepo = seanceService.listerSeances();
                if (duRepo != null) toutesLesSeances.addAll(duRepo);
            } catch (Exception e) {
                System.err.println("Impossible de charger les séances : " + e.getMessage());
            }
        }

        // Repository pas encore implémenté : données de la maquette Figma pour l'affichage
        if (toutesLesSeances.isEmpty()) {
        // Salles (nom, capacité, équipement) : valeurs à compléter
            Salle salle1 = new Salle("Salle 1", 0, null);
            Salle salle2 = new Salle("Salle 2", 0, null);
            Salle salle3 = new Salle("Salle 3", 0, null);
            Salle salle4 = new Salle("Salle 4", 0, null);
            Salle salle5 = new Salle("Salle 5", 0, null);
            Salle salle6 = new Salle("Salle 6", 0, null);

        // Films (titre, genre, durée, note, synopsis, null) : valeurs à compléter
            Film topGun      = new Film("Top Gun : Maverick", "", 0, 0, "", null);
            Film oppenheimer = new Film("Oppenheimer", "", 0, 0, "", null);
            Film barbie      = new Film("Barbie", "", 0, 0, "", null);
            Film killers     = new Film("Killers of the Flower Moon", "", 0, 0, "", null);
            Film dune        = new Film("Dune : Part Two", "", 0, 0, "", null);
            Film zone        = new Film("The Zone of Interest", "", 0, 0, "", null);

        // Séances (id, salle, film, date, heure, placesDispo)
            toutesLesSeances.add(new Seance(6, salle1, topGun,      LocalDate.of(2026, 10, 12), LocalTime.of(20, 30), 42));
            toutesLesSeances.add(new Seance(5, salle2, oppenheimer, LocalDate.of(2026, 10, 13), LocalTime.of(18, 0),  18));
            toutesLesSeances.add(new Seance(4, salle3, barbie,      LocalDate.of(2026, 10, 14), LocalTime.of(15, 0),  2));
            toutesLesSeances.add(new Seance(3, salle4, killers,     LocalDate.of(2026, 10, 15), LocalTime.of(21, 0),  12));
            toutesLesSeances.add(new Seance(2, salle5, dune,        LocalDate.of(2026, 10, 16), LocalTime.of(19, 30), 31));
            toutesLesSeances.add(new Seance(1, salle6, zone,        LocalDate.of(2026, 10, 17), LocalTime.of(17, 0),  5));
        }
        recherche();
    }

    /** Filtre ListSeance par date : date choisie dans le DatePicker et/ou texte saisi dans la barre. */
    public void recherche() {
        FiltreSeance filtre = FiltreSeance.DATE;
        String texte = bar_de_recherche.getText() == null ? "" : bar_de_recherche.getText().trim();
        LocalDate dateChoisie = datePickerFiltre.getValue();

        List<Seance> resultat = new ArrayList<>();
        for (Seance s : toutesLesSeances) {
            if (correspond(s, filtre, texte, dateChoisie)) resultat.add(s);
        }
        ListSeance.setItems(FXCollections.observableArrayList(resultat));
    }

    private boolean correspond(Seance s, FiltreSeance filtre, String texte, LocalDate dateChoisie) {
        if (filtre != FiltreSeance.DATE) return true;
        LocalDate d = s.getDateSeance();
        if (dateChoisie != null && !dateChoisie.equals(d)) return false;
        if (!texte.isEmpty()) {
            String affichee = d != null ? d.format(FORMAT_AFFICHAGE) : String.valueOf(s.getDateSeance());
            return affichee.contains(texte);
        }
        return true;
    }

    /** Accepte « dd/MM/yyyy » et « yyyy-MM-dd » (format SQL). */
    private LocalDate versLocalDate(String date) {
        if (date == null) return null;
        try {
            return LocalDate.parse(date.trim(), FORMAT_AFFICHAGE);
        } catch (DateTimeParseException e1) {
            try {
                return LocalDate.parse(date.trim());
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    @FXML
    private void onBoutonFiltre() {
        boolean afficher = !boiteFiltre.isVisible();
        boiteFiltre.setVisible(afficher);
        boiteFiltre.setManaged(afficher);
    }

    @FXML
    private void onEffacerFiltre() {
        datePickerFiltre.setValue(null);
        bar_de_recherche.clear();
        recherche();
    }

    @FXML
    public void pageAjouter() throws IOException {
        SeanceFromController.setSeanceAModifier(null);
        MainController.changePage("Seance/SeanceAjouter");
    }

    private void modifierSeance(Seance seance) {
        try {
            SeanceFromController.setSeanceAModifier(seance);
            MainController.changePage("Seance/SeanceAjouter");
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    private void supprimerSeance(Seance seance) {
        if (seance == null) return;
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment supprimer la séance de \"" + seance.getFilm().getGenre() + "\" ?",
                ButtonType.YES, ButtonType.NO);
>>>>>>> 50b58af0593e7be36e45d8a23e40c8aae198b34c
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);
        confirmation.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.YES) {
<<<<<<< HEAD
                try {
                    repository.supprimer(seance.getIdSeance());
                    seances.remove(seance);
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Suppression impossible : " + e.getMessage()).show();
                }
=======
                // TODO : appeler le service quand SeanceRepository.supprimer sera implémenté
                toutesLesSeances.remove(seance);
                recherche();
>>>>>>> 50b58af0593e7be36e45d8a23e40c8aae198b34c
            }
        });
    }
}
