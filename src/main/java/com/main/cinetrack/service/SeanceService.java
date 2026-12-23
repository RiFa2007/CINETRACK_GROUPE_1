package com.main.cinetrack.service;

import java.util.ArrayList;
import java.util.List;

import com.main.cinetrack.exception.FilmIntrouvableException;
import com.main.cinetrack.exception.IdInvalideException;
import com.main.cinetrack.exception.SalleIntrouvableException;
import com.main.cinetrack.exception.SalleOccupeeException;
import com.main.cinetrack.exception.SeanceIntrouvableException;
import com.main.cinetrack.exception.SeanceInvalideException;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.IFilmRepository;
import com.main.cinetrack.repository.ISalleRepository;
import com.main.cinetrack.repository.ISeanceRepository;
import com.main.cinetrack.security.UserSession;

/**
 * Service de gestion des séances : validation, vérification de salle occupée et CRUD.
 * Utilise aussi les repositories Film et Salle pour vérifier que le film et la salle existent.
 */
public class SeanceService {

    private final ISeanceRepository seanceRepository;
    private final IFilmRepository filmRepository;
    private final ISalleRepository salleRepository;

    // Constructeur simple (utilisé par les tests qui ne gèrent que les séances).
    public SeanceService(ISeanceRepository seanceRepository) {
        this(seanceRepository, null, null);
    }

    // Constructeur complet : séances + films + salles.
    public SeanceService(ISeanceRepository seanceRepository,
                         IFilmRepository filmRepository,
                         ISalleRepository salleRepository) {
        this.seanceRepository = seanceRepository;
        this.filmRepository = filmRepository;
        this.salleRepository = salleRepository;
    }

    public boolean can(Permission permission) {
        return UserSession.can(permission);
    }

    // ------------------------------------------------------------------
    // CRUD séance
    // ------------------------------------------------------------------

    public void ajouterSeance(Seance s)
            throws SeanceInvalideException, SalleOccupeeException, FilmIntrouvableException,
            SalleIntrouvableException, java.sql.SQLException, ClassNotFoundException {
        if (!can(Permission.AJOUTER_SEANCE)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_SEANCE);
        }
        valideSeance(s);
        verifierFilmEtSalle(s);
        nettoyer(s);
        if (salleOccupee(s, 0)) {
            throw new SalleOccupeeException("Cette salle a déjà une séance à cette date et à cette heure.");
        }
        seanceRepository.ajouter(s);
    }

    public void modifierSeance(Seance s)
            throws SeanceInvalideException, SalleOccupeeException, IdInvalideException,
            SeanceIntrouvableException, FilmIntrouvableException, SalleIntrouvableException {
        if (!can(Permission.MODIFIER_SEANCE)) {
            throw new SecurityException("Permission requise : " + Permission.MODIFIER_SEANCE);
        }
        valideSeance(s);
        if (s.getIdSeance() <= 0) {
            throw new IdInvalideException("L'identifiant de la séance est invalide.");
        }
        trouverSeanceParId(s.getIdSeance());
        verifierFilmEtSalle(s);
        nettoyer(s);
        if (salleOccupee(s, s.getIdSeance())) {
            throw new SalleOccupeeException("Cette salle a déjà une séance à cette date et à cette heure.");
        }
        seanceRepository.modifier(s);
    }

    public void supprimerSeance(int id) throws SeanceIntrouvableException {
        if (!can(Permission.SUPPRIMER_SEANCE)) {
            throw new SecurityException("Permission requise : " + Permission.SUPPRIMER_SEANCE);
        }
        trouverSeanceParId(id);
        seanceRepository.supprimer(id);
    }

    public Seance recupererSeance(int id) throws SeanceIntrouvableException {
        if (!can(Permission.CONSULTER_SEANCE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_SEANCE);
        }
        return trouverSeanceParId(id);
    }

    private Seance trouverSeanceParId(int id) throws SeanceIntrouvableException {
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
        if (!can(Permission.CONSULTER_SEANCE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_SEANCE);
        }
        List<Seance> seances = trouverToutesLesSeances();
        return seances != null ? seances : new ArrayList<>();
    }

    /** Retourne les séances d'une date donnée (format "yyyy-MM-dd"). */
    public List<Seance> rechercherParDate(String date) {
        if (!can(Permission.CONSULTER_SEANCE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_SEANCE);
        }
        if (date == null || date.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<Seance> seances = seanceRepository.findByDate(date.trim());
        return seances != null ? seances : new ArrayList<>();
    }

    /** Retourne les 3 prochaines séances. */
    public List<Seance> troisProchainesSeances() {
        if (!can(Permission.CONSULTER_SEANCE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_SEANCE);
        }
        List<Seance> seances = seanceRepository.troisProchaineSeance();
        return seances != null ? seances : new ArrayList<>();
    }

    private List<Seance> trouverToutesLesSeances() {
        return seanceRepository.findAll();
    }

    // ------------------------------------------------------------------
    // Utilisation des repositories Film et Salle
    // ------------------------------------------------------------------

    /** Vérifie que le film et la salle de la séance existent en base. */
    private void verifierFilmEtSalle(Seance s)
            throws FilmIntrouvableException, SalleIntrouvableException {
        if (filmRepository != null) {
            Film film = filmRepository.findById(s.getFilm().getIdFilm());
            if (film == null) {
                throw new FilmIntrouvableException(
                        "Film introuvable pour l'id " + s.getFilm().getIdFilm());
            }
        }
        if (salleRepository != null) {
            Salle salle = salleRepository.findById(s.getSalle().getIdSalle());
            if (salle == null) {
                throw new SalleIntrouvableException(
                        "Aucune salle trouvée avec l'id " + s.getSalle().getIdSalle());
            }
        }
    }

    // ------------------------------------------------------------------
    // Validation
    // ------------------------------------------------------------------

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
        List<Seance> seances = trouverToutesLesSeances();
        if (seances == null) {
            return false;
        }
        for (Seance autre : seances) {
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
