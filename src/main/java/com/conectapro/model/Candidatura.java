package com.conectapro.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "candidatura", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"candidato_id", "vaga_id"})
})
public class Candidatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidato_id", nullable = false)
    private Candidato candidato;

    @ManyToOne
    @JoinColumn(name = "vaga_id", nullable = false)
    private Vaga vaga;

    private LocalDate dataEnvio = LocalDate.now();
    private String status = "ENVIADA";

    @Column(length = 500)
    private String mensagem;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Candidato getCandidato() { return candidato; }
    public void setCandidato(Candidato candidato) { this.candidato = candidato; }
    public Vaga getVaga() { return vaga; }
    public void setVaga(Vaga vaga) { this.vaga = vaga; }
    public LocalDate getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDate dataEnvio) { this.dataEnvio = dataEnvio; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
