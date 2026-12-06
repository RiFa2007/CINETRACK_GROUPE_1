package com.main.cinetrack.service;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import com.main.cinetrack.exception.PlaceReserveeException;
import com.main.cinetrack.exception.PlacesInsuffisantesException;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.IBilletRepository;

public class BilletService {

    private final IBilletRepository billetRepository;

    public BilletService(IBilletRepository billetRepository) {
        this.billetRepository = billetRepository;
    }

    public boolean verifierDateReservation(Date dateReservation) {
        return false;
    }

    public boolean verifierdispoPlace(Seance seance, Place place) {
        return false;
    }

    /**
     * Achète/réserve un billet : délègue à la procédure stockée 'acheter_billet'
     * (via le repository) qui fait toutes les vérifications et la mise à jour en base.
     */
    public boolean ajouterBillet(Billet billet) throws PlaceReserveeException, PlacesInsuffisantesException {
        billetRepository.ajouter(billet);
        return true;
    }

    public void modifierReservation(Billet billet) {

    }

    public boolean annulerReservation(UUID idBillet) {
        return true;
    }

    public float calculerTotalReservation(Billet billet) {
        return 1;
    }

    public List<Billet> listerReservationBydate(Date date) {
        return null;
    }

    public List<Billet> listerBillet() {
        return billetRepository.findAll();
    }

}
