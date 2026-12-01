package br.org.edu.ifrn.logs.model;

import br.org.edu.ifrn.logs.events.CarroEvento;
import br.org.edu.ifrn.logs.events.ModuloEvento;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "log_operacao")
public class LogOperacao {
    private static final ZoneId BRASILIA = ZoneId.of("America/Sao_Paulo");
    @Id
    @Column(length = 36)
    private String eventoId;
    @Column(nullable = false)
    private String acao;
    private Long carroId;
    private String modelo;
    private Integer ano;
    @Column(precision = 12, scale = 2)
    private BigDecimal preco;
    @Column(length = 50)
    private String modulo;
    private Long entidadeId;
    @Column(length = 500)
    private String descricao;
    @Column(nullable = false)
    private LocalDateTime ocorridoEm;
    @Column(nullable = false)
    private LocalDateTime recebidoEm;

    protected LogOperacao() {}

    public LogOperacao(CarroEvento eventoAtual) {
        this.eventoId = eventoAtual.eventoId();
        this.acao = eventoAtual.acao();
        this.carroId = eventoAtual.carroId();
        this.modelo = eventoAtual.modelo();
        this.ano = eventoAtual.ano();
        this.preco = eventoAtual.preco();
        this.modulo = "CARROS";
        this.entidadeId = eventoAtual.carroId();
        this.descricao = eventoAtual.modelo();
        registrarHorarios(eventoAtual.ocorridoEm());
    }

    public LogOperacao(ModuloEvento eventoAtual) {
        this.eventoId = eventoAtual.eventoId();
        this.acao = eventoAtual.acao();
        this.modulo = eventoAtual.modulo();
        this.entidadeId = eventoAtual.entidadeId();
        this.descricao = eventoAtual.descricao();
        registrarHorarios(eventoAtual.ocorridoEm());
    }

    private void registrarHorarios(String instanteOcorrencia) {
        this.ocorridoEm = LocalDateTime.ofInstant(Instant.parse(instanteOcorrencia), BRASILIA);
        this.recebidoEm = LocalDateTime.now(BRASILIA);
    }

    public String getEventoId() { return eventoId; }
    public String getAcao() { return acao; }
    public Long getCarroId() { return carroId; }
    public String getModelo() { return modelo; }
    public Integer getAno() { return ano; }
    public BigDecimal getPreco() { return preco; }
    public String getModulo() { return modulo == null ? "CARROS" : modulo; }
    public Long getEntidadeId() { return entidadeId == null ? carroId : entidadeId; }
    public String getDescricao() { return descricao == null ? modelo : descricao; }
    public LocalDateTime getOcorridoEm() { return ocorridoEm; }
    public LocalDateTime getRecebidoEm() { return recebidoEm; }
}
