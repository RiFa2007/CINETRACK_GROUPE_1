package com.main.cinetrack.repository;

import java.sql.SQLException;
import java.util.List;
import com.main.cinetrack.model.Seance;

public interface ISeanceRepository {

    void ajouter(Seance seance) throws SQLException, ClassNotFoundException;

    void modifier(Seance seance);

    void supprimer(int id);

    Seance findById(int id);

    List<Seance> findAll();

    List<Seance> troisProchaineSeance();

    List<Seance> findByDate(String date);


}