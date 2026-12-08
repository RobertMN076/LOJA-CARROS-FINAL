package br.org.edu.ifrn.carros.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;

class FotoServiceTest {
    @TempDir Path pasta;

    @Test void salvaCarregaERemoveImagemComNomeGerado() throws Exception {
        FotoService fotos = new FotoService(pasta.toString());
        byte[] png = Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jqWQAAAAASUVORK5CYII=");
        String nome = fotos.salvar(new MockMultipartFile("foto", "../../original.png", "image/png", png));
        assertTrue(nome.matches("[0-9a-f-]{36}\\.png"));
        try (var stream = fotos.carregar(nome).getInputStream()) {
            assertArrayEquals(png, stream.readAllBytes());
        }
        fotos.apagar(nome);
        assertFalse(Files.exists(pasta.resolve(nome)));
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> fotos.carregar(nome)).getStatusCode().value());
    }

    @Test void rejeitaConteudoInvalidoVazioOuExcessivo() {
        FotoService fotos = new FotoService(pasta.toString());
        for (byte[] bytes : new byte[][] {new byte[0], new byte[]{1, 2, 3}, new byte[5 * 1024 * 1024 + 1]}) {
            assertEquals(400, assertThrows(ResponseStatusException.class,
                    () -> fotos.salvar(new MockMultipartFile("foto", "falso.png", "image/png", bytes))).getStatusCode().value());
        }
    }

    @Test void rejeitaLeituraERemocaoForaDoDiretorio() throws Exception {
        Path imagens = Files.createDirectory(pasta.resolve("imagens"));
        Path externo = Files.writeString(pasta.resolve("protegido.txt"), "preservar");
        FotoService fotos = new FotoService(imagens.toString());
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> fotos.carregar("../protegido.txt")).getStatusCode().value());
        fotos.apagar("../protegido.txt");
        fotos.apagar(null);
        assertEquals("preservar", Files.readString(externo));
    }
}
