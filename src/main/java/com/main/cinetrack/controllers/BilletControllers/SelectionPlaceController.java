package com.main.cinetrack.controllers.BilletControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.BilletRepository;   // À VÉRIFIER : je ne connais pas cette classe
import com.main.cinetrack.repository.PlaceRepository;    // À VÉRIFIER : je ne connais pas cette classe
import com.main.cinetrack.service.BilletService;          // À VÉRIFIER : je ne connais pas cette classe
import com.main.cinetrack.service.PlaceService;           // À VÉRIFIER : je ne connais pas cette classe

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.ArrayList;

/**
 * Contrôleur de la page de sélection d'une place : grille rangées (lignes) x colonnes.
 */
public class SelectionPlaceController {

    @FXML
    private GridPane grillePlaces;

    @FXML
    private Label infoSeance;

    @FXML
    private Label placeSelectionnee;

    @FXML
    private Button btnValider;

    private PlaceService placeService;
    private BilletService billetService;

    private Place placeCourante;
    private Button boutonCourant;

    @FXML
    public void initialize() {
        Seance seance = BilletSession.seance;
        if (seance == null) {
            new Alert(Alert.AlertType.WARNING, "Aucune séance sélectionnée.").showAndWait();
            retour();
            return;
        }

        try {
            DataBaseConnexion db = new DataBaseConnexion();
            // À ADAPTER : constructeurs réels de PlaceService et BilletService
            placeService = new PlaceService(new PlaceRepository(db));
            billetService = new BilletService(new BilletRepository(db));
        } catch (Exception e) {
            System.err.println("Info BD SelectionPlaceController : " + e.getMessage());
        }

        String titre = (seance.getFilm() != null && seance.getFilm().getTitre() != null) ? seance.getFilm().getTitre() : "";
        String salle = (seance.getSalle() != null && seance.getSalle().getNom() != null) ? seance.getSalle().getNom() : "";
        infoSeance.setText(titre + " - " + salle + " - " + seance.getDateSeance() + " " + seance.getHeure());

        construireGrille(seance);
    }

    /** Clés (« A-3 ») des places déjà prises par un billet pour cette séance. */
    private Set<String> placesOccupees(Seance seance) {
        Set<String> occupees = new HashSet<>();
        if (billetService == null) {
            return occupees;
        }
        try {
            // À ADAPTER : nom réel de la méthode de listing des billets
            List<Billet> billets = billetService.listerBillet();
            if (billets != null) {
                for (Billet b : billets) {
                    Seance s = b.getSeance();
                    if (s != null && Objects.equals(s.getIdSeance(), seance.getIdSeance())) {
                        occupees.add(BilletSession.clePlace(b.getPlace()));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Impossible de charger les billets : " + e.getMessage());
        }
        return occupees;
    }

    private void construireGrille(Seance seance) {
        grillePlaces.getChildren().clear();

        List<Place> places = new ArrayList<>();
        try {
            // À ADAPTER : nom réel de la méthode qui renvoie les places d'une salle
            List<Place> duRepo = (placeService != null) ? placeService.listerPlaces(seance.getSalle()) : null;
            if (duRepo != null) {
                places.addAll(duRepo);
            }
        } catch (Exception e) {
            System.err.println("Impossible de charger les places : " + e.getMessage());
        }

        if (places.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Aucune place trouvée pour cette salle.").showAndWait();
            return;
        }

        Set<String> occupees = placesOccupees(seance);

        // Regroupement par rangée (A, B, C...), triée alphabétiquement ; places supprimées exclues
        Map<String, List<Place>> parRangee = new TreeMap<>();
        for (Place p : places) {
            if (!p.getSupprimee()) {
                parRangee.computeIfAbsent(p.getRangee(), k -> new ArrayList<>()).add(p);
            }
        }

        int ligne = 0;
        for (Map.Entry<String, List<Place>> entree : parRangee.entrySet()) {
            Label lblRangee = new Label(entree.getKey());
            lblRangee.getStyleClass().add("place-rangee");
            grillePlaces.add(lblRangee, 0, ligne);

            for (Place p : entree.getValue()) {
                Button bouton = new Button(String.valueOf(p.getColonne()));
                bouton.getStyleClass().add("place");

                if (occupees.contains(BilletSession.clePlace(p))) {
                    bouton.getStyleClass().add("place-occupee");
                    bouton.setDisable(true);
                } else {
                    bouton.getStyleClass().add("place-libre");
                    bouton.setOnAction(e -> choisir(p, bouton));
                }

                // La colonne 0 est occupée par la lettre de la rangée : les colonnes de places commencent à 1
                grillePlaces.add(bouton, p.getColonne(), ligne);

                // Pré-sélection si une place avait déjà été choisie (retour depuis le formulaire)
                Place deja = BilletSession.place;
                if (deja != null && !bouton.isDisabled()
                        && BilletSession.clePlace(deja).equals(BilletSession.clePlace(p))) {
                    choisir(p, bouton);
                }
            }
            ligne++;
        }
    }

    private void choisir(Place place, Button bouton) {
        if (boutonCourant != null) {
            boutonCourant.getStyleClass().remove("place-selectionnee");
            boutonCourant.getStyleClass().add("place-libre");
        }
        bouton.getStyleClass().remove("place-libre");
        bouton.getStyleClass().add("place-selectionnee");

        boutonCourant = bouton;
        placeCourante = place;
        placeSelectionnee.setText("Place " + BilletSession.formaterPlace(place));
    }

    @FXML
    public void valider() {
        if (placeCourante == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner une place.").showAndWait();
            return;
        }
        BilletSession.place = placeCourante;
        retourFormulaire();
    }

    /** Retour au formulaire sans changer la place déjà enregistrée. */
    @FXML
    public void retour() {
        retourFormulaire();
    }

    private void retourFormulaire() {
        try {
            MainController.changePage("Billet/BilletAjouter");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
