package com.learnhub.repository;

import com.learnhub.model.Cours;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursRepository extends JpaRepository<Cours, Long> {

    // Recherche par titre (partie du titre, sans tenir compte des majuscules)
    List<Cours> findByTitreContainingIgnoreCase(String titre);

    // Filtre par catégorie
    List<Cours> findByCategorieId(Long categorieId);

    // Recherche par titre ET catégorie
    List<Cours> findByTitreContainingIgnoreCaseAndCategorieId(String titre, Long categorieId);

    boolean existsByCategorieId(Long categorieId);
}
