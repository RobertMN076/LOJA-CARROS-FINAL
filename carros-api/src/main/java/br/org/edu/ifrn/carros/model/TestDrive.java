package br.org.edu.ifrn.carros.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "test_drive")
public class TestDrive {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long carroId;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private LocalDateTime dataHora;
    protected TestDrive() {}
    public TestDrive(Long identificadorVeiculo, Long identificadorUsuario, LocalDateTime horarioSolicitado) { atualizar(identificadorVeiculo, identificadorUsuario, horarioSolicitado); }
    public void atualizar(Long identificadorVeiculo, Long identificadorUsuario, LocalDateTime horarioSolicitado) {
        this.carroId = identificadorVeiculo;
        this.usuarioId = identificadorUsuario;
        this.dataHora = horarioSolicitado;
    }
    public Long getId() { return id; }
    public Long getCarroId() { return carroId; }
    public Long getUsuarioId() { return usuarioId; }
    public LocalDateTime getDataHora() { return dataHora; }
}
