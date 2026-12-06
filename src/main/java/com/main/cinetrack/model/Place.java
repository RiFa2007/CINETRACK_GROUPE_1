package com.main.cinetrack.model;

public class Place {
    private Salle salle;
    private String rangee;
    private int colonne;
    private boolean supprimee;

    /** Constructeur complet : utilisé pour la lecture (SELECT) d'une place existante. */
    public Place(Salle salle, String rangee, int colonne, boolean supprimee) {
        this.salle = salle;
        this.rangee = rangee;
        this.colonne = colonne;
        this.supprimee = supprimee;
    }

    /** Constructeur pour une nouvelle place (jamais supprimée à la création). */
    public Place(Salle salle, String rangee, int colonne) {
        this(salle, rangee, colonne, false);
    }

    public Salle getSalle() {
        return salle;
    }

    public String getRangee() {
        return rangee;
    }

    public int getColonne() {
        return colonne;
    }

    /** Vrai si la place a été retirée (suppression logique), ex: changement de disposition de la salle. */
    public boolean getSupprimee() {
        return supprimee;
    }
}
