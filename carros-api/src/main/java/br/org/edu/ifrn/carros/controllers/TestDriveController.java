package br.org.edu.ifrn.carros.controllers;
import br.org.edu.ifrn.carros.dto.TestDriveRequest;
import br.org.edu.ifrn.carros.model.TestDrive;
import br.org.edu.ifrn.carros.services.TestDriveService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/test-drives")
public class TestDriveController {
    private final TestDriveService gerenciadorNegocio;
    public TestDriveController(TestDriveService gerenciadorNegocio) { this.gerenciadorNegocio = gerenciadorNegocio; }

    @GetMapping
    public List<TestDrive> listar() { return gerenciadorNegocio.listar(); }
    @GetMapping("/{id}")
    public TestDrive buscar(@PathVariable Long id) { return gerenciadorNegocio.buscar(id); }
    @PostMapping
    public ResponseEntity<TestDrive> criar(@Valid @RequestBody TestDriveRequest dadosRequisicao) {
        TestDrive registroPersistido = gerenciadorNegocio.criar(dadosRequisicao);
        return ResponseEntity.created(URI.create("/test-drives/" + registroPersistido.getId())).body(registroPersistido);
    }
    @PutMapping("/{id}")
    public TestDrive atualizar(@PathVariable Long id, @Valid @RequestBody TestDriveRequest dadosRequisicao) {
        return gerenciadorNegocio.atualizar(id, dadosRequisicao);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        gerenciadorNegocio.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
