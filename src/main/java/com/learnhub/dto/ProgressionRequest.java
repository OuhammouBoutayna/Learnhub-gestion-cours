package com.learnhub.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Données reçues pour mettre à jour la progression d'une inscription
public record ProgressionRequest(
        @NotNull(message = "La progression est obligatoire")
        @Min(value = 0, message = "La progression doit être comprise entre 0 et 100")
        @Max(value = 100, message = "La progression doit être comprise entre 0 et 100")
        Integer progression) {
}
