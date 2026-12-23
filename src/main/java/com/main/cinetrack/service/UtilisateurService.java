package com.main.cinetrack.service;

import com.main.cinetrack.model.Role;
import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Utilisateur;
import com.main.cinetrack.repository.IUtilisateurRepository;
import com.main.cinetrack.security.UserSession;

public class UtilisateurService  {

    private final IUtilisateurRepository userRepository;

    public UtilisateurService(IUtilisateurRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean can(Permission permission) {
        return UserSession.can(permission);
    }

    public void ajouterCaissierajouterCaissier(Utilisateur user) {
        if (!can(Permission.AJOUTER_UTILISATEUR)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_UTILISATEUR);
        }
    }

     public boolean supprimerCaissier(int idUser) {
        if (!can(Permission.SUPPRIMER_UTILISATEUR)) {
            throw new SecurityException("Permission requise : " + Permission.SUPPRIMER_UTILISATEUR);
        }
        return true;
    }


    public void modifierResponsabiliter(int idUser, Role nouveauRole) {
        if (!can(Permission.MODIFIER_UTILISATEUR)) {
            throw new SecurityException("Permission requise : " + Permission.MODIFIER_UTILISATEUR);
        }
    }
}
