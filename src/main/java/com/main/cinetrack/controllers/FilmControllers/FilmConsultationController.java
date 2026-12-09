package com.main.cinetrack.controllers.FilmControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.enums.FiltreFilm;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.repository.FilmRepository;
import com.main.cinetrack.service.FilmService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FilmConsultationController {

    // ----- Éléments du FXML -----
    @FXML
    private TextField bar_de_recherche;
    @FXML
    private Button btnFiltre;
    @FXML
    public ToggleButton btnTitre;
    @FXML
    public ToggleButton btnGenre;

    @FXML
    private TableView<Film> tableFilms;
    @FXML
    private TableColumn<Film, String> colTitre;
    @FXML
    private TableColumn<Film, String> colGenre;
    @FXML
    private TableColumn<Film, String> colDuree;
    @FXML
    private TableColumn<Film, String> colSynopsis;
    @FXML
    private TableColumn<Film, Double> colNote;

    private final List<Film> tousLesFilms = new ArrayList<>();
    private FilmService service;

    @FXML
    public void initialize() {
        try {
            service = new FilmService(new FilmRepository(new DataBaseConnexion()));
        } catch (Exception e) {
            System.err.println("Info BD FilmService : " + e.getMessage());
        }

        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genre"));
        colDuree.setCellValueFactory(new PropertyValueFactory<>("dureeFormatee"));
        colSynopsis.setCellValueFactory(new PropertyValueFactory<>("synopsis"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));

        colNote.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double note, boolean empty) {
                super.updateItem(note, empty);
                getStyleClass().remove("note-cell");
                if (empty || note == null) {
                    setText(null);
                } else {
                    setText("★ " + note);
                    getStyleClass().add("note-cell");
                }
            }
        });

        chargerFilms();
        afficherFilms();

        if (bar_de_recherche != null) {
            bar_de_recherche.textProperty().addListener((obs, ancien, nouveau) -> afficherFilms());
        }
    }

    private void chargerFilms() {
        tousLesFilms.clear();
        if (service != null) {
            try {
                List<Film> duRepo = service.listeFilm();
                if (duRepo != null) {
                    tousLesFilms.addAll(duRepo);
                }
            } catch (Exception e) {
                System.err.println("Impossible de charger les films depuis la BD : " + e.getMessage());
            }
        }
    }

    private void afficherFilms() {
        String recherche = (bar_de_recherche != null && bar_de_recherche.getText() != null)
                ? bar_de_recherche.getText().toLowerCase().trim()
                : "";
        List<Film> resultat;

        if (recherche.isEmpty()) {
            resultat = new ArrayList<>(tousLesFilms);
        } else if (service != null) {
            try {
                FiltreFilm filtre = (btnGenre != null && btnGenre.isSelected())
                        ? FiltreFilm.GENRE
                        : FiltreFilm.TITRE;
                resultat = service.rechercherFilm(filtre, recherche);
            } catch (Exception e) {
                resultat = filtrerEnMemoire(recherche);
            }
        } else {
            resultat = filtrerEnMemoire(recherche);
        }
        tableFilms.setItems(FXCollections.observableArrayList(resultat));
    }

    private List<Film> filtrerEnMemoire(String recherche) {
        List<Film> resultat = new ArrayList<>();
        boolean parGenre = (btnGenre != null && btnGenre.isSelected());
        for (Film f : tousLesFilms) {
            String champ = parGenre ? f.getGenre() : f.getTitre();
            if (champ != null && champ.toLowerCase().contains(recherche)) {
                resultat.add(f);
            }
        }
        return resultat;
    }

    public void refresh() {
        chargerFilms();
        afficherFilms();
    }

    @FXML
    private void onFiltreChange() {
        afficherFilms();
    }

    @FXML
    private void onBoutonFiltre() {
        afficherFilms();
    }

    public void PageAjout() throws IOException {
        MainController.changePage("film/Film_Form");
    }
}