package com.conectapro.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;

@Service
public class CurriculoService {

    private final String DIRETORIO_UPLOAD = "uploads/curriculos/";

    public String salvarCurriculoPDF(Long candidatoId, MultipartFile arquivo) throws IOException {
        if (arquivo.isEmpty() || !"application/pdf".equals(arquivo.getContentType())) {
            throw new IllegalArgumentException("Erro: Apenas arquivos no formato .pdf são permitidos.");
        }

        long tamanhoMaximo = 5 * 1024 * 1024; 
        if (arquivo.getSize() > tamanhoMaximo) {
            throw new IllegalArgumentException("Erro: O arquivo excede o limite máximo permitido de 5MB.");
        }

        Path diretorioPath = Paths.get(DIRETORIO_UPLOAD);
        if (!Files.exists(diretorioPath)) {
            Files.createDirectories(diretorioPath);
        }

        String nomeArquivo = "candidato_" + candidatoId + "_" + System.currentTimeMillis() + ".pdf";
        Path caminhoCompleto = diretorioPath.resolve(nomeArquivo);
        Files.copy(arquivo.getInputStream(), caminhoCompleto, StandardCopyOption.REPLACE_EXISTING);

        return caminhoCompleto.toString();
    }
}
