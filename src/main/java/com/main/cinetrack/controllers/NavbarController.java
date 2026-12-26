package com.main.cinetrack.controllers;

import javafx.scene.layout.HBox;

import java.util.Arrays;
import java.util.List;

public class NavbarController {

    public HBox billetPage;
    public HBox seancePage;
    public HBox filmsPage;
    public HBox sallePage;
    public HBox tarifPage;

    private static final String ACTIVE_STYLE =
            "-fx-background-color: #E8F0FE; -fx-background-radius: 8; -fx-padding: 10 14 10 14;" +
                    " -fx-border-color: #2E6BE6; -fx-border-width: 0 0 0 3; -fx-border-style: solid none none none; " +
                    "-fx-cursor: hand;-fx-text-fill: #2E6BE6; -fx-font-weight: bold;";
    private static final String PASSIVE_STYLE = "-fx-padding: 10 14 10 14; -fx-cursor: hand;";

    // Liste construite à l'appel, car les champs @FXML sont injectés après le constructeur
    private List<HBox> allItems() {
        return Arrays.asList(billetPage, seancePage, filmsPage, sallePage, tarifPage);
    }

    private void setActive(HBox active) {
        for (HBox item : allItems()) {
            if (item != null) {
                item.setStyle(item == active ? ACTIVE_STYLE : PASSIVE_STYLE);
            }
        }
    }

    private void navigateTo(String page, HBox active) {
        try {
            MainController.changePage(page);
            setActive(active);          // le style ne change que si la navigation a réussi
        } catch (Exception e) {
            e.printStackTrace();        // affiche l'erreur complète dans la console
        }
    }

    public void goHome()  { navigateTo("Billet/BilletConsultation", billetPage); }
    public void goFilms() { navigateTo("film/film_consultation", filmsPage); }
    public void goSalle() { navigateTo("Salle/SalleConsultation", sallePage); }
    public void goSeance() { navigateTo("Seance/SeanceConsultation", seancePage); }
    public void goTarif() { navigateTo("Tarif/TarifConsultation", tarifPage); }

    public void goSetting() {
        // TODO
    }
}