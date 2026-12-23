package com.main.cinetrack.service;

import com.main.cinetrack.model.Place;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.repository.IPlaceRepository;
import com.main.cinetrack.security.UserSession;

import java.util.List;

public class PlaceService {

    private final IPlaceRepository placeRepository;

    public PlaceService(IPlaceRepository placeRepository){
        this.placeRepository = placeRepository;
    }

    public boolean can(Permission permission) {
        return UserSession.can(permission);
    }

    public void ajouterPlace(Place p){
        if (!can(Permission.AJOUTER_PLACE)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_PLACE);
        }
        placeRepository.ajouter(p);
    }
    public void supprimerPlace(int idSalle, String rangee, int colonne) {
        if (!can(Permission.SUPPRIMER_PLACE)) {
            throw new SecurityException("Permission requise : " + Permission.SUPPRIMER_PLACE);
        }
        placeRepository.supprimer(idSalle, rangee, colonne);
    }
    public List<Place> listerPlace(){
        if (!can(Permission.CONSULTER_PLACE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_PLACE);
        }
        return  placeRepository.findAll();
    }

    public List<Place> listerPlaces(Salle salle) {
        if (!can(Permission.CONSULTER_PLACE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_PLACE);
        }
        return placeRepository.findAll();
    }
}
