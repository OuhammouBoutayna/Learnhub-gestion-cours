package com.learnhub.controller;

// Levée quand une règle d'unicité est violée : réponse HTTP 409
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
