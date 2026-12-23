package com.main.cinetrack.service;

import com.main.cinetrack.exception.CapaciteNegativeException;
import com.main.cinetrack.exception.IdInvalideException;
import com.main.cinetrack.exception.NomInvalideException;
import com.main.cinetrack.exception.SalleIntrouvableException;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.model.Utilisateur;
import com.main.cinetrack.repository.ISalleRepository;
import com.main.cinetrack.repository.ISeanceRepository;
import com.main.cinetrack.security.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class SalleServiceTests {

    private SalleService service;

    private static class FakeSalleRepository implements ISalleRepository {
        private final List<Salle> salles = new ArrayList<>();
        private int prochainId = 1;

        @Override
        public void ajouter(Salle salle) {
            salle.setIdSalle(prochainId++);
            salles.add(salle);
        }

        @Override
        public void modifier(Salle salle) {
            for (int i = 0; i < salles.size(); i++) {
                if (salles.get(i).getIdSalle() == salle.getIdSalle()) {
                    salles.set(i, salle);
                    return;
                }
            }
        }

        @Override
        public void supprimer(int id) {
            salles.removeIf(s -> s.getIdSalle() == id);
        }

        @Override
        public Salle findById(int id) {
            for (Salle s : salles) {
                if (s.getIdSalle() == id) {
                    return s;
                }
            }
            return null;
        }

        @Override
        public List<Salle> findAll() {
            return new ArrayList<>(salles);
        }
    }

    @BeforeEach
    public void setup() {
        UserSession.login(new Utilisateur(), EnumSet.allOf(Permission.class));
        service = new SalleService(new FakeSalleRepository());
    }

    @AfterEach
    public void tearDown() {
        UserSession.logout();
    }

    @Test
    void uneSalleValideEstAjoutee() {
        Assertions.assertDoesNotThrow(
                () -> service.ajouterSalle(new Salle("Salle-Pierre", 70, "equipement"))
        );
    }

    @Test
    void recupererUneSalleParIdPeutLancerUneException() throws Exception {
        Assertions.assertThrows(
                SalleIntrouvableException.class,
                () -> service.recupereSalle(1)
        );
        service.ajouterSalle(new Salle("Salle 1", 100, "4K"));
        Assertions.assertEquals(1, service.recupereSalle(1).getIdSalle());
    }

    @Test
    void uneCapaciteNegativeOuNulleEstRefusee() {
        Assertions.assertThrows(
                CapaciteNegativeException.class,
                () -> service.ajouterSalle(new Salle("SalleA", -10, "équipement"))
        );
        Assertions.assertThrows(
                CapaciteNegativeException.class,
                () -> service.ajouterSalle(new Salle("SalleA", 0, "équipement"))
        );
    }

    @Test
    void unNomNullOuVideEstRefuse() {
        Assertions.assertThrows(
                NomInvalideException.class,
                () -> service.ajouterSalle(new Salle(null, 100, "Dolby"))
        );
        Assertions.assertThrows(
                NomInvalideException.class,
                () -> service.ajouterSalle(new Salle("   ", 100, "Dolby"))
        );
    }

    @Test
    void uneSalleAvecUnIdNegatifEstRefusee() {
        Assertions.assertThrows(
                IdInvalideException.class,
                () -> service.modifierSalle(new Salle(-1, "Salle 2", 20, "Equipement"))
        );
    }
}
