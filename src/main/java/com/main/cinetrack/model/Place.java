package com.main.cinetrack.model;

public class Place {
    private Salle salle;
    private int collone;
    private char rangee;

    public Place(Salle salle, int collone, char rangee) {
        this.salle = salle;
        this.collone = collone;
        this.rangee = rangee;

    }

    public Salle getSalle() {
        return salle;
    }

    public int getCollone() {
        return collone;
    }

    public char getRangee() {
        return rangee;
    }

    public void setSalle(Salle salle) {
        this.salle = salle;
    }

    public void setCollone(int collone) {
        this.collone = collone;
    }

    public void setRangee(char rangee) {
        this.rangee = rangee;
    }
}
