package com.learnhub.controller;

import com.learnhub.model.Categorie;
import com.learnhub.repository.CategorieRepository;
import com.learnhub.repository.CoursRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieRepository repository;
    private final CoursRepository coursRepository;

    public CategorieController(CategorieRepository repository, CoursRepository coursRepository) {
        this.repository = repository;
        this.coursRepository = coursRepository;
    }

    @GetMapping
    public List<Categorie> lister() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Categorie chercher(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categorie ajouter(@Valid @RequestBody Categorie categorie) {
        if (repository.existsByNomIgnoreCase(categorie.getNom())) {
            throw new ConflitException("Cette catégorie existe déjà");
        }
        return repository.save(categorie);
    }

    @PutMapping("/{id}")
    public Categorie modifier(@PathVariable Long id, @Valid @RequestBody Categorie donnees) {
        Categorie categorie = trouver(id);
        categorie.setNom(donnees.getNom());
        return repository.save(categorie);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        trouver(id);
        if (coursRepository.existsByCategorieId(id)) {
            throw new ConflitException("Impossible de supprimer une catégorie qui contient des cours");
        }
        repository.deleteById(id);
    }

    private Categorie trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable"));
    }
}
