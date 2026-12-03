package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.FilmRepository;
import com.main.cinetrack.repository.SalleRepository;
import com.main.cinetrack.repository.SeanceRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** <<Controller>> Formulaire de création / modification d'une séance */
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

    private SeanceRepository seanceRepository;

    @FXML
    public void initialize() {
        Film.setConverter(new StringConverter<>() {
            @Override public String toString(Film f) { return f == null ? "" : f.getTitre(); }
            @Override public Film fromString(String s) { return null; }
        });
        Salle.setConverter(new StringConverter<>() {
            @Override public String toString(Salle s) { return s == null ? "" : s.getNom(); }
            @Override public Salle fromString(String s) { return null; }
        });

        try {
            DataBaseConnexion db = new DataBaseConnexion();
            seanceRepository = new SeanceRepository(db);
            Film.getItems().setAll(new FilmRepository(db).findAll());
            Salle.getItems().setAll(new SalleRepository(db).findAll());
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (seanceAModifier != null) {
            preRemplir(seanceAModifier);
        } else {
            Date.setValue(LocalDate.now());
        }
    }

    private void preRemplir(Seance s) {
        titreForm.setText("Modifier la séance");
        btnValider.setText("Enregistrer");
        Date.setValue(s.getDateSeance());
        Heure.setText(s.getHeure() != null ? s.getHeure().toString() : "");
        nb_place_disponible.setText(String.valueOf(s.getPlacesDispo()));
        // On retrouve le film et la salle de la liste par leur nom (le mapper de lecture ne remonte pas leurs id)
        for (Film f : Film.getItems()) {
            if (s.getFilm() != null && f.getTitre().equals(s.getFilm().getTitre())) Film.setValue(f);
        }
        for (Salle sa : Salle.getItems()) {
            if (s.getSalle() != null && sa.getNom().equals(s.getSalle().getNom())) Salle.setValue(sa);
        }
    }

    @FXML
    public void valider() {
        LocalDate date = Date.getValue();
        Film film = Film.getValue();
        Salle salle = Salle.getValue();

        if (date == null || film == null || salle == null) {
            alerte("La date, le film et la salle sont obligatoires.");
            return;
        }

        LocalTime heure;
        try {
            heure = LocalTime.parse(Heure.getText().trim());
        } catch (DateTimeParseException | NullPointerException e) {
            alerte("L'heure doit être au format HH:mm (ex : 20:30).");
            return;
        }

        int places;
        try {
            places = Integer.parseInt(nb_place_disponible.getText().trim());
            if (places < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            alerte("Le nombre de places doit être un entier positif.");
            return;
        }

        try {
            if (seanceAModifier == null) {
                seanceRepository.ajouter(new Seance(film, salle, date, heure, places));
            } else {
                seanceAModifier.setFilm(film);
                seanceAModifier.setSalle(salle);
                seanceAModifier.setDateSeance(date);
                seanceAModifier.setHeure(heure);
                seanceAModifier.setPlacesDispo(places);
                seanceRepository.modifier(seanceAModifier);
            }
            retour();
        } catch (Exception e) {
            e.printStackTrace();
            alerte("Enregistrement impossible : " + e.getMessage());
        }
    }

    @FXML
    public void retour() {
        seanceAModifier = null;
        try {
            MainController.changePage("Seance/SeanceConsultation");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void alerte(String message) {
        new Alert(Alert.AlertType.WARNING, message).show();
    }
}
