package com.learnhub.controller;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Gestion centralisée des erreurs : chaque erreur renvoie {"message": "..."}
@RestControllerAdvice
public class ApiExceptionHandler {

    // 400 : données invalides (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> donneesInvalides(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

    // 400 : corps JSON illisible
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonIllisible() {
        return ResponseEntity.badRequest().body(Map.of("message", "Le corps de la requête est invalide"));
    }

    // 400 : règle métier violée dans le modèle
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> regleMetier(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }

    // 404 : ressource introuvable
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, String>> introuvable(RessourceIntrouvableException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
    }

    // 409 : conflit détecté par l'application (email déjà utilisé, double inscription...)
    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<Map<String, String>> conflit(ConflitException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", ex.getMessage()));
    }

    // 409 : contrainte de la base de données violée (filet de sécurité)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integrite() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Opération impossible : donnée déjà existante ou encore utilisée"));
    }
}
