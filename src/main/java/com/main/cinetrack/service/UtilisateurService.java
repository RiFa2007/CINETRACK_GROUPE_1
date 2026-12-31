package com.main.cinetrack.service;

import java.util.List;

import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Role;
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

    public boolean verifierUtilisateur(Utilisateur user) {
        return user != null
                && user.getUserName() != null
                && !user.getUserName().trim().isEmpty()
                && user.getRole() != null;
    }

    public boolean ajouterCaissier(Utilisateur user) {
        if (!can(Permission.AJOUTER_UTILISATEUR)) {
            throw new SecurityException("Permission requise : " + Permission.AJOUTER_UTILISATEUR);
        }
        if (!verifierUtilisateur(user)) {
            return false;
        }
        userRepository.ajouter(user);
        return true;
    }

    public boolean supprimerCaissier(int idUser) {
        if (!can(Permission.SUPPRIMER_UTILISATEUR)) {
            throw new SecurityException("Permission requise : " + Permission.SUPPRIMER_UTILISATEUR);
        }
        if (idUser <= 0) {
            return false;
        }
        userRepository.supprimer(idUser);
        return true;
    }

    public boolean modifierResponsabiliter(int idUser, Role nouveauRole) {
        if (!can(Permission.MODIFIER_UTILISATEUR)) {
            throw new SecurityException("Permission requise : " + Permission.MODIFIER_UTILISATEUR);
        }
        if (idUser <= 0 || nouveauRole == null) {
            return false;
        }
        Utilisateur user = userRepository.findById(idUser);
        if (user == null) {
            return false;
        }
        Utilisateur modifie = new Utilisateur(user.getUserName(), "", idUser, nouveauRole);
        userRepository.modifier(modifie);
        return true;
    }

    public List<Utilisateur> listerUtilisateurs() {
        if (!can(Permission.CONSULTER_UTILISATEUR)) {
            throw new SecurityException("Permission requise : " + Permission.CONSULTER_UTILISATEUR);
        }
        return userRepository.findAll();
    }
}
