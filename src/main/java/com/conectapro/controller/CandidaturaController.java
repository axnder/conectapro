package com.conectapro.controller;

import com.conectapro.config.DadosIniciais;
import com.conectapro.model.Candidato;
import com.conectapro.model.Candidatura;
import com.conectapro.model.Vaga;
import com.conectapro.repository.CandidatoRepository;
import com.conectapro.repository.CandidaturaRepository;
import com.conectapro.repository.VagaRepository;
import com.conectapro.service.CurriculoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidaturas")
@CrossOrigin(origins = "*")
public class CandidaturaController {

    @Autowired
    private CandidaturaRepository candidaturaRepository;

    @Autowired
    private CandidatoRepository candidatoRepository;

    @Autowired
    private VagaRepository vagaRepository;

    @Autowired
    private CurriculoService curriculoService;

    @GetMapping("/vagas")
    public List<Long> vagasComCandidatura() {
        Candidato candidato = candidatoDemo();
        return candidaturaRepository.findByCandidatoId(candidato.getId()).stream()
                .map(c -> c.getVaga().getId())
                .toList();
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> enviar(
            @RequestParam Long vagaId,
            @RequestParam(required = false) MultipartFile arquivo,
            @RequestParam(required = false) String mensagem) {

        Vaga vaga = vagaRepository.findById(vagaId).orElse(null);
        if (vaga == null) {
            return erro(HttpStatus.NOT_FOUND, "Vaga não encontrada.");
        }

        Candidato candidato = candidatoDemo();
        if (candidaturaRepository.existsByCandidatoIdAndVagaId(candidato.getId(), vagaId)) {
            return erro(HttpStatus.CONFLICT, "Você já enviou seu currículo para esta vaga.");
        }

        if (mensagem != null && mensagem.length() > 500) {
            return erro(HttpStatus.BAD_REQUEST, "A mensagem pode ter no máximo 500 caracteres.");
        }

        if (arquivo != null && !arquivo.isEmpty()) {
            try {
                String caminho = curriculoService.salvarCurriculoPDF(candidato.getId(), arquivo);
                candidato.setCaminhoCurriculoPdf(caminho);
                candidatoRepository.save(candidato);
            } catch (IllegalArgumentException e) {
                return erro(HttpStatus.BAD_REQUEST, e.getMessage());
            } catch (IOException e) {
                return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível salvar o arquivo.");
            }
        } else if (candidato.getCaminhoCurriculoPdf() == null) {
            return erro(HttpStatus.BAD_REQUEST, "Você ainda não tem currículo salvo. Anexe um arquivo PDF.");
        }

        Candidatura candidatura = new Candidatura();
        candidatura.setCandidato(candidato);
        candidatura.setVaga(vaga);
        candidatura.setMensagem(mensagem);
        candidaturaRepository.save(candidatura);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensagem", "Currículo enviado!"));
    }

    private Candidato candidatoDemo() {
        return candidatoRepository.findByEmail(DadosIniciais.EMAIL_CANDIDATO_DEMO).orElseThrow();
    }

    private ResponseEntity<Map<String, String>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("erro", mensagem));
    }
}
