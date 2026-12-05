package com.main.cinetrack.model;

import java.util.UUID;

public class Billet {
    private UUID numero;
    private int nombreDeClientAdmin;
    private Tarif tarif;
    private Place place;
    private Seance seance;
    private Utilisateur utilisateur;

    public Billet(UUID numero,
                  int nombreDeClientAdmin,
                  Tarif tarif,
                  Place place,
                  Seance seance,
                  Utilisateur utilisateur){
        this.numero = numero;
        this.nombreDeClientAdmin = nombreDeClientAdmin;
        this.tarif = tarif;
        this.place = place;
        this.seance = seance;
        this.utilisateur = utilisateur;
    }

    /** Constructeur pour une nouvelle réservation : le numéro (UUID) sera généré lors de l'achat. */
    public Billet(int nombreDeClientAdmin,
                  Tarif tarif,
                  Place place,
                  Seance seance,
                  Utilisateur utilisateur){
        this(null, nombreDeClientAdmin, tarif, place, seance, utilisateur);
    }

    //Getters
    public int getNombreDeClientAdmin() {
        return nombreDeClientAdmin;
    }
    public UUID getNumero() {
        return numero;
    }
    public Place getPlace() {
        return place;
    }

    public Tarif getTarif() {
        return tarif;
    }

    public Seance getSeance() {
        return seance;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    // Setters
    public void setNumero(UUID numero) {
        this.numero = numero;
    }
    public void setNombreDeClientAdmin(int nombreDeClientAdmin) {
        this.nombreDeClientAdmin = nombreDeClientAdmin;
    }
    public void setTarif(Tarif tarif) {
        this.tarif = tarif;
    }
    public void setPlace(Place place) {
        this.place = place;
    }
    public void setSeance(Seance seance) {
        this.seance = seance;
    }
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

}
