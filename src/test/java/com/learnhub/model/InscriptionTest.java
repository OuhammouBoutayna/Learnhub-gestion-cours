package com.learnhub.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests unitaires purs : aucune base, aucun Spring, exécution très rapide
class InscriptionTest {

    private Inscription nouvelleInscription() {
        Categorie categorie = new Categorie("DevOps");
        Cours cours = new Cours("Docker", "Conteneurs", categorie);
        return new Inscription(new Apprenant("Sara Alaoui", "sara@univ.ma"), cours);
    }

    @Test
    void uneNouvelleInscriptionCommenceAZero() {
        Inscription inscription = nouvelleInscription();
        assertEquals(0, inscription.getProgression());
        assertFalse(inscription.isTermine());
    }

    @Test
    void unCoursEstTermineA100Pourcent() {
        Inscription inscription = nouvelleInscription();
        inscription.setProgression(100);
        assertTrue(inscription.isTermine());
    }

    @Test
    void uneProgressionSuperieureA100EstRefusee() {
        Inscription inscription = nouvelleInscription();
        assertThrows(IllegalArgumentException.class, () -> inscription.setProgression(120));
    }

    @Test
    void uneProgressionNegativeEstRefusee() {
        Inscription inscription = nouvelleInscription();
        assertThrows(IllegalArgumentException.class, () -> inscription.setProgression(-5));
    }
}
