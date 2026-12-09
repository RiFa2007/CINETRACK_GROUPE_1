package com.main.cinetrack.repository;

import java.util.List;
import java.util.UUID;
import com.main.cinetrack.model.Billet;
import com.main.cinetrack.exception.PlaceReserveeException;
import com.main.cinetrack.exception.PlacesInsuffisantesException;
import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Seance;

public interface IBilletRepository {

    /**
     * Achète/réserve un billet via la procédure stockée 'acheter_billet'.
     * Le numéro du billet (UUID) est généré si billet.getNumero() est null.
     */
    void ajouter(Billet billet) throws PlaceReserveeException, PlacesInsuffisantesException;

    void modifier(Billet billet);

    void supprimer(UUID id);

    Billet findById(UUID id);

    List<Billet> findAll();

    public boolean isPlaceDispo(Place place, Seance seance);

}
