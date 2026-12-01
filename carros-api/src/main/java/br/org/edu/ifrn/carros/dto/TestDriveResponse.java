package br.org.edu.ifrn.carros.dto;
import br.org.edu.ifrn.carros.model.*;
import java.time.LocalDateTime;
public record TestDriveResponse(Long id, Long carroId, String veiculo, Long usuarioId, String cliente,
    LocalDateTime dataHora, LocalDateTime fim, LocalDateTime criadoEm, SituacaoTestDrive situacao) {
    public static TestDriveResponse de(TestDrive t) {
        return new TestDriveResponse(t.getId(), t.getCarro().getId(), t.getCarro().getMarca()+" "+t.getCarro().getModelo(),
            t.getUsuario().getId(), t.getUsuario().getNome(), t.getDataHora(), t.getDataHora().plusMinutes(30), t.getCriadoEm(), t.getSituacao());
    }
}
