package com.main.cinetrack.controllers;

import javafx.scene.layout.HBox;

import java.util.Arrays;
import java.util.List;

public class NavbarController {

    public HBox homePage;
    public HBox seancePage;
    public HBox filmsPage;
    public HBox sallePage;

    private static final String ACTIVE_STYLE =
            "-fx-background-color: #E8F0FE; -fx-background-radius: 8; -fx-padding: 10 14 10 14;" +
                    " -fx-border-color: #2E6BE6; -fx-border-width: 0 0 0 3; -fx-border-style: solid none none none; " +
                    "-fx-cursor: hand;-fx-text-fill: #2E6BE6; -fx-font-weight: bold;";
    private static final String PASSIVE_STYLE = "-fx-padding: 10 14 10 14; -fx-cursor: hand;";

    // Liste construite à l'appel, car les champs @FXML sont injectés après le constructeur
    private List<HBox> allItems() {
        return Arrays.asList(homePage, seancePage, filmsPage, sallePage);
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
//            MainController.afficherMessage()
            System.out.println(e.getMessage());
        }
    }

    public void goHome()  { navigateTo("home", homePage); }
    public void goFilms() { navigateTo("film/film_consultation", filmsPage); }
    public void goSalle() { navigateTo("Salle/SalleConsultation", sallePage); }

    public void goSeance() {
        // TODO : navigateTo("<chemin de la page séance>", seancePage);
    }

    public void goSetting() {
        // TODO
    }
}