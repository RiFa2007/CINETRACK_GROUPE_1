package com.main.cinetrack.service;

import java.util.List;
import java.util.Objects;

import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Tarif;
import com.main.cinetrack.repository.ITarifRepository;
import com.main.cinetrack.security.UserSession;

public class TarifService {

    private final ITarifRepository tarifRepository;

    public TarifService(ITarifRepository tarifRepository) {
        this.tarifRepository = Objects.requireNonNull(tarifRepository, "tarifRepository ne doit pas être nul");
    }

    public boolean can(Permission permission) {
        return UserSession.can(permission);
    }

    public boolean verifierTarif(Tarif tarif) {
        return tarif != null;
    }

    public boolean ajouterTarif(Tarif tarif) {
        if (!can(Permission.AJOUTER_TARIF)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_TARIF);
        }
        if (!verifierTarif(tarif)) {
            return false;
        }
        tarifRepository.ajouter(tarif);
        return true;
    }

    public boolean modifierTarif(Tarif tarif) {
        if (!can(Permission.MODIFIER_TARIF)) {
            throw new SecurityException("Permission requise : " + Permission.MODIFIER_TARIF);
        }
        if (!verifierTarif(tarif)) {
            return false;
        }
        tarifRepository.modifier(tarif);
        return true;
    }

    public boolean supprimerTarif(int idTarif) {
        if (!can(Permission.SUPPRIMER_TARIF)) {
            throw new SecurityException("Permission requise : " + Permission.SUPPRIMER_TARIF);
        }
        if (idTarif <= 0) {
            return false;
        }
        tarifRepository.supprimer(idTarif);
        return true;
    }
    public List<Tarif> listerTarif(){
        if (!can(Permission.CONSULTER_TARIF)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_TARIF);
        }
        return tarifRepository.findAll();
    }
}