package com.main.cinetrack.repository;

import com.main.cinetrack.model.Tarif;

import java.util.List;

public interface ITarifRepository {

    void ajouter(Tarif tarif);

    void modifier(Tarif tarif);

    void supprimer(int id);

    Tarif findById(int id);

    List<Tarif> findAll();
}
