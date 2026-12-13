package com.conectapro.repository;

import com.conectapro.model.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {
    boolean existsByCandidatoIdAndVagaId(Long candidatoId, Long vagaId);
    List<Candidatura> findByCandidatoId(Long candidatoId);
}
