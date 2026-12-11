package com.main.cinetrack.service;

import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.repository.IPlaceRepository;

import java.util.List;

public class PlaceService {

    private final IPlaceRepository placeRepository;

    public PlaceService(IPlaceRepository placeRepository){
        this.placeRepository = placeRepository;
    }

    public void ajouterPlace(Place p){
        placeRepository.ajouter(p);
    }
    public void supprimerPlace(int idSalle, String rangee, int colonne) {
        placeRepository.supprimer(idSalle, rangee, colonne);
    }
    public List<Place> listerPlace(){
        return  placeRepository.findAll();
    }

    public List<Place> listerPlaces(Salle salle) {
        return placeRepository.findAll();
    }
}
