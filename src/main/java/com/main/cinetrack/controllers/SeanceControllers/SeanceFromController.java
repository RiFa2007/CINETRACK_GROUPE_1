package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.exception.DaoException;
import com.main.cinetrack.exception.FilmIntrouvableException;
import com.main.cinetrack.exception.SalleIntrouvableException;
import com.main.cinetrack.exception.SalleOccupeeException;
import com.main.cinetrack.exception.SeanceInvalideException;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.FilmRepository;
import com.main.cinetrack.repository.SalleRepository;
import com.main.cinetrack.repository.SeanceRepository;
import com.main.cinetrack.service.FilmService;
import com.main.cinetrack.service.SalleService;
import com.main.cinetrack.service.SeanceService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Contrôleur du formulaire d'ajout d'une séance.
 */
public class SeanceFromController {

    @FXML
    private ChoiceBox<Film> Film;

    @FXML
    private ChoiceBox<Salle> Salle;

    @FXML
    private DatePicker Date;

    @FXML
    private TextField Heure;

    @FXML
    private TextField nb_place_disponible;

    private SeanceService seanceService;
    private FilmService filmService;
    private SalleService salleService;

    @FXML
    public void initialize() {
        try {
            DataBaseConnexion db = new DataBaseConnexion();
            seanceService = new SeanceService(new SeanceRepository(db), new FilmRepository(db), new SalleRepository(db));
            filmService = new FilmService(new FilmRepository(db));
            salleService = new SalleService(new SalleRepository(db), new SeanceRepository(db));
        } catch (Exception e) {
            System.err.println("Info BD SeanceFromController : " + e.getMessage());
        }

        configurerAffichageChoix();
        chargerFilmsEtSalles();

        if (Date != null) {
            Date.setValue(LocalDate.now());
        }

        // Remplit automatiquement les places disponibles avec la capacité de la salle choisie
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
            if (Film.getItems().isEmpty()) {
                Film.getItems().add(new Film(1, "Inception", "Science-Fiction", 148, 9.0, "", null));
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
            if (Salle.getItems().isEmpty()) {
                Salle.getItems().add(new Salle(1, "Salle 1 - Grand Écran", 200, "Dolby Atmos"));
                Salle.getItems().add(new Salle(2, "Salle 2 - Standard", 120, "Numérique"));
            }
        }
    }

    @FXML
    public void Ajouter() {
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
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Le nombre de places doit être un entier valide.").showAndWait();
            return;
        }

        if (seanceService == null) {
            new Alert(Alert.AlertType.ERROR, "Service Séance indisponible.").showAndWait();
            return;
        }

        LocalTime heureChoisie;
        try {
            heureChoisie = LocalTime.parse(heureTxt);
        } catch (Exception e) {
            new Alert(Alert.AlertType.WARNING, "L'heure doit être au format HH:mm.").showAndWait();
            return;
        }

        Seance nouvelleSeance = new Seance(
                filmChoisi,
                salleChoisie,
                dateChoisie,
                heureChoisie,
                places
        );

        try {
            seanceService.ajouterSeance(nouvelleSeance);
        } catch (SeanceInvalideException | SalleOccupeeException
                | FilmIntrouvableException | SalleIntrouvableException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            return;
        } catch (DaoException | java.sql.SQLException | ClassNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, "Erreur base de données : " + e.getMessage()).showAndWait();
            return;
        }

        Alert alerte = new Alert(Alert.AlertType.INFORMATION, "La séance a été ajoutée avec succès !");
        alerte.setHeaderText(null);
        alerte.showAndWait();
        retourConsultation();
    }

    public void Modifier() {
        Ajouter();
    }

    @FXML
    public void retourConsultation() {
        try {
            MainController.changePage("Seance/SeanceConsultation");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
