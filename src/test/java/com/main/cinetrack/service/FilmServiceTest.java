package com.main.cinetrack.service;

import com.main.cinetrack.enums.FiltreFilm;
import com.main.cinetrack.exception.DureeInvalideException;
import com.main.cinetrack.exception.FilmDejaExistantException;
import com.main.cinetrack.exception.FilmIntrouvableException;
import com.main.cinetrack.exception.GenreInvalideException;
import com.main.cinetrack.exception.NoteInvalideException;
import com.main.cinetrack.exception.TitreInvalideException;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Utilisateur;
import com.main.cinetrack.repository.IFilmRepository;
import com.main.cinetrack.security.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FilmServiceTest {

    private FilmService service;

    /** Repository en mémoire simple pour tester FilmService sans dépendre de la BD. */
    private static class FakeFilmRepository implements IFilmRepository {
        private final List<Film> films = new ArrayList<>();
        private int prochainId = 1;

        @Override
        public void ajouter(Film film) {
            film.setIdFilm(prochainId++);
            films.add(film);
        }

        @Override
        public void modifier(Film film) {
            for (int i = 0; i < films.size(); i++) {
                if (films.get(i).getIdFilm() == film.getIdFilm()) {
                    films.set(i, film);
                    return;
                }
            }
        }

        @Override
        public void supprimer(int id) {
            films.removeIf(f -> f.getIdFilm() == id);
        }

        @Override
        public Film findById(int id) {
            for (Film f : films) {
                if (f.getIdFilm() == id) {
                    return f;
                }
            }
            return null;
        }

        @Override
        public List<Film> findAll() {
            return new ArrayList<>(films);
        }

        @Override
        public List<Film> rechercher_genre(String genre) {
            List<Film> resultat = new ArrayList<>();
            for (Film f : films) {
                if (f.getGenre() != null && f.getGenre().toLowerCase().contains(genre.toLowerCase())) {
                    resultat.add(f);
                }
            }
            return resultat;
        }

        @Override
        public List<Film> rechercher_titre(String titre) {
            List<Film> resultat = new ArrayList<>();
            for (Film f : films) {
                if (f.getTitre() != null && f.getTitre().toLowerCase().contains(titre.toLowerCase())) {
                    resultat.add(f);
                }
            }
            return resultat;
        }
    }

    @BeforeEach
    void setUp() {
        UserSession.login(new Utilisateur(), EnumSet.allOf(Permission.class));
        service = new FilmService(new FakeFilmRepository());
    }

    @AfterEach
    void tearDown() {
        UserSession.logout();
    }

    @Test
    void chaqueOperationNecessiteSaPermission() {
        UserSession.login(new Utilisateur(), EnumSet.of(Permission.AJOUTER_FILM));

        assertTrue(service.can(Permission.AJOUTER_FILM));
        assertFalse(service.can(Permission.CONSULTER_FILM));
        assertDoesNotThrow(
                () -> service.ajouterFilm(new Film("Un titre", "genre", 100, 8, "", null))
        );
        assertThrows(SecurityException.class, () -> service.listeFilm());
    }

    @Test
    void unFilmAvecUnTitreNullEstRefuse() {
        assertThrows(
                TitreInvalideException.class,
                () -> service.ajouterFilm(new Film(null, "genre", 100, 10, "un synopsis", null))
        );
    }

    @Test
    void unFilmAvecTitreNonNullEstAccepte() {
        assertDoesNotThrow(() -> service.ajouterFilm(new Film("Un titre", "genre", 100, 1, "un synopsis", null)));
    }

    @Test
    void unFilmAvecUneNoteNegatifEstRefusee() {
        assertThrows(
                NoteInvalideException.class,
                () -> service.ajouterFilm(new Film("Un titre", "genre", 100, -1, "un synopsis", null))
        );
    }

    @Test
    void unFilmAvecUneNoteSuperieurA10EstRefusee() {
        assertThrows(
                NoteInvalideException.class,
                () -> service.ajouterFilm(new Film("Un titre", "genre", 100, 11, "un synopsis", null))
        );
    }

    @Test
    void unFilmAvecUnGenreNullEstRefusee() {
        assertThrows(
                GenreInvalideException.class,
                () -> service.ajouterFilm(new Film("Titre", null, 100, 10, "un synopsis", null))
        );
    }

    @Test
    void unFilmAvecUneDureeInvalideEstRefuse() {
        assertThrows(
                DureeInvalideException.class,
                () -> service.ajouterFilm(new Film("Titre", "Action", 0, 8, "un synopsis", null))
        );
    }

    @Test
    void unFilmAvecTitreDejaExistantEstRefuse() throws Exception {
        service.ajouterFilm(new Film("Inception", "Sci-Fi", 148, 9, "Rêves", null));
        assertThrows(
                FilmDejaExistantException.class,
                () -> service.ajouterFilm(new Film("inception", "Action", 120, 7, "Autre", null))
        );
    }

    @Test
    void unFilmAvecUnIdNegatifLeveUneException() {
        assertThrows(
                FilmIntrouvableException.class,
                () -> service.getFilmById(-1)
        );
    }

    @Test
    void rechercheParTitreEtGenreFonctionne() throws Exception {
        service.ajouterFilm(new Film("Inception", "Science-Fiction", 148, 9, "", null));
        service.ajouterFilm(new Film("Intouchables", "Comédie", 112, 8.5, "", null));

        assertEquals(1, service.rechercherFilm(FiltreFilm.TITRE, "incep").size());
        assertEquals(1, service.rechercherFilm(FiltreFilm.GENRE, "comédie").size());
        assertEquals(2, service.rechercherFilm(FiltreFilm.TITRE, "").size());
    }
}
