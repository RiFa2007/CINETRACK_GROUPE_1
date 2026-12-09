package com.main.cinetrack.exception;

public class FilmException extends Exception {

    public FilmException(String message) {
        super(message);
    }

    public FilmException(String message, Throwable cause) {
        super(message, cause);
    }
}

