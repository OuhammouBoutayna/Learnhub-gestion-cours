package com.learnhub.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.learnhub.model.Apprenant;
import com.learnhub.model.Categorie;
import com.learnhub.model.Cours;
import com.learnhub.model.Inscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class CoursRepositoryTest {

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private CoursRepository coursRepository;

    @Autowired
    private ApprenantRepository apprenantRepository;

    @Autowired
    private InscriptionRepository inscriptionRepository;

    private Categorie devops;
    private Categorie web;

    @BeforeEach
    void preparer() {
        devops = categorieRepository.save(new Categorie("DevOps"));
        web = categorieRepository.save(new Categorie("Web"));
        coursRepository.save(new Cours("Docker pour débutants", "Conteneurs", devops));
        coursRepository.save(new Cours("Kubernetes", "Orchestration", devops));
        coursRepository.save(new Cours("HTML et CSS", "Pages web", web));
    }

    @Test
    void rechercherUnCoursParTitre() {
        assertEquals(1, coursRepository.findByTitreContainingIgnoreCase("docker").size());
    }

    @Test
    void filtrerLesCoursParCategorie() {
        assertEquals(2, coursRepository.findByCategorieId(devops.getId()).size());
    }

    @Test
    void rechercherParTitreEtCategorie() {
        assertTrue(coursRepository
                .findByTitreContainingIgnoreCaseAndCategorieId("html", devops.getId()).isEmpty());
        assertEquals(1, coursRepository
                .findByTitreContainingIgnoreCaseAndCategorieId("html", web.getId()).size());
    }

    @Test
    void unApprenantNePeutPasSInscrireDeuxFoisAuMemeCours() {
        Apprenant sara = apprenantRepository.save(new Apprenant("Sara Alaoui", "sara@univ.ma"));
        Cours docker = coursRepository.findByTitreContainingIgnoreCase("docker").get(0);
        inscriptionRepository.saveAndFlush(new Inscription(sara, docker));
        assertThrows(DataIntegrityViolationException.class,
                () -> inscriptionRepository.saveAndFlush(new Inscription(sara, docker)));
    }
}
