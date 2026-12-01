package com.main.cinetrack.controllers.SeanceControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.model.Seance;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** <<Controller>> Formulaire de création / modification d'une séance. */
public class SeanceFromController {

    private static final DateTimeFormatter FORMAT_AFFICHAGE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Séance à modifier (null = création). Renseignée par la page de consultation. */
    private static Seance seanceAModifier;

    public static void setSeanceAModifier(Seance seance) {
        seanceAModifier = seance;
    }

    @FXML
    private ChoiceBox<String> Film;

    @FXML
    private ChoiceBox<String> Salle;

    @FXML
    private DatePicker Date;

    // Champ texte au format HH:mm (la maquette Figma montre un simple champ avec icône)
    @FXML
    private TextField Heure;

    @FXML
    private TextField nb_place_disponible;

    @FXML
    public void initialize() {
        Date.setConverter(new javafx.util.converter.LocalDateStringConverter(FORMAT_AFFICHAGE, FORMAT_AFFICHAGE));

        // TODO : remplir Film et Salle depuis FilmService / SalleService quand les listes seront reliées
        if (seanceAModifier != null) {
            Film.getItems().add(seanceAModifier.getFilm().getTitre());
            Film.setValue(seanceAModifier.getFilm().getTitre());
            Salle.getItems().add("Salle " + seanceAModifier.getSalle().getIdSalle());
            Salle.setValue("Salle " + seanceAModifier.getSalle().getIdSalle());
            Date.setValue(seanceAModifier.getDateSeance());
            Heure.setText(String.valueOf(seanceAModifier.getHeure()));
            nb_place_disponible.setText(String.valueOf(seanceAModifier.getPlacesDispo()));
        }
    }

    @FXML
    public void Ajouter() {
        // TODO : créer une nouvelle séance (ou la modifier si seanceAModifier != null)
        //        via SeanceService quand SeanceRepository sera implémenté
        try {
            seanceAModifier = null;
            MainController.changePage("Seance/SeanceConsultation");
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void Modifier() {
        // TODO : modifier la séance sélectionnée
    }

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
}
