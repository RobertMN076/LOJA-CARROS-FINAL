package br.org.edu.ifrn.carros.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_drive", indexes = @Index(name="idx_td_agenda", columnList="carro_id,situacao,data_hora"))
public class TestDrive {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="carro_id", nullable=false)
    private Carro carro;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="usuario_id", nullable=false)
    private Usuario usuario;
    @Column(name="data_hora", nullable=false)
    private LocalDateTime dataHora;
    @Column(nullable=false, length=20)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @org.hibernate.annotations.ColumnDefault("'CONFIRMADO'")
    @Enumerated(EnumType.STRING)
    private SituacaoTestDrive situacao = SituacaoTestDrive.CONFIRMADO;
    private LocalDateTime criadoEm;
    protected TestDrive() {}
    public TestDrive(Carro carro, Usuario usuario, LocalDateTime dataHora, LocalDateTime criadoEm) {
        this.carro=carro; this.usuario=usuario; this.dataHora=dataHora; this.criadoEm=criadoEm;
    }
    public Long getId() { return id; }
    public Carro getCarro() { return carro; }
    public Usuario getUsuario() { return usuario; }
    public LocalDateTime getDataHora() { return dataHora; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public SituacaoTestDrive getSituacao() { return situacao; }
    public void cancelar() { situacao = SituacaoTestDrive.CANCELADO; }
    public void realizar() { situacao = SituacaoTestDrive.REALIZADO; }
}
