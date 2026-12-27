package com.learnhub.repository;

import com.learnhub.model.Apprenant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprenantRepository extends JpaRepository<Apprenant, Long> {

    boolean existsByEmail(String email);

    List<Apprenant> findByNomContainingIgnoreCase(String nom);
}
