package com.main.cinetrack.service;

import java.util.ArrayList;
import java.util.List;

import com.main.cinetrack.enums.FiltreFilm;
import com.main.cinetrack.exception.DureeInvalideException;
import com.main.cinetrack.exception.FilmDejaExistantException;
import com.main.cinetrack.exception.FilmIntrouvableException;
import com.main.cinetrack.exception.FilmInvalideException;
import com.main.cinetrack.exception.GenreInvalideException;
import com.main.cinetrack.exception.NoteInvalideException;
import com.main.cinetrack.exception.TitreInvalideException;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.repository.IFilmRepository;
import com.main.cinetrack.security.UserSession;

/**
 * Service de gestion des films : validation, doublons, CRUD et recherche.
 * Les appels au repository sont faits directement, sans méthode générique.
 */
public class FilmService {

    private final IFilmRepository filmRepository;

    public FilmService(IFilmRepository filmRepository) {
        this.filmRepository = filmRepository;
    }

    public boolean can(Permission permission) {
        return UserSession.can(permission);
    }

    // ------------------------------------------------------------------
    // Validation
    // ------------------------------------------------------------------

    /** Vérifie les champs obligatoires et les valeurs autorisées. */
    private void validerFilm(Film film) throws FilmInvalideException {
        if (film == null) {
            throw new FilmInvalideException("Le film ne doit pas être null.");
        }
        if (film.getTitre() == null || film.getTitre().trim().isEmpty()) {
            throw new TitreInvalideException("Le titre du film est obligatoire.");
        }
        if (film.getGenre() == null || film.getGenre().trim().isEmpty()) {
            throw new GenreInvalideException("Le genre du film est obligatoire.");
        }
        if (film.getDuree() <= 0) {
            throw new DureeInvalideException("La durée doit être supérieure à 0.");
        }
        if (film.getNote() < 0 || film.getNote() > 10) {
            throw new NoteInvalideException("La note doit être comprise entre 0 et 10.");
        }
    }

    /** Vrai si un AUTRE film (id différent) possède déjà ce titre. */
    private boolean titreDejaPris(String titre, int idFilm) {
        for (Film f : filmRepository.findAll()) {
            if (f.getIdFilm() != idFilm && f.getTitre().trim().equalsIgnoreCase(titre.trim())) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    public void ajouterFilm(Film film) throws FilmInvalideException, FilmDejaExistantException {
        if (!can(Permission.AJOUTER_FILM)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_FILM);
        }
        validerFilm(film);
        if (titreDejaPris(film.getTitre(), 0)) {
            throw new FilmDejaExistantException("Ce titre existe déjà : " + film.getTitre().trim());
        }
        filmRepository.ajouter(film);
    }

    public void modifierFilm(Film film)
            throws FilmInvalideException, FilmIntrouvableException, FilmDejaExistantException {
        if (!can(Permission.MODIFIER_FILM)) {
            throw new SecurityException("Permission requise : " + Permission.MODIFIER_FILM);
        }
        validerFilm(film);
        trouverFilmParId(film.getIdFilm());
        if (titreDejaPris(film.getTitre(), film.getIdFilm())) {
            throw new FilmDejaExistantException("Un autre film possède déjà ce titre.");
        }
        filmRepository.modifier(film);
    }

    public void supprimerFilm(int id) throws FilmIntrouvableException {
        if (!can(Permission.SUPPRIMER_FILM)) {
            throw new SecurityException("Permission requise : " + Permission.SUPPRIMER_FILM);
        }
        trouverFilmParId(id);
        filmRepository.supprimer(id);
    }

    public Film getFilmById(int id) throws FilmIntrouvableException {
        if (!can(Permission.CONSULTER_FILM)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_FILM);
        }
        return trouverFilmParId(id);
    }

    private Film trouverFilmParId(int id) throws FilmIntrouvableException {
        if (id <= 0) {
            throw new FilmIntrouvableException("Identifiant invalide : " + id);
        }
        Film film = filmRepository.findById(id);
        if (film == null) {
            throw new FilmIntrouvableException("Film introuvable pour l'id " + id);
        }
        return film;
    }

    // ------------------------------------------------------------------
    // Lecture et recherche
    // ------------------------------------------------------------------

    public List<Film> listeFilm() {
        if (!can(Permission.CONSULTER_FILM)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_FILM);
        }
        return filmRepository.findAll();
    }

    /** Recherche simple par titre ou par genre (contient, sans tenir compte de la casse). */
    public List<Film> rechercherFilm(FiltreFilm filtre, String valeur) {
        if (!can(Permission.CONSULTER_FILM)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_FILM);
        }
        if (valeur == null || valeur.trim().isEmpty()) {
            return filmRepository.findAll();
        }
        String recherche = valeur.trim().toLowerCase();
        List<Film> resultat = new ArrayList<>();

        for (Film f : filmRepository.findAll()) {
            String texte = (filtre == FiltreFilm.GENRE) ? f.getGenre() : f.getTitre();
            if (texte != null && texte.toLowerCase().contains(recherche)) {
                resultat.add(f);
            }
        }
        return resultat;
    }
}
