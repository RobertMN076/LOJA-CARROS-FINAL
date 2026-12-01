package br.org.edu.ifrn.carros.controllers;
import br.org.edu.ifrn.carros.dto.AdmRequest;
import br.org.edu.ifrn.carros.model.OperacaoAdm;
import br.org.edu.ifrn.carros.services.AdmService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/adm/operacoes")
public class AdmController {
    private final AdmService gerenciadorNegocio;
    public AdmController(AdmService gerenciadorNegocio) { this.gerenciadorNegocio = gerenciadorNegocio; }
    @PostMapping
    public ResponseEntity<OperacaoAdm> criar(@Valid @RequestBody AdmRequest dadosRequisicao) {
        OperacaoAdm registroAdministrativo = gerenciadorNegocio.criar(dadosRequisicao);
        return ResponseEntity.created(URI.create("/adm/operacoes/" + registroAdministrativo.getId())).body(registroAdministrativo);
    }
    @GetMapping
    public List<OperacaoAdm> listar() { return gerenciadorNegocio.listar(); }
    @GetMapping("/{id}")
    public OperacaoAdm buscar(@PathVariable Long id) { return gerenciadorNegocio.buscar(id); }
}
