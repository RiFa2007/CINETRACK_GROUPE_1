package com.main.cinetrack.service;

import com.main.cinetrack.database.DataBaseConnexion;
import com.main.cinetrack.model.Film;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.FilmRepository;
import com.main.cinetrack.repository.ISeanceRepository;
import com.main.cinetrack.repository.SalleRepository;
import com.main.cinetrack.repository.SeanceRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

public class SeanceDaoTest {
    ISeanceRepository repository;
    @BeforeEach
    void setUp(){
        repository = new SeanceRepository(new DataBaseConnexion());
    }

    @Test
    void recupereUneSeance(){
        Assertions.assertNotNull(repository.findById(1));
    }

    @Test
    void AjouterUneSeanceValide(){
        Salle salle = new SalleService(new SalleRepository(new DataBaseConnexion()),repository).listerSalle().get(0);
        Film film = new FilmService(new FilmRepository(new DataBaseConnexion())).listeFilm().get(0);
        Seance seance = new Seance(film,salle, LocalDate.now(), LocalTime.now(),30);

        Assertions.assertDoesNotThrow(()->repository.ajouter(seance));

    }

}
