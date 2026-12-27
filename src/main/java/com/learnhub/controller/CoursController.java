package com.learnhub.controller;

import com.learnhub.dto.CoursRequest;
import com.learnhub.model.Categorie;
import com.learnhub.model.Cours;
import com.learnhub.repository.CategorieRepository;
import com.learnhub.repository.CoursRepository;
import com.learnhub.repository.InscriptionRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cours")
public class CoursController {

    private final CoursRepository repository;
    private final CategorieRepository categorieRepository;
    private final InscriptionRepository inscriptionRepository;

    public CoursController(CoursRepository repository, CategorieRepository categorieRepository,
                           InscriptionRepository inscriptionRepository) {
        this.repository = repository;
        this.categorieRepository = categorieRepository;
        this.inscriptionRepository = inscriptionRepository;
    }

    // GET /api/cours?titre=java&categorieId=1 : recherche par titre et/ou catégorie
    @GetMapping
    public List<Cours> lister(@RequestParam(required = false) String titre,
                              @RequestParam(required = false) Long categorieId) {
        boolean avecTitre = titre != null && !titre.isBlank();
        if (avecTitre && categorieId != null) {
            return repository.findByTitreContainingIgnoreCaseAndCategorieId(titre, categorieId);
        }
        if (avecTitre) {
            return repository.findByTitreContainingIgnoreCase(titre);
        }
        if (categorieId != null) {
            return repository.findByCategorieId(categorieId);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Cours chercher(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cours ajouter(@Valid @RequestBody CoursRequest requete) {
        Categorie categorie = trouverCategorie(requete.categorieId());
        return repository.save(new Cours(requete.titre(), requete.description(), categorie));
    }

    @PutMapping("/{id}")
    public Cours modifier(@PathVariable Long id, @Valid @RequestBody CoursRequest requete) {
        Cours cours = trouver(id);
        cours.setTitre(requete.titre());
        cours.setDescription(requete.description());
        cours.setCategorie(trouverCategorie(requete.categorieId()));
        return repository.save(cours);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        trouver(id);
        if (inscriptionRepository.existsByCoursId(id)) {
            throw new ConflitException("Impossible de supprimer un cours qui a des inscriptions");
        }
        repository.deleteById(id);
    }

    private Cours trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Cours introuvable"));
    }

    private Categorie trouverCategorie(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable"));
    }
}
