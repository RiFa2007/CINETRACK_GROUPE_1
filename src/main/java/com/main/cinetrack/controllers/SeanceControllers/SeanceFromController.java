package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.exception.FilmIntrouvableException;
import com.main.cinetrack.exception.SalleIntrouvableException;
import com.main.cinetrack.exception.SalleOccupeeException;
import com.main.cinetrack.exception.SeanceInvalideException;
import com.main.cinetrack.main.App;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.service.FilmService;
import com.main.cinetrack.service.SalleService;
import com.main.cinetrack.service.SeanceService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Contrôleur du formulaire de création / modification d'une séance.
 */
public class SeanceFromController {

    // Séance en cours de modification (null = création). Renseignée par la page liste.
    private static Seance seanceAModifier;

    public static void setSeanceAModifier(Seance seance) {
        seanceAModifier = seance;
    }

    @FXML private Label titreForm;
    @FXML private ChoiceBox<Film> Film;
    @FXML private ChoiceBox<Salle> Salle;
    @FXML private DatePicker Date;
    @FXML private TextField Heure;
    @FXML private TextField nb_place_disponible;
    @FXML private Button btnValider;

    private SeanceService seanceService;
    private FilmService filmService;
    private SalleService salleService;

    @FXML
    public void initialize() {
        try {
            seanceService = App.getSeanceService();
            filmService = App.getFilmService();
            salleService = App.getSalleService();
        } catch (Exception e) {
            System.err.println("Info BD SeanceFromController : " + e.getMessage());
        }

        configurerAffichageChoix();
        chargerFilmsEtSalles();

        if (seanceAModifier != null) {
            preRemplir(seanceAModifier);
        } else if (Date != null) {
            Date.setValue(LocalDate.now());
        }

        // Listener ajouté APRÈS le pré-remplissage pour ne pas écraser
        // le nombre de places d'une séance en modification
        if (Salle != null) {
            Salle.getSelectionModel().selectedItemProperty().addListener((obs, anc, nouv) -> {
                if (nouv != null && nb_place_disponible != null) {
                    nb_place_disponible.setText(String.valueOf(nouv.getCapacite()));
                }
            });
        }
    }

    private void configurerAffichageChoix() {
        if (Film != null) {
            Film.setConverter(new StringConverter<Film>() {
                @Override
                public String toString(Film f) {
                    return f == null ? "" : f.getTitre();
                }

                @Override
                public Film fromString(String string) {
                    return null;
                }
            });
        }
        if (Salle != null) {
            Salle.setConverter(new StringConverter<Salle>() {
                @Override
                public String toString(Salle s) {
                    return s == null ? "" : s.getNom() + " (" + s.getCapacite() + " places)";
                }

                @Override
                public Salle fromString(String string) {
                    return null;
                }
            });
        }
    }

    private void chargerFilmsEtSalles() {
        if (Film != null) {
            try {
                List<Film> films = (filmService != null) ? filmService.listeFilm() : null;
                if (films != null && !films.isEmpty()) {
                    Film.getItems().setAll(films);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger les films : " + e.getMessage());
            }
        }

        if (Salle != null) {
            try {
                List<Salle> salles = (salleService != null) ? salleService.listerSalle() : null;
                if (salles != null && !salles.isEmpty()) {
                    Salle.getItems().setAll(salles);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger les salles : " + e.getMessage());
            }
        }
    }

    private void preRemplir(Seance s) {
        titreForm.setText("Modifier la séance");
        btnValider.setText("Enregistrer");
        Date.setValue(s.getDateSeance());
        Heure.setText(s.getHeure() != null ? s.getHeure().toString() : "");
        nb_place_disponible.setText(String.valueOf(s.getPlacesDispo()));
        // On retrouve le film et la salle de la liste par leur nom
        for (Film f : Film.getItems()) {
            if (s.getFilm() != null && f.getTitre().equals(s.getFilm().getTitre())) Film.setValue(f);
        }
        for (Salle sa : Salle.getItems()) {
            if (s.getSalle() != null && sa.getNom().equals(s.getSalle().getNom())) Salle.setValue(sa);
        }
    }

    @FXML
    public void valider() {
        Film filmChoisi = (Film != null) ? Film.getValue() : null;
        Salle salleChoisie = (Salle != null) ? Salle.getValue() : null;
        LocalDate dateChoisie = (Date != null) ? Date.getValue() : null;
        String heureTxt = (Heure != null && Heure.getText() != null) ? Heure.getText().trim() : "";
        String placesTxt = (nb_place_disponible != null && nb_place_disponible.getText() != null)
                ? nb_place_disponible.getText().trim()
                : "";

        if (filmChoisi == null || salleChoisie == null || dateChoisie == null || heureTxt.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Veuillez renseigner le film, la salle, la date et l'heure.").showAndWait();
            return;
        }

        int places;
        try {
            places = Integer.parseInt(placesTxt);
            if (places < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Le nombre de places doit être un entier positif.").showAndWait();
            return;
        }

        LocalTime heureChoisie;
        try {
            heureChoisie = LocalTime.parse(heureTxt);
        } catch (DateTimeParseException e) {
            new Alert(Alert.AlertType.WARNING, "L'heure doit être au format HH:mm (ex : 20:30).").showAndWait();
            return;
        }

        if (seanceService == null) {
            new Alert(Alert.AlertType.ERROR, "Service Séance indisponible.").showAndWait();
            return;
        }

        try {
            if (seanceAModifier == null) {
                seanceService.ajouterSeance(new Seance(filmChoisi, salleChoisie, dateChoisie, heureChoisie, places));
            } else {
                seanceAModifier.setFilm(filmChoisi);
                seanceAModifier.setSalle(salleChoisie);
                seanceAModifier.setDateSeance(dateChoisie);
                seanceAModifier.setHeure(heureChoisie);
                seanceAModifier.setPlacesDispo(places);
                seanceService.modifierSeance(seanceAModifier); // voir remarque ci-dessous
            }
        } catch (SeanceInvalideException | SalleOccupeeException
                 | FilmIntrouvableException | SalleIntrouvableException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            return;
        } catch (DaoException | java.sql.SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, "Erreur base de données : " + e.getMessage()).showAndWait();
            return;
        }

        Alert alerte = new Alert(Alert.AlertType.INFORMATION,
                seanceAModifier == null ? "La séance a été ajoutée avec succès !"
                        : "La séance a été modifiée avec succès !");
        alerte.setHeaderText(null);
        alerte.showAndWait();
        retour();
    }

    @FXML
    public void retour() {
        seanceAModifier = null;
        try {
            MainController.changePage("Seance/SeanceConsultation");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}