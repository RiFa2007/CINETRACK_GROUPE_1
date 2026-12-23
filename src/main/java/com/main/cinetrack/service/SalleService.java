package com.main.cinetrack.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.main.cinetrack.exception.CapaciteNegativeException;
import com.main.cinetrack.exception.IdInvalideException;
import com.main.cinetrack.exception.NomInvalideException;
import com.main.cinetrack.exception.SalleIntrouvableException;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.ISalleRepository;
import com.main.cinetrack.repository.ISeanceRepository;
import com.main.cinetrack.security.UserSession;

public class SalleService {

    private final ISalleRepository salleRepository;
    
    public SalleService(ISalleRepository salleRepository) {
        this.salleRepository = salleRepository;
    }

    public boolean can(Permission permission) {
        return UserSession.can(permission);
    }

    public void supprimerSalle(int id) throws SalleIntrouvableException {
        if (!can(Permission.SUPPRIMER_SALLE)) {
            throw new SecurityException("Permission requise : " + Permission.SUPPRIMER_SALLE);
        }
        trouverSalleParId(id);
        salleRepository.supprimer(id);
    }

    public void modifierSalle(Salle s) throws NomInvalideException,
            CapaciteNegativeException,
            IdInvalideException {
        if (!can(Permission.MODIFIER_SALLE)) {
            throw new SecurityException("Permission requise : " + Permission.MODIFIER_SALLE);
        }
        if (s == null) {
            throw new NomInvalideException("La salle ne doit pas être null");
        }
        if (s.getIdSalle() <= 0) {
            throw new IdInvalideException("L'id de la salle est invalide");
        }
        valideSalle(s);
        trouverSalleParId(s.getIdSalle());
        s.setNom(s.getNom().trim());
        salleRepository.modifier(s);
    }

    public void ajouterSalle(Salle s) throws NomInvalideException, CapaciteNegativeException {
        if (!can(Permission.AJOUTER_SALLE)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_SALLE);
        }
        valideSalle(s);
        s.setNom(s.getNom().trim());
        salleRepository.ajouter(s);
    }

    public Salle recupereSalle(int id) throws SalleIntrouvableException {
        if (!can(Permission.CONSULTER_SALLE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_SALLE);
        }
        return trouverSalleParId(id);
    }

    private Salle trouverSalleParId(int id) throws SalleIntrouvableException {
        if (id <= 0) {
            throw new SalleIntrouvableException("L'id de la salle est invalide");
        }
        Salle salle = salleRepository.findById(id);
        if (salle == null) {
            throw new SalleIntrouvableException("Aucune salle trouvée avec l'id " + id);
        }
        return salle;
    }

    private void valideSalle(Salle s) throws NomInvalideException, CapaciteNegativeException {
        if (s == null) {
            throw new NomInvalideException("La salle ne doit pas être null");
        }
        if (s.getNom() == null || s.getNom().trim().isEmpty()) {
            throw new NomInvalideException("Le nom de la salle ne doit pas être vide");
        }
        if (s.getCapacite() <= 0) {
            throw new CapaciteNegativeException("La capacité de la salle doit être strictement positive");
        }
    }


    public List<Salle> listerSalle() {
        if (!can(Permission.CONSULTER_SALLE)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_SALLE);
        }
        List<Salle> salles = salleRepository.findAll();
        return salles != null ? salles : new ArrayList<>();
    }
}
