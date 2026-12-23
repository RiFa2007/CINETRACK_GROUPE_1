package com.main.cinetrack.service;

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
import com.main.cinetrack.model.Utilisateur;
import com.main.cinetrack.repository.IFilmRepository;
import com.main.cinetrack.repository.ISalleRepository;
import com.main.cinetrack.repository.ISeanceRepository;
import com.main.cinetrack.security.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SeanceServiceTest {

    private SeanceService service;
    private SeanceService serviceComplet;
    private FakeFilmRepository fakeFilmRepo;
    private FakeSalleRepository fakeSalleRepo;

    // ------------------------------------------------------------------
    // Faux repositories
    // ------------------------------------------------------------------

    private static class FakeSeanceRepository implements ISeanceRepository {
        private final List<Seance> seances = new ArrayList<>();
        private int prochainId = 1;

        @Override
        public void ajouter(Seance seance) {
            seance.setIdSeance(prochainId++);
            seances.add(seance);
        }

        @Override
        public void modifier(Seance seance) {
            for (int i = 0; i < seances.size(); i++) {
                if (seances.get(i).getIdSeance() == seance.getIdSeance()) {
                    seances.set(i, seance);
                    return;
                }
            }
        }

        @Override
        public void supprimer(int id) {
            seances.removeIf(s -> s.getIdSeance() == id);
        }

        @Override
        public Seance findById(int id) {
            for (Seance s : seances) {
                if (s.getIdSeance() == id) {
                    return s;
                }
            }
            return null;
        }

        @Override
        public List<Seance> findAll() {
            return new ArrayList<>(seances);
        }

        @Override
        public List<Seance> findByDate(String date) {
            List<Seance> resultat = new ArrayList<>();
            for (Seance s : seances) {
                if (s.getDateSeance() != null && s.getDateSeance().toString().equals(date)) {
                    resultat.add(s);
                }
            }
            return resultat;
        }

        @Override
        public List<Seance> troisProchaineSeance() {
            return new ArrayList<>(seances.subList(0, Math.min(3, seances.size())));
        }
    }

    private static class FakeFilmRepository implements IFilmRepository {
        private final List<Film> films = new ArrayList<>();

        @Override public void ajouter(Film film) { films.add(film); }
        @Override public void modifier(Film film) { }
        @Override public void supprimer(int id) { films.removeIf(f -> f.getIdFilm() == id); }
        @Override public Film findById(int id) {
            for (Film f : films) if (f.getIdFilm() == id) return f;
            return null;
        }
        @Override public List<Film> findAll() { return new ArrayList<>(films); }
        @Override public List<Film> rechercher_genre(String g) { return new ArrayList<>(); }
        @Override public List<Film> rechercher_titre(String t) { return new ArrayList<>(); }
    }

    private static class FakeSalleRepository implements ISalleRepository {
        private final List<Salle> salles = new ArrayList<>();

        @Override public void ajouter(Salle salle) { salles.add(salle); }
        @Override public void modifier(Salle salle) { }
        @Override public void supprimer(int id) { salles.removeIf(s -> s.getIdSalle() == id); }
        @Override public Salle findById(int id) {
            for (Salle s : salles) if (s.getIdSalle() == id) return s;
            return null;
        }
        @Override public List<Salle> findAll() { return new ArrayList<>(salles); }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Film film(int id) {
        return new Film(id, "Film " + id, "genre", 100, 8, "synopsis", null);
    }

    private Salle salle(int id) {
        return new Salle(id, "Salle " + id, 100, "equipement");
    }

    @BeforeEach
    void setUp() {
        UserSession.login(new Utilisateur(), EnumSet.allOf(Permission.class));
        service = new SeanceService(new FakeSeanceRepository());

        fakeFilmRepo = new FakeFilmRepository();
        fakeSalleRepo = new FakeSalleRepository();
        fakeFilmRepo.ajouter(film(1));
        fakeSalleRepo.ajouter(salle(1));
        serviceComplet = new SeanceService(new FakeSeanceRepository(), fakeFilmRepo, fakeSalleRepo);
    }

    @AfterEach
    void tearDown() {
        UserSession.logout();
    }

    // ------------------------------------------------------------------
    // Tests CRUD existants
    // ------------------------------------------------------------------

    @Test
    void uneSeanceValideEstAjoutee() {
        assertDoesNotThrow(() -> service.ajouterSeance(
                new Seance(film(1), salle(1), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 120)));
        assertEquals(1, service.listerSeance().size());
    }

    @Test
    void uneSeanceNullEstRefusee() {
        assertThrows(SeanceInvalideException.class, () -> service.ajouterSeance(null));
        assertThrows(SeanceInvalideException.class, () -> service.modifierSeance(null));
    }

    @Test
    void uneSeanceAvecDateOuHeureNullEstRefusee() {
        assertThrows(SeanceInvalideException.class,
                () -> service.ajouterSeance(new Seance(film(1), salle(1), null, LocalTime.parse("18:30"), 100)));
        assertThrows(SeanceInvalideException.class,
                () -> service.ajouterSeance(new Seance(film(1), salle(1), LocalDate.parse("2026-12-01"), null, 100)));
    }

    @Test
    void deuxSeancesDansLaMemeSalleMemeDateEtHeureSontRefusees() throws Exception {
        service.ajouterSeance(new Seance(film(1), salle(1), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 120));
        assertThrows(SalleOccupeeException.class,
                () -> service.ajouterSeance(new Seance(film(2), salle(1), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 100)));
    }

    @Test
    void modifierSeanceAvecIdInvalideLeveException() {
        assertThrows(IdInvalideException.class,
                () -> service.modifierSeance(new Seance(0, film(1), salle(1), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 100)));
    }

    @Test
    void recupererEtSupprimerSeanceInexistanteLeventException() {
        assertThrows(SeanceIntrouvableException.class, () -> service.recupererSeance(-1));
        assertThrows(SeanceIntrouvableException.class, () -> service.supprimerSeance(99));
    }

    // ------------------------------------------------------------------
    // Nouveaux tests : rechercherParDate / troisProchainesSeances
    // ------------------------------------------------------------------

    @Test
    void rechercherParDateAvecDateNullOuVideRetourneListeVide() {
        assertTrue(service.rechercherParDate(null).isEmpty());
        assertTrue(service.rechercherParDate("   ").isEmpty());
    }

    @Test
    void rechercherParDateRetourneLesSeancesDeCetteDate() throws Exception {
        service.ajouterSeance(new Seance(film(1), salle(1), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 120));
        service.ajouterSeance(new Seance(film(1), salle(2), LocalDate.parse("2026-12-02"), LocalTime.parse("20:00"), 120));

        List<Seance> resultat = service.rechercherParDate("2026-12-01");
        assertEquals(1, resultat.size());
    }

    @Test
    void troisProchainesSeancesRetourneAuMaximumTrois() throws Exception {
        for (int i = 1; i <= 5; i++) {
            service.ajouterSeance(new Seance(film(i), salle(i), LocalDate.parse("2026-12-0" + i), LocalTime.parse("18:30"), 100));
        }
        assertEquals(3, service.troisProchainesSeances().size());
    }

    // ------------------------------------------------------------------
    // Nouveaux tests : verifierFilmEtSalle (via ajouterSeance)
    // ------------------------------------------------------------------

    @Test
    void ajouterSeanceAvecFilmInexistantLeveException() {
        Seance s = new Seance(film(99), salle(1), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 100);
        assertThrows(FilmIntrouvableException.class, () -> serviceComplet.ajouterSeance(s));
    }

    @Test
    void ajouterSeanceAvecSalleInexistanteLeveException() {
        Seance s = new Seance(film(1), salle(99), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 100);
        assertThrows(SalleIntrouvableException.class, () -> serviceComplet.ajouterSeance(s));
    }

    @Test
    void ajouterSeanceAvecFilmEtSalleExistantsReussit() {
        Seance s = new Seance(film(1), salle(1), LocalDate.parse("2026-12-01"), LocalTime.parse("18:30"), 100);
        assertDoesNotThrow(() -> serviceComplet.ajouterSeance(s));
        assertEquals(1, serviceComplet.listerSeance().size());
    }
}