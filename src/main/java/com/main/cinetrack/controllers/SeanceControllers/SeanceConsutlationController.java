package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.enums.FiltreSeance;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.SeanceRepository;
import com.main.cinetrack.service.SeanceService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.time.LocalDate;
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
    private TableColumn<Seance, String> colloneDate;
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
        colloneId.setCellValueFactory(new PropertyValueFactory<>("idSeance"));
        colloneFilm.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colloneSalle.setCellValueFactory(new PropertyValueFactory<>("idSalle"));
        colloneDate.setCellValueFactory(new PropertyValueFactory<>("dateSeance"));
        colloneNbPlaces.setCellValueFactory(new PropertyValueFactory<>("placesDispo"));

        colloneSalle.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer idSalle, boolean empty) {
                super.updateItem(idSalle, empty);
                setText(empty || idSalle == null ? null : "Salle " + idSalle);
            }
        });

        colloneDate.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate d = empty ? null : versLocalDate(date);
                setText(empty ? null : (d != null ? d.format(FORMAT_AFFICHAGE) : date));
            }
        });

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
            toutesLesSeances.add(new Seance(6, "Top Gun : Maverick", 1, "12/10/2026", "20:30", 42));
            toutesLesSeances.add(new Seance(5, "Oppenheimer", 2, "13/10/2026", "18:00", 18));
            toutesLesSeances.add(new Seance(4, "Barbie", 3, "14/10/2026", "15:00", 2));
            toutesLesSeances.add(new Seance(3, "Killers of the Flower Moon", 4, "15/10/2026", "21:00", 12));
            toutesLesSeances.add(new Seance(2, "Dune : Part Two", 5, "16/10/2026", "19:30", 31));
            toutesLesSeances.add(new Seance(1, "The Zone of Interest", 6, "17/10/2026", "17:00", 5));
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
        LocalDate d = versLocalDate(s.getDateSeance());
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
                "Voulez-vous vraiment supprimer la séance de \"" + seance.getTitre() + "\" ?",
                ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);
        confirmation.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.YES) {
                // TODO : appeler le service quand SeanceRepository.supprimer sera implémenté
                toutesLesSeances.remove(seance);
                recherche();
            }
        });
    }
}
