package com.main.cinetrack.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Seance {
    // Attributs privés
    private int idSeance;
    private Film film;      // Clé étrangère vers films
    private Salle salle;     // Clé étrangère vers salles
    private LocalDate dateSeance;
    private LocalTime heure;
    private int placesDispo;
    // 1. Constructeur vide
    public Seance() {}//pour créer un objet vierge

    // 2. Constructeur complet (avec ID). Utilisé pour la lecture (SELECT)
    public Seance(int idSeance, Salle salle, Film film,  LocalDate dateSeance, LocalTime heure, int placesDispo) {
        this.idSeance = idSeance;
        this.film = film;
        this.salle = salle;
        this.dateSeance = dateSeance;
        this.heure = heure;
        this.placesDispo = placesDispo;
    }//donc  c'est pour voir les seances deja existantes dans la base de données

    // 3. Constructeur sans ID - utilisé pour l'insertion (INSERT) [2]
    public Seance(Film film, Salle salle,  LocalDate dateSeance, LocalTime heure, int placesDispo) {
        this.film = film;
        this.salle = salle;
        this.dateSeance = dateSeance;
        this.heure = heure;
        this.placesDispo = placesDispo;
    }

    // Getters et Setters obligatoires
    public int getIdSeance() { return idSeance; }
    public void setIdSeance(int id) { this.idSeance = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Salle getSalle() { return salle; }
    public void setSalle(Salle salle) { this.salle = salle; }

    public LocalDate getDateSeance() { return dateSeance; }
    public void setDateSeance(LocalDate date) { this.dateSeance = date; }

    public LocalTime getHeure() { return heure; }
    public void setHeure(LocalTime heure) { this.heure = heure; }

    public int getPlacesDispo() { return placesDispo; }
    public void setPlacesDispo(int places) { this.placesDispo = places; }


// 4. Constructeur pour UPDATE (avec idSeance + idFilm)
public Seance(int idSeance, Film film, Salle salle,  LocalDate dateSeance, LocalTime heure, int placesDispo) {
    this.idSeance = idSeance;
    this.film = film;
    this.salle = salle;
    this.dateSeance = dateSeance;
    this.heure = heure;
    this.placesDispo = placesDispo;
}

}