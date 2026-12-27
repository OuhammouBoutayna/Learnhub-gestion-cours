package com.learnhub.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.learnhub.model.Apprenant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

// Tests d'intégration de la couche d'accès aux données (base H2 en mémoire)
@DataJpaTest
@ActiveProfiles("test")
class ApprenantRepositoryTest {

    @Autowired
    private ApprenantRepository repository;

    @Test
    void enregistrerUnApprenantLuiAttribueUnIdentifiant() {
        Apprenant apprenant = repository.save(new Apprenant("Sara Alaoui", "sara@univ.ma"));
        assertNotNull(apprenant.getId());
        assertEquals(1, repository.count());
    }

    @Test
    void deuxApprenantsNePeuventPasAvoirLeMemeEmail() {
        repository.saveAndFlush(new Apprenant("Sara Alaoui", "sara@univ.ma"));
        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(new Apprenant("Autre Nom", "sara@univ.ma")));
    }

    @Test
    void unApprenantSupprimeNApparaitPlusDansFindAll() {
        Apprenant apprenant = repository.save(new Apprenant("Sara Alaoui", "sara@univ.ma"));
        repository.deleteById(apprenant.getId());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void rechercherParNomSansTenirCompteDesMajuscules() {
        repository.save(new Apprenant("Sara Alaoui", "sara@univ.ma"));
        repository.save(new Apprenant("Karim Benali", "karim@univ.ma"));
        assertEquals(1, repository.findByNomContainingIgnoreCase("sara").size());
    }
}
