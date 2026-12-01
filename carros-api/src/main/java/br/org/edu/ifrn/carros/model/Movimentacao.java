package br.org.edu.ifrn.carros.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name = "movimentacao")
public class Movimentacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimentacao tipo;

    @Column(nullable = false, length = 240)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;
    protected Movimentacao() {}
    public Movimentacao(TipoMovimentacao tipoSelecionado, String descricaoRecebida, BigDecimal valorInformado) { atualizar(tipoSelecionado, descricaoRecebida, valorInformado); }
    public void atualizar(TipoMovimentacao tipoSelecionado, String descricaoRecebida, BigDecimal valorInformado) {
        this.tipo = tipoSelecionado;
        this.descricao = descricaoRecebida.trim();
        this.valor = valorInformado;
    }
    public Long getId() { return id; }
    public TipoMovimentacao getTipo() { return tipo; }
    public String getDescricao() { return descricao; }
    public BigDecimal getValor() { return valor; }
}
