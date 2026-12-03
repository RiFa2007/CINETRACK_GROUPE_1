package com.main.cinetrack.service;

import java.util.ArrayList;
import java.util.List;

import com.main.cinetrack.exception.IdInvalideException;
import com.main.cinetrack.exception.SalleOccupeeException;
import com.main.cinetrack.exception.SeanceIntrouvableException;
import com.main.cinetrack.exception.SeanceInvalideException;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.ISeanceRepository;

/**
 * Service de gestion des séances : validation, vérification de salle occupée et CRUD.
 */
public class SeanceService {

    private final ISeanceRepository seanceRepository;

    public SeanceService(ISeanceRepository seanceRepository) {
        this.seanceRepository = seanceRepository;
    }

    public void ajouterSeance(Seance s)
            throws SeanceInvalideException, SalleOccupeeException, java.sql.SQLException, ClassNotFoundException {
        valideSeance(s);
        nettoyer(s);
        if (salleOccupee(s, 0)) {
            throw new SalleOccupeeException("Cette salle a déjà une séance à cette date et à cette heure.");
        }
        seanceRepository.ajouter(s);
    }

    public void modifierSeance(Seance s)
            throws SeanceInvalideException, SalleOccupeeException, IdInvalideException, SeanceIntrouvableException {
        valideSeance(s);
        if (s.getIdSeance() <= 0) {
            throw new IdInvalideException("L'identifiant de la séance est invalide.");
        }
        recupererSeance(s.getIdSeance());
        nettoyer(s);
        if (salleOccupee(s, s.getIdSeance())) {
            throw new SalleOccupeeException("Cette salle a déjà une séance à cette date et à cette heure.");
        }
        seanceRepository.modifier(s);
    }

    public void supprimerSeance(int id) throws SeanceIntrouvableException {
        recupererSeance(id);
        seanceRepository.supprimer(id);
    }

    public Seance recupererSeance(int id) throws SeanceIntrouvableException {
        if (id <= 0) {
            throw new SeanceIntrouvableException("Identifiant de séance invalide : " + id);
        }
        Seance seance = seanceRepository.findById(id);
        if (seance == null) {
            throw new SeanceIntrouvableException("Aucune séance trouvée avec l'id " + id);
        }
        return seance;
    }

    public List<Seance> listerSeance() {
        List<Seance> seances = seanceRepository.findAll();
        return seances != null ? seances : new ArrayList<>();
    }

    /** Vérifie les champs obligatoires et les valeurs autorisées de la séance. */
    private void valideSeance(Seance s) throws SeanceInvalideException {
        if (s == null) {
            throw new SeanceInvalideException("La séance ne doit pas être null.");
        }
        if (s.getFilm() == null || s.getFilm().getIdFilm() <= 0) {
            throw new SeanceInvalideException("Le film de la séance est obligatoire.");
        }
        if (s.getSalle() == null || s.getSalle().getIdSalle() <= 0) {
            throw new SeanceInvalideException("La salle de la séance est obligatoire.");
        }
        if (s.getDateSeance() == null) {
            throw new SeanceInvalideException("La date de la séance est obligatoire.");
        }
        if (s.getHeure() == null) {
            throw new SeanceInvalideException("L'heure de la séance est obligatoire.");
        }
        if (s.getPlacesDispo() < 0) {
            throw new SeanceInvalideException("Le nombre de places ne peut pas être négatif.");
        }
    }

    /** Rien à nettoyer : la date et l'heure sont déjà typées. */
    private void nettoyer(Seance s) {
        // LocalDate / LocalTime : pas de trim nécessaire
    }

    /**
     * Vrai si une autre séance (id différent) occupe déjà la même salle
     * à la même date et à la même heure.
     */
    private boolean salleOccupee(Seance s, int idSeance) {
        int idSalle = (s.getSalle() != null) ? s.getSalle().getIdSalle() : 0;
        for (Seance autre : listerSeance()) {
            int autreIdSalle = (autre.getSalle() != null) ? autre.getSalle().getIdSalle() : 0;
            if (autre.getIdSeance() != idSeance
                    && autreIdSalle == idSalle
                    && autre.getDateSeance() != null
                    && autre.getHeure() != null
                    && autre.getDateSeance().equals(s.getDateSeance())
                    && autre.getHeure().equals(s.getHeure())) {
                return true;
            }
        }
        return false;
    }
}
