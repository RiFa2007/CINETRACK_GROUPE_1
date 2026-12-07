package com.main.cinetrack.controllers.BilletControllers;

import com.main.cinetrack.controllers.MainController;
import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.model.Tarif;
import com.main.cinetrack.repository.BilletRepository;   // À VÉRIFIER : je ne connais pas cette classe
import com.main.cinetrack.repository.SalleRepository;
import com.main.cinetrack.repository.FilmRepository;
import com.main.cinetrack.repository.SeanceRepository;
import com.main.cinetrack.repository.TarifRepository;    // À VÉRIFIER : je ne connais pas cette classe
import com.main.cinetrack.service.BilletService;          // À VÉRIFIER : je ne connais pas cette classe
import com.main.cinetrack.service.SeanceService;
import com.main.cinetrack.service.TarifService;           // À VÉRIFIER : je ne connais pas cette classe

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Contrôleur du formulaire d'ajout d'un billet.
 */
public class BilletAjouterController {

    @FXML
    private ChoiceBox<Seance> seance;

    @FXML
    private ChoiceBox<Tarif> tarif;

    @FXML
    private TextField nombreClients;

    @FXML
    private Label placeChoisie;

    @FXML
    private Button btnSelectionnerPlace;

    @FXML
    private Button btnValider;

    private SeanceService seanceService;
    private TarifService tarifService;
    private BilletService billetService;

    @FXML
    public void initialize() {
        try {
            DataBaseConnexion db = new DataBaseConnexion();
            seanceService = new SeanceService(new SeanceRepository(db), new FilmRepository(db), new SalleRepository(db));
            // À ADAPTER : constructeurs réels de TarifService et BilletService
            tarifService = new TarifService(new TarifRepository(db));
            billetService = new BilletService(new BilletRepository(db));
        } catch (Exception e) {
            System.err.println("Info BD BilletAjouterController : " + e.getMessage());
        }

        configurerAffichageChoix();
        chargerSeancesEtTarifs();
        restaurerEtat();
    }

    private void configurerAffichageChoix() {
        seance.setConverter(new StringConverter<Seance>() {
            @Override
            public String toString(Seance s) {
                if (s == null) {
                    return "";
                }
                String titre = (s.getFilm() != null && s.getFilm().getTitre() != null) ? s.getFilm().getTitre() : "";
                String salle = (s.getSalle() != null && s.getSalle().getNom() != null) ? s.getSalle().getNom() : "";
                return titre + " - " + salle + " - " + s.getDateSeance() + " " + s.getHeure();
            }

            @Override
            public Seance fromString(String string) {
                return null;
            }
        });

        // À ADAPTER : je ne connais pas les attributs de Tarif, on affiche donc son toString()
        tarif.setConverter(new StringConverter<Tarif>() {
            @Override
            public String toString(Tarif t) {
                return t == null ? "" : String.valueOf(t);
            }

            @Override
            public Tarif fromString(String string) {
                return null;
            }
        });

        // Si on change de séance, la place choisie n'est plus valable (salle / occupation différentes)
        seance.getSelectionModel().selectedItemProperty().addListener((obs, anc, nouv) -> {
            if (anc != null && nouv != null && !memeSeance(anc, nouv)) {
                BilletSession.place = null;
                majLabelPlace();
            }
        });
    }

    private void chargerSeancesEtTarifs() {
        try {
            List<Seance> seances = (seanceService != null) ? seanceService.listerSeance() : null;
            if (seances != null && !seances.isEmpty()) {
                seance.getItems().setAll(seances);
            }
        } catch (Exception e) {
            System.err.println("Impossible de charger les séances : " + e.getMessage());
        }

        try {
            // À ADAPTER : nom réel de la méthode de listing des tarifs
            List<Tarif> tarifs = (tarifService != null) ? tarifService.listerTarif() : null;
            if (tarifs != null && !tarifs.isEmpty()) {
                tarif.getItems().setAll(tarifs);
            }
        } catch (Exception e) {
            System.err.println("Impossible de charger les tarifs : " + e.getMessage());
        }
    }

    /** Remet dans le formulaire ce qui a été saisi avant d'aller choisir une place. */
    private void restaurerEtat() {
        if (BilletSession.seance != null) {
            for (Seance s : seance.getItems()) {
                if (memeSeance(s, BilletSession.seance)) {
                    seance.setValue(s);
                    break;
                }
            }
        }
        if (BilletSession.tarif != null) {
            for (Tarif t : tarif.getItems()) {
                if (Objects.equals(t, BilletSession.tarif)) {
                    tarif.setValue(t);
                    break;
                }
            }
        }
        if (BilletSession.nombreClients != null) {
            nombreClients.setText(BilletSession.nombreClients);
        }
        majLabelPlace();
    }

    private boolean memeSeance(Seance a, Seance b) {
        return a != null && b != null && Objects.equals(a.getIdSeance(), b.getIdSeance());
    }

    private void majLabelPlace() {
        Place p = BilletSession.place;
        placeChoisie.setText(p == null ? "Aucune place sélectionnée" : "Place " + BilletSession.formaterPlace(p));
    }

    /** Sauvegarde le formulaire puis ouvre la grille des places. */
    @FXML
    public void selectionnerPlace() {
        Seance seanceChoisie = seance.getValue();
        if (seanceChoisie == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez d'abord choisir une séance.").showAndWait();
            return;
        }

        BilletSession.seance = seanceChoisie;
        BilletSession.tarif = tarif.getValue();
        BilletSession.nombreClients = nombreClients.getText();

        try {
            MainController.changePage("Billet/SelectionPlace");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void ajouterBillet() {
        Seance seanceChoisie = seanceService.recupererSeance(seance.getValue().getIdSeance());
        Tarif tarifChoisi = tarif.getValue();
        Place placeChoisieObj = BilletSession.place;
        String nbTxt = (nombreClients.getText() != null) ? nombreClients.getText().trim() : "";

        if (seanceChoisie == null || tarifChoisi == null || nbTxt.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Veuillez renseigner la séance, le tarif et le nombre de clients.").showAndWait();
            return;
        }

        if (placeChoisieObj == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner une place.").showAndWait();
            return;
        }

        int nb;
        try {
            nb = Integer.parseInt(nbTxt);
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Le nombre de clients doit être un entier valide.").showAndWait();
            return;
        }

        if (billetService == null) {
            new Alert(Alert.AlertType.ERROR, "Service Billet indisponible.").showAndWait();
            return;
        }

        // Le numéro (UUID) est généré par la base (uuidv7()) : on utilise le constructeur sans numéro
        Billet nouveauBillet = new Billet(nb, tarifChoisi, placeChoisieObj, seanceChoisie);

        try {
            // À ADAPTER : nom réel de la méthode d'ajout
            billetService.ajouterBillet(nouveauBillet);
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Impossible d'ajouter le billet : " + e.getMessage()).showAndWait();
            return;
        }

        Alert alerte = new Alert(Alert.AlertType.INFORMATION, "Le billet a été ajouté avec succès !");
        alerte.setHeaderText(null);
        alerte.showAndWait();
        retourConsultation();
    }

    @FXML
    public void retourConsultation() {
        BilletSession.reinitialiser();
        try {
            MainController.changePage("Billet/BilletConsultation");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
