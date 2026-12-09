package com.conectapro.controller;

import com.conectapro.model.Vaga;
import com.conectapro.repository.VagaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vagas")
@CrossOrigin(origins = "*")
public class VagaController {

    @Autowired
    private VagaRepository vagaRepository;

    @GetMapping
    public List<Vaga> listarTodas() {
        return vagaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vaga> buscarPorId(@PathVariable Long id) {
        return vagaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/filtrar")
    public ResponseEntity<List<Vaga>> filtrarVagas(
            @RequestParam(required = false) String localizacao,
            @RequestParam(required = false) String areaAtuacao,
            @RequestParam(required = false) String nivelExperiencia,
            @RequestParam(required = false) Boolean inclusivaPcd) {
        
        List<Vaga> vagas = vagaRepository.buscarComFiltros(localizacao, areaAtuacao, nivelExperiencia, inclusivaPcd);
        return ResponseEntity.ok(vagas);
    }
}
