package com.main.cinetrack.security;

import com.main.cinetrack.model.Permission;
import com.main.cinetrack.model.Utilisateur;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class UserSession {
    private static Utilisateur utilisateur;
    private static final Set<Permission> permissions = EnumSet.noneOf(Permission.class);

    private UserSession() {}

    public static void login(Utilisateur user, Set<Permission> droits) {
        Objects.requireNonNull(user);
        Objects.requireNonNull(droits);
        logout(); // efface la session précédente
        permissions.addAll(droits);
        utilisateur = user;
    }

    public static void logout() {
        utilisateur = null;
        permissions.clear();
    }

    public static boolean can(Permission permission) {
        return permissions.contains(permission); // false si personne n'est connecté
    }

    public static String getUserName() {
        return utilisateur == null ? "" : utilisateur.getUserName();
    }
}