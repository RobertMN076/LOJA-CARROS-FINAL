
package br.org.edu.ifrn.carros.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class FotoService {

    private static final Logger loggerAplicacao = LoggerFactory.getLogger(FotoService.class);
    private static final long LIMITE_UPLOAD_BYTES = 5L * 1024 * 1024;

    private final Path pastaImagens;

    public FotoService(@Value("${app.imagens.diretorio}") String diretorioConfigurado) {
        this.pastaImagens = Path.of(diretorioConfigurado).toAbsolutePath().normalize();
    }

    public String salvar(MultipartFile imagemRecebida) {
        if (imagemRecebida.isEmpty() || imagemRecebida.getSize() > LIMITE_UPLOAD_BYTES) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Fotografia vazia ou maior que 5 MB.");
        }

        try {
            byte[] bytesDoArquivo = imagemRecebida.getBytes();
            String formatoImagem = identificarFormato(bytesDoArquivo);
            String nomeInformado = UUID.randomUUID() + "." + formatoImagem;

            Files.createDirectories(pastaImagens);
            Files.write(pastaImagens.resolve(nomeInformado), bytesDoArquivo, StandardOpenOption.CREATE_NEW);

            return nomeInformado;
        } catch (IOException erroCapturado) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao salvar fotografia.", erroCapturado);
        }
    }

    public Resource carregar(String nomeInformado) {
        if (nomeInformado == null || !nomeInformado.matches("[0-9a-f-]{36}\\.(jpg|png|webp)")) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Fotografia não encontrada.");
        }

        Path arquivoLocal = pastaImagens.resolve(nomeInformado);

        if (!Files.isRegularFile(arquivoLocal, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Fotografia não encontrada.");
        }

        return new FileSystemResource(arquivoLocal);
    }

    public void apagar(String nomeInformado) {
        if (nomeInformado == null || !nomeInformado.matches("[0-9a-f-]{36}\\.(jpg|png|webp)")) {
            return;
        }
        try {
            Files.deleteIfExists(pastaImagens.resolve(nomeInformado));
        } catch (IOException erroCapturado) {
            loggerAplicacao.warn("Não foi possível remover a fotografia {}", nomeInformado, erroCapturado);
        }
    }

    private String identificarFormato(byte[] bytesRecebidos) {
        if (bytesRecebidos.length >= 3
                && bytesRecebidos[0] == (byte) 0xFF
                && bytesRecebidos[1] == (byte) 0xD8
                && bytesRecebidos[2] == (byte) 0xFF) {
            return "jpg";
        }

        if (bytesRecebidos.length >= 8
                && bytesRecebidos[0] == (byte) 0x89
                && bytesRecebidos[1] == 0x50
                && bytesRecebidos[2] == 0x4E
                && bytesRecebidos[3] == 0x47
                && bytesRecebidos[4] == 0x0D
                && bytesRecebidos[5] == 0x0A
                && bytesRecebidos[6] == 0x1A
                && bytesRecebidos[7] == 0x0A) {
            return "png";
        }

        if (bytesRecebidos.length >= 12
                && bytesRecebidos[0] == 'R'
                && bytesRecebidos[1] == 'I'
                && bytesRecebidos[2] == 'F'
                && bytesRecebidos[3] == 'F'
                && bytesRecebidos[8] == 'W'
                && bytesRecebidos[9] == 'E'
                && bytesRecebidos[10] == 'B'
                && bytesRecebidos[11] == 'P') {
            return "webp";
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Formato de imagem não permitido.");
    }
}
