package com.main.cinetrack.service;

import java.util.List;
import java.util.Objects;

import com.main.cinetrack.model.Tarif;
import com.main.cinetrack.repository.ITarifRepository;

public class TarifService {

    private final ITarifRepository tarifRepository;

    public TarifService(ITarifRepository tarifRepository) {
        this.tarifRepository = Objects.requireNonNull(tarifRepository, "tarifRepository ne doit pas être nul");
    }

    public boolean verifierTarif(Tarif tarif) {
        return tarif != null;
    }

    public boolean ajouterTarif(Tarif tarif) {
        if (!verifierTarif(tarif)) {
            return false;
        }
        tarifRepository.ajouter(tarif);
        return true;
    }

    public boolean modifierTarif(Tarif tarif) {
        if (!verifierTarif(tarif)) {
            return false;
        }
        tarifRepository.modifier(tarif);
        return true;
    }

    public boolean supprimerTarif(int idTarif) {
        if (idTarif <= 0) {
            return false;
        }
        tarifRepository.supprimer(idTarif);
        return true;
    }
    public List<Tarif> listerTarif(){
        return tarifRepository.findAll();
    }
}