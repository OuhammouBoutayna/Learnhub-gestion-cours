package com.learnhub.repository;

import com.learnhub.model.Inscription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByApprenantIdAndCoursId(Long apprenantId, Long coursId);

    boolean existsByApprenantId(Long apprenantId);

    boolean existsByCoursId(Long coursId);

    List<Inscription> findByApprenantId(Long apprenantId);

    List<Inscription> findByCoursId(Long coursId);
}
