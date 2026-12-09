package com.main.cinetrack.exception;

/** Levée quand le tarif demandé n'existe pas. */
public class TarifIntrouvableException extends RuntimeException {
    public TarifIntrouvableException(String message) {
        super(message);
    }
}
