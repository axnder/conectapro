package com.conectapro.repository;

import com.conectapro.model.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VagaRepository extends JpaRepository<Vaga, Long> {

    @Query("SELECT v FROM Vaga v WHERE " +
           "(:localizacao IS NULL OR v.localizacao = :localizacao) AND " +
           "(:areaAtuacao IS NULL OR v.areaAtuacao = :areaAtuacao) AND " +
           "(:nivelExperiencia IS NULL OR v.nivelExperiencia = :nivelExperiencia) AND " +
           "(:inclusivaPcd IS NULL OR v.inclusivaPcd = :inclusivaPcd)")
    List<Vaga> buscarComFiltros(
        @Param("localizacao") String localizacao,
        @Param("areaAtuacao") String areaAtuacao,
        @Param("nivelExperiencia") String nivelExperiencia,
        @Param("inclusivaPcd") Boolean inclusivaPcd
    );
}
