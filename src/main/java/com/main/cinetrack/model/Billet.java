package com.main.cinetrack.model;

import java.util.UUID;

public class Billet {
    private int id;
    private UUID numero;
    private int nombreDeClient;
    private Tarif tarif;
    private Place place;
    private Seance seance;

    public Billet(int id,
                  UUID numero,
                  int nombreDeClient,
                  Tarif tarif,
                  Place place,
                  Seance seance
                  ){
        this.numero = numero;
        this.nombreDeClient = nombreDeClient;
        this.tarif = tarif;
        this.place = place;
        this.seance = seance;
        this.id = id;
    }

    /** Constructeur pour une nouvelle réservation : le numéro (UUID) est généré par la base (uuidv7()). */
    public Billet(int nombreDeClient,
                  Tarif tarif,
                  Place place,
                  Seance seance){
        this(0,null, nombreDeClient, tarif, place, seance);
    }

    //Getters
    public int getNombreDeClient() {
        return nombreDeClient;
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

    // Setters
    public void setNumero(UUID numero) {
        this.numero = numero;
    }
    public void setNombreDeClient(int nombreDeClient) {
        this.nombreDeClient = nombreDeClient;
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

}
