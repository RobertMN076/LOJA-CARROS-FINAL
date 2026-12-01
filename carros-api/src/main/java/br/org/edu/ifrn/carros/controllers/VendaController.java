package br.org.edu.ifrn.carros.controllers;
import br.org.edu.ifrn.carros.dto.VendaRequest;
import br.org.edu.ifrn.carros.model.Venda;
import br.org.edu.ifrn.carros.services.VendaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/vendas")
public class VendaController {
    private final VendaService gerenciadorNegocio;
    public VendaController(VendaService gerenciadorNegocio) { this.gerenciadorNegocio = gerenciadorNegocio; }

    @GetMapping
    public List<Venda> listar() { return gerenciadorNegocio.listar(); }
    @GetMapping("/{id}")
    public Venda buscar(@PathVariable Long id) { return gerenciadorNegocio.buscar(id); }
    @PostMapping
    public ResponseEntity<Venda> criar(@Valid @RequestBody VendaRequest dadosRequisicao) {
        Venda registroPersistido = gerenciadorNegocio.criar(dadosRequisicao);
        return ResponseEntity.created(URI.create("/vendas/" + registroPersistido.getId())).body(registroPersistido);
    }
    @PutMapping("/{id}")
    public Venda atualizar(@PathVariable Long id, @Valid @RequestBody VendaRequest dadosRequisicao) {
        return gerenciadorNegocio.atualizar(id, dadosRequisicao);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        gerenciadorNegocio.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
