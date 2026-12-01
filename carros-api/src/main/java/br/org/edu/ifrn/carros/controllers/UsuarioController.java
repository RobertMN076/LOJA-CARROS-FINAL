package br.org.edu.ifrn.carros.controllers;

import br.org.edu.ifrn.carros.dto.CadastroUsuarioRequest;
import br.org.edu.ifrn.carros.dto.UsuarioRequest;
import br.org.edu.ifrn.carros.model.Usuario;
import br.org.edu.ifrn.carros.services.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService gerenciadorNegocio;
    public UsuarioController(UsuarioService gerenciadorNegocio) {
        this.gerenciadorNegocio = gerenciadorNegocio;
    }

    @GetMapping
    public List<Usuario> listar() {
        return gerenciadorNegocio.listar();
    }
    @GetMapping("/{id}")
    public Usuario buscar(@PathVariable Long id) {
        return gerenciadorNegocio.buscar(id);
    }
    @PostMapping
    public ResponseEntity<Usuario> criar(
            @Valid @RequestBody CadastroUsuarioRequest dadosRequisicao
    ) {
        Usuario contaUsuario = gerenciadorNegocio.criar(dadosRequisicao);

        return ResponseEntity
                .created(URI.create("/usuarios/" + contaUsuario.getId()))
                .body(contaUsuario);
    }
    @PutMapping("/{id}")
    public Usuario atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest dadosRequisicao
    ) {
        return gerenciadorNegocio.atualizar(id, dadosRequisicao);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        gerenciadorNegocio.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
