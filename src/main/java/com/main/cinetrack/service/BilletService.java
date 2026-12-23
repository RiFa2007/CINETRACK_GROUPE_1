package com.main.cinetrack.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import com.main.cinetrack.exception.PlaceReserveeException;
import com.main.cinetrack.exception.PlacesInsuffisantesException;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.IBilletRepository;
import com.main.cinetrack.security.UserSession;

public class BilletService {

    private final IBilletRepository billetRepository;

    public BilletService(IBilletRepository billetRepository) {
        this.billetRepository = Objects.requireNonNull(billetRepository, "billetRepository ne doit pas être nul");
    }

    public boolean can(Permission permission) {
        return UserSession.can(permission);
    }

    /**
     * Vérifie que la date de réservation n'est pas nulle et n'est pas antérieure à aujourd'hui.
     */
    public boolean verifierDateReservation(Date dateReservation) {
        if (dateReservation == null) {
            return false;
        }
        LocalDate dateChoisie = toLocalDate(dateReservation);
        LocalDate aujourdHui = LocalDate.now();
        return !dateChoisie.isBefore(aujourdHui);
    }

    /**
     * Vérifie si la place est libre et si la séance dispose encore de places.
     */
    public boolean verifierdispoPlace(Seance seance, Place place) {
        if (!can(Permission.CONSULTER_BILLET)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_BILLET);
        }
        if (seance == null || place == null) {
            return false;
        }
        if (billetRepository.isPlaceDispo(place, seance)) {
            return false;
        }
        return seance.getPlacesDispo() > 0;
    }

    public List<Billet> listerBillet(){
        if (!can(Permission.CONSULTER_BILLET)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_BILLET);
        }
        return billetRepository.findAll();
    }

    /**
     * Valide et ajoute un billet dans le repository.
     */
    public void ajouterReservation(Billet billet) throws Exception {
        if (!can(Permission.AJOUTER_BILLET)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_BILLET);
        }
        billetRepository.ajouter(billet);
    }


    /** La modification est désactivée car aucune permission de modification de billet n'existe. */
    public void modifierReservation(Billet billet) {
        throw new SecurityException("La modification de billets n'est pas autorisée.");
    }

    /** L'annulation est désactivée car aucune permission de suppression de billet n'existe. */
    public boolean annulerReservation(UUID idBillet) {
        throw new SecurityException("L'annulation de billets n'est pas autorisée.");
    }

    /**
     * Calcule le montant total du billet : prix du tarif * nombre de clients admis.
     */
    public float calculerTotalReservation(Billet billet) {
        if (billet == null || billet.getTarif() == null) {
            return 0f;
        }
        int quantite = Math.max(0, billet.getNombreDeClient());
        return billet.getTarif().getPrix() * quantite;
    }

    /**
     * Filtre les billets dont la séance correspond à la date demandée.
     */
    public List<Billet> listerReservationBydate(Date date) {
        if (!can(Permission.CONSULTER_BILLET)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_BILLET);
        }
        if (date == null) {
            return Collections.emptyList();
        }
        LocalDate cible = toLocalDate(date);

        List<Billet> tousLesBillets = billetRepository.findAll();
        if (tousLesBillets == null || tousLesBillets.isEmpty()) {
            return Collections.emptyList();
        }

        return tousLesBillets.stream()
                .filter(b -> b != null && b.getSeance() != null && cible.equals(b.getSeance().getDateSeance()))
                .collect(Collectors.toList());
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}