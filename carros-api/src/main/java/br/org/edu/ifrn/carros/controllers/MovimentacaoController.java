package br.org.edu.ifrn.carros.controllers;
import br.org.edu.ifrn.carros.dto.MovimentacaoRequest;
import br.org.edu.ifrn.carros.model.Movimentacao;
import br.org.edu.ifrn.carros.services.MovimentacaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/contabilidade")
public class MovimentacaoController {
    private final MovimentacaoService gerenciadorNegocio;
    public MovimentacaoController(MovimentacaoService gerenciadorNegocio) { this.gerenciadorNegocio = gerenciadorNegocio; }

    @GetMapping
    public List<Movimentacao> listar() { return gerenciadorNegocio.listar(); }
    @GetMapping("/{id}")
    public Movimentacao buscar(@PathVariable Long id) { return gerenciadorNegocio.buscar(id); }
    @PostMapping
    public ResponseEntity<Movimentacao> criar(@Valid @RequestBody MovimentacaoRequest dadosRequisicao) {
        Movimentacao registroPersistido = gerenciadorNegocio.criar(dadosRequisicao);
        return ResponseEntity.created(URI.create("/contabilidade/" + registroPersistido.getId())).body(registroPersistido);
    }
    @PutMapping("/{id}")
    public Movimentacao atualizar(@PathVariable Long id, @Valid @RequestBody MovimentacaoRequest dadosRequisicao) {
        return gerenciadorNegocio.atualizar(id, dadosRequisicao);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        gerenciadorNegocio.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
