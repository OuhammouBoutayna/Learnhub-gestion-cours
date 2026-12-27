package com.learnhub.controller;

import com.learnhub.model.Apprenant;
import com.learnhub.repository.ApprenantRepository;
import com.learnhub.repository.InscriptionRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/apprenants")
public class ApprenantController {

    private final ApprenantRepository repository;
    private final InscriptionRepository inscriptionRepository;

    public ApprenantController(ApprenantRepository repository, InscriptionRepository inscriptionRepository) {
        this.repository = repository;
        this.inscriptionRepository = inscriptionRepository;
    }

    // GET /api/apprenants?nom=sara : recherche par nom
    @GetMapping
    public List<Apprenant> lister(@RequestParam(required = false) String nom) {
        if (nom != null && !nom.isBlank()) {
            return repository.findByNomContainingIgnoreCase(nom);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Apprenant chercher(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Apprenant ajouter(@Valid @RequestBody Apprenant apprenant) {
        if (repository.existsByEmail(apprenant.getEmail())) {
            throw new ConflitException("Cet email est déjà utilisé");
        }
        return repository.save(apprenant);
    }

    @PutMapping("/{id}")
    public Apprenant modifier(@PathVariable Long id, @Valid @RequestBody Apprenant donnees) {
        Apprenant apprenant = trouver(id);
        if (!apprenant.getEmail().equals(donnees.getEmail()) && repository.existsByEmail(donnees.getEmail())) {
            throw new ConflitException("Cet email est déjà utilisé");
        }
        apprenant.setNom(donnees.getNom());
        apprenant.setEmail(donnees.getEmail());
        return repository.save(apprenant);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        trouver(id);
        if (inscriptionRepository.existsByApprenantId(id)) {
            throw new ConflitException("Impossible de supprimer un apprenant inscrit à des cours");
        }
        repository.deleteById(id);
    }

    private Apprenant trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Apprenant introuvable"));
    }
}
