package com.main.cinetrack.service;

import com.main.cinetrack.model.Billet;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.model.Utilisateur;
import com.main.cinetrack.repository.IBilletRepository;
import com.main.cinetrack.security.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class BilletServiceTest {

    private BilletService service;

    private static class FakeBilletRepository implements IBilletRepository {
        @Override
        public void ajouter(Billet billet) {
        }

        @Override
        public void modifier(Billet billet) {
        }

        @Override
        public void supprimer(UUID id) {
        }

        @Override
        public Billet findById(UUID id) {
            return null;
        }

        @Override
        public List<Billet> findAll() {
            return Collections.emptyList();
        }

        @Override
        public boolean isPlaceDispo(Place place, Seance seance) {
            return false;
        }
    }

    @BeforeEach
    void setUp() {
        UserSession.login(new Utilisateur(), EnumSet.allOf(Permission.class));
        service = new BilletService(new FakeBilletRepository());
    }

    @AfterEach
    void tearDown() {
        UserSession.logout();
    }

    @Test
    void modificationEtAnnulationDeBilletsRestentInterdites() {
        assertThrows(SecurityException.class, () -> service.modifierReservation(null));
        assertThrows(SecurityException.class, () -> service.annulerReservation(null));
    }
}
