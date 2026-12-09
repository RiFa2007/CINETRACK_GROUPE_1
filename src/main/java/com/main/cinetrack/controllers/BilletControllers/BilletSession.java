package com.main.cinetrack.controllers.BilletControllers;

import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.model.Tarif;

/**
 * État partagé entre le formulaire d'ajout d'un billet et la page de sélection des places.
 *
 * Comme la sélection d'une place change de page (MainController.changePage), les valeurs déjà
 * saisies dans le formulaire sont conservées ici, puis restaurées au retour.
 */
public final class BilletSession {

    public static Seance seance;
    public static Tarif tarif;
    public static String nombreClients;
    public static Place place;

    private BilletSession() {
    }

    /** Efface tout l'état (à appeler après un ajout réussi ou en quittant le formulaire). */
    public static void reinitialiser() {
        seance = null;
        tarif = null;
        nombreClients = null;
        place = null;
    }

    /** Texte d'une place, ex : « B7 ». */
    public static String formaterPlace(Place p) {
        return p == null ? "" : p.getRangee() + p.getColonne();
    }

    /** Clé unique d'une place à l'intérieur d'une salle, ex : « B-7 ». */
    public static String clePlace(Place p) {
        return p == null ? "" : p.getRangee() + "-" + p.getColonne();
    }
}
