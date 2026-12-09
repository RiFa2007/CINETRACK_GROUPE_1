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

import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.IBilletRepository;

public class BilletService {

    private final IBilletRepository billetRepository;

    public BilletService(IBilletRepository billetRepository) {
        this.billetRepository = Objects.requireNonNull(billetRepository, "billetRepository ne doit pas être nul");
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
        if (seance == null || place == null) {
            return false;
        }
        if (place.getReservee()) {
            return false;
        }
        return seance.getPlacesDispo() > 0;
    }

    /**
     * Valide et ajoute un billet dans le repository.
     */
    public boolean ajouterReservation(Billet billet) {
        if (billet == null) {
            return false;
        }
        if (billet.getNombreDeClientAdmin() <= 0) {
            return false;
        }
        if (billet.getTarif() == null) {
            return false;
        }

        Seance seance = billet.getSeance();
        Place place = billet.getPlace();

        if (seance != null && seance.getPlacesDispo() < billet.getNombreDeClientAdmin()) {
            return false;
        }
        if (place != null && place.getReservee()) {
            return false;
        }
        if (seance != null && seance.getDateSeance() != null && seance.getHeure() != null) {
            LocalDateTime dateHeureSeance = LocalDateTime.of(seance.getDateSeance(), seance.getHeure());
            if (dateHeureSeance.isBefore(LocalDateTime.now())) {
                return false;
            }
        }

        if (billet.getNumero() == null) {
            billet.setNumero(UUID.randomUUID());
        }

        billetRepository.ajouter(billet);

        if (seance != null) {
            seance.setPlacesDispo(Math.max(0, seance.getPlacesDispo() - billet.getNombreDeClientAdmin()));
        }

        return true;
    }

    /**
     * Met à jour une réservation existante après vérification des champs essentiels.
     */
    public void modifierReservation(Billet billet) {
        if (billet == null) {
            throw new IllegalArgumentException("Le billet ne peut pas être nul.");
        }
        if (billet.getNumero() == null) {
            throw new IllegalArgumentException("Le numéro (UUID) du billet est obligatoire pour la modification.");
        }
        if (billet.getNombreDeClientAdmin() <= 0) {
            throw new IllegalArgumentException("Le nombre de clients admis doit être supérieur à 0.");
        }
        if (billet.getTarif() == null) {
            throw new IllegalArgumentException("Le tarif du billet est obligatoire.");
        }

        billetRepository.modifier(billet);
    }

    /**
     * Annule / supprime une réservation à partir de son UUID.
     */
    public boolean annulerReservation(UUID idBillet) {
        if (idBillet == null) {
            return false;
        }
        Billet existant = billetRepository.findById(idBillet);
        if (existant == null) {
            return false;
        }

        Seance seance = existant.getSeance();
        if (seance != null) {
            seance.setPlacesDispo(seance.getPlacesDispo() + existant.getNombreDeClientAdmin());
        }

        billetRepository.supprimer(idBillet);
        return true;
    }

    /**
     * Calcule le montant total du billet : prix du tarif * nombre de clients admis.
     */
    public float calculerTotalReservation(Billet billet) {
        if (billet == null || billet.getTarif() == null) {
            return 0f;
        }
        int quantite = Math.max(0, billet.getNombreDeClientAdmin());
        return billet.getTarif().getPrix() * quantite;
    }

    /**
     * Filtre les billets dont la séance correspond à la date demandée.
     */
    public List<Billet> listerReservationBydate(Date date) {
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