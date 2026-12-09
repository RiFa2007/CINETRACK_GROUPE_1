package com.main.cinetrack.repository;

import com.main.cinetrack.model.Place;

import java.util.List;

public interface IPlaceRepository {
    void ajouter(Place place);

    /** Suppression logique : la place est marquée supprimée, jamais effacée de la base. */
    void supprimer(int idSalle, String rangee, int colonne);

    Place findById(int idSalle, String rangee, int colonne);

    List<Place> findAll();
}
