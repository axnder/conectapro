package com.conectapro.config;

import com.conectapro.model.Candidato;
import com.conectapro.model.Empresa;
import com.conectapro.model.Vaga;
import com.conectapro.repository.CandidatoRepository;
import com.conectapro.repository.EmpresaRepository;
import com.conectapro.repository.VagaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DadosIniciais implements CommandLineRunner {

    public static final String EMAIL_CANDIDATO_DEMO = "gabriel@conectapro.com";

    private final EmpresaRepository empresaRepository;
    private final VagaRepository vagaRepository;
    private final CandidatoRepository candidatoRepository;

    public DadosIniciais(EmpresaRepository empresaRepository, VagaRepository vagaRepository,
                         CandidatoRepository candidatoRepository) {
        this.empresaRepository = empresaRepository;
        this.vagaRepository = vagaRepository;
        this.candidatoRepository = candidatoRepository;
    }

    @Override
    public void run(String... args) {
        if (candidatoRepository.findByEmail(EMAIL_CANDIDATO_DEMO).isEmpty()) {
            Candidato candidato = new Candidato();
            candidato.setNome("Gabriel Mendonça");
            candidato.setEmail(EMAIL_CANDIDATO_DEMO);
            candidato.setSenha("123456");
            candidatoRepository.save(candidato);
        }

        if (vagaRepository.count() > 0) {
            return;
        }

        Empresa tech = empresa("Tech Solutions", "11.111.111/0001-11", "rh@techsolutions.com");
        Empresa studio = empresa("Studio Criativo", "22.222.222/0001-22", "vagas@studiocriativo.com");
        Empresa innova = empresa("InnovaTech", "33.333.333/0001-33", "talentos@innovatech.com");
        Empresa casaNova = empresa("Casa Nova Distribuidora", "44.444.444/0001-44", "rh@casanova.com");
        Empresa conecta = empresa("Conecta Serviços", "55.555.555/0001-55", "rh@conectaservicos.com");

        vaga("Desenvolvedor Front-end Júnior", "Desenvolvimento de interfaces web com HTML, CSS e JavaScript.",
                "Patos, PB", "Híbrido", "R$ 2.500 – R$ 3.500", "Tecnologia", "Júnior", true, tech);
        vaga("Designer Gráfico", "Criação de peças visuais para redes sociais e campanhas.",
                "Remoto", "Remoto", "R$ 2.000 – R$ 3.000", "Design", "Júnior", false, studio);
        vaga("Estágio em Tecnologia da Informação", "Suporte a usuários e manutenção de computadores.",
                "Patos, PB", "Presencial", "R$ 900 – R$ 1.200", "Tecnologia", "Estágio", false, innova);
        vaga("Desenvolvedor Júnior", "Jornada flexível e ambiente com baixa estimulação.",
                "Campina Grande, PB", "Híbrido", "R$ 900 – R$ 1.200", "Tecnologia", "Júnior", true, innova);
        vaga("Auxiliar Administrativo", "Vaga para primeiro emprego: organização de documentos e planilhas.",
                "Campina Grande, PB", "Presencial", "R$ 1.600 – R$ 1.900", "Administrativo", "Primeiro emprego", false, casaNova);
        vaga("Assistente de Atendimento", "Atendimento ao cliente por telefone e presencialmente.",
                "Patos, PB", "Presencial", "R$ 1.500 – R$ 1.800", "Atendimento", "Júnior", true, conecta);
    }

    private Empresa empresa(String nome, String cnpj, String email) {
        Empresa empresa = new Empresa();
        empresa.setNome(nome);
        empresa.setCnpj(cnpj);
        empresa.setEmailCorporativo(email);
        return empresaRepository.save(empresa);
    }

    private void vaga(String titulo, String descricao, String localizacao, String modalidade, String salario,
                      String area, String nivel, boolean pcd, Empresa empresa) {
        Vaga vaga = new Vaga();
        vaga.setTitulo(titulo);
        vaga.setDescricao(descricao);
        vaga.setLocalizacao(localizacao);
        vaga.setModalidade(modalidade);
        vaga.setSalario(salario);
        vaga.setAreaAtuacao(area);
        vaga.setNivelExperiencia(nivel);
        vaga.setInclusivaPcd(pcd);
        vaga.setEmpresa(empresa);
        vagaRepository.save(vaga);
    }
}
