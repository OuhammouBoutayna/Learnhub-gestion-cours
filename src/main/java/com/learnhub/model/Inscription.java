package com.learnhub.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "inscriptions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"apprenant_id", "cours_id"}))
public class Inscription {

    public static final int PROGRESSION_MAX = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Un apprenant peut avoir plusieurs inscriptions
    @ManyToOne(optional = false)
    @JoinColumn(name = "apprenant_id", nullable = false)
    private Apprenant apprenant;

    // Un cours peut avoir plusieurs inscriptions
    @ManyToOne(optional = false)
    @JoinColumn(name = "cours_id", nullable = false)
    private Cours cours;

    // Pourcentage de progression : de 0 à 100
    @Column(nullable = false)
    private int progression = 0;

    @Column(nullable = false)
    private LocalDate dateInscription = LocalDate.now();

    public Inscription() {
    }

    public Inscription(Apprenant apprenant, Cours cours) {
        this.apprenant = apprenant;
        this.cours = cours;
    }

    // Règle métier : un cours est terminé quand la progression atteint 100 %
    public boolean isTermine() {
        return progression >= PROGRESSION_MAX;
    }

    public Long getId() {
        return id;
    }

    public Apprenant getApprenant() {
        return apprenant;
    }

    public Cours getCours() {
        return cours;
    }

    public int getProgression() {
        return progression;
    }

    public void setProgression(int progression) {
        if (progression < 0 || progression > PROGRESSION_MAX) {
            throw new IllegalArgumentException("La progression doit être comprise entre 0 et 100");
        }
        this.progression = progression;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }
}
