package com.learnhub.dto;

import jakarta.validation.constraints.NotNull;

// Données reçues pour inscrire un apprenant à un cours
public record InscriptionRequest(
        @NotNull(message = "L'apprenant est obligatoire")
        Long apprenantId,

        @NotNull(message = "Le cours est obligatoire")
        Long coursId) {
}
