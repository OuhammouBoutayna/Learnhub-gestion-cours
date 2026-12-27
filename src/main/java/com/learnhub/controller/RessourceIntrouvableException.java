package com.learnhub.controller;

// Levée quand une ressource demandée n'existe pas : réponse HTTP 404
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
