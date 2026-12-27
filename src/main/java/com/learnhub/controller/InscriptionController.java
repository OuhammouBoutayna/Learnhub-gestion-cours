package com.learnhub.controller;

import com.learnhub.dto.InscriptionRequest;
import com.learnhub.dto.ProgressionRequest;
import com.learnhub.model.Apprenant;
import com.learnhub.model.Cours;
import com.learnhub.model.Inscription;
import com.learnhub.repository.ApprenantRepository;
import com.learnhub.repository.CoursRepository;
import com.learnhub.repository.InscriptionRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inscriptions")
public class InscriptionController {

    private final InscriptionRepository repository;
    private final ApprenantRepository apprenantRepository;
    private final CoursRepository coursRepository;

    public InscriptionController(InscriptionRepository repository, ApprenantRepository apprenantRepository,
                                 CoursRepository coursRepository) {
        this.repository = repository;
        this.apprenantRepository = apprenantRepository;
        this.coursRepository = coursRepository;
    }

    // GET /api/inscriptions?apprenantId=1 ou ?coursId=2 : suivre la progression
    @GetMapping
    public List<Inscription> lister(@RequestParam(required = false) Long apprenantId,
                                    @RequestParam(required = false) Long coursId) {
        if (apprenantId != null) {
            return repository.findByApprenantId(apprenantId);
        }
        if (coursId != null) {
            return repository.findByCoursId(coursId);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Inscription chercher(@PathVariable Long id) {
        return trouver(id);
    }

    // Inscrire un apprenant à un cours
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Inscription inscrire(@Valid @RequestBody InscriptionRequest requete) {
        Apprenant apprenant = apprenantRepository.findById(requete.apprenantId())
                .orElseThrow(() -> new RessourceIntrouvableException("Apprenant introuvable"));
        Cours cours = coursRepository.findById(requete.coursId())
                .orElseThrow(() -> new RessourceIntrouvableException("Cours introuvable"));
        if (repository.existsByApprenantIdAndCoursId(apprenant.getId(), cours.getId())) {
            throw new ConflitException("L'apprenant est déjà inscrit à ce cours");
        }
        return repository.save(new Inscription(apprenant, cours));
    }

    // Mettre à jour la progression (0 à 100)
    @PutMapping("/{id}/progression")
    public Inscription mettreAJourProgression(@PathVariable Long id,
                                              @Valid @RequestBody ProgressionRequest requete) {
        Inscription inscription = trouver(id);
        inscription.setProgression(requete.progression());
        return repository.save(inscription);
    }

    // Désinscrire
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desinscrire(@PathVariable Long id) {
        trouver(id);
        repository.deleteById(id);
    }

    private Inscription trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Inscription introuvable"));
    }
}
