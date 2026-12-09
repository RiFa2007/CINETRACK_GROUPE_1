package com.main.cinetrack.exception;

/** Levée quand il ne reste plus de place disponible pour la séance demandée. */
public class PlacesInsuffisantesException extends Exception {
    public PlacesInsuffisantesException(String message) {
        super(message);
    }
}
