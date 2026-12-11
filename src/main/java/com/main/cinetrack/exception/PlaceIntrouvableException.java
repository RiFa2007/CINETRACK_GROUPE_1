package com.main.cinetrack.exception;

/** Levée quand la place demandée n'existe pas, ou n'appartient pas à la salle de la séance. */
public class PlaceIntrouvableException extends RuntimeException {
    public PlaceIntrouvableException(String message) {
        super(message);
    }
}
