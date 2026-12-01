package com.main.cinetrack.service;

import com.main.cinetrack.exception.IdInvalideException;
import com.main.cinetrack.exception.SalleOccupeeException;
import com.main.cinetrack.exception.SeanceIntrouvableException;
import com.main.cinetrack.exception.SeanceInvalideException;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.ISeanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SeanceServiceTest {

    private SeanceService service;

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
    }

    @BeforeEach
    void setUp() {
        service = new SeanceService(new FakeSeanceRepository());
    }

    @Test
    void uneSeanceValideEstAjoutee() {
        assertDoesNotThrow(() -> service.ajouterSeance(new Seance(1, 1, "2026-12-01", "18:30", 120)));
        assertEquals(1, service.listerSeance().size());
    }

    @Test
    void uneSeanceNullEstRefusee() {
        assertThrows(SeanceInvalideException.class, () -> service.ajouterSeance(null));
        assertThrows(SeanceInvalideException.class, () -> service.modifierSeance(null));
    }

    @Test
    void uneSeanceAvecDateOuHeureVideEstRefusee() {
        assertThrows(SeanceInvalideException.class,
                () -> service.ajouterSeance(new Seance(1, 1, " ", "18:30", 100)));
        assertThrows(SeanceInvalideException.class,
                () -> service.ajouterSeance(new Seance(1, 1, "2026-12-01", "", 100)));
    }

    @Test
    void deuxSeancesDansLaMemeSalleMemeDateEtHeureSontRefusees() throws Exception {
        service.ajouterSeance(new Seance(1, 1, "2026-12-01", "18:30", 120));
        assertThrows(SalleOccupeeException.class,
                () -> service.ajouterSeance(new Seance(2, 1, "2026-12-01", "18:30", 100)));
    }

    @Test
    void modifierSeanceAvecIdInvalideLeveException() {
        assertThrows(IdInvalideException.class,
                () -> service.modifierSeance(new Seance(0, 1, 1, "2026-12-01", "18:30", 100)));
    }

    @Test
    void recupererEtSupprimerSeanceInexistanteLeventException() {
        assertThrows(SeanceIntrouvableException.class, () -> service.recupererSeance(-1));
        assertThrows(SeanceIntrouvableException.class, () -> service.supprimerSeance(99));
    }
}
