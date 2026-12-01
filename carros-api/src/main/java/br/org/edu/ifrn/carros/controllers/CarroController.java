package br.org.edu.ifrn.carros.controllers;

import br.org.edu.ifrn.carros.dto.CarroRequest;
import br.org.edu.ifrn.carros.model.Carro;
import br.org.edu.ifrn.carros.services.CarroService;
import br.org.edu.ifrn.carros.services.FotoService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/carros")
public class CarroController {
    private final CarroService gerenciadorNegocio;
    private final FotoService gestorImagens;
    public CarroController(CarroService gerenciadorNegocio, FotoService gestorImagens) {
        this.gerenciadorNegocio = gerenciadorNegocio;
        this.gestorImagens = gestorImagens;
    }
    @GetMapping
    public List<Carro> listar(
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) String modelo,
            @RequestParam(required = false) BigDecimal precoMin,
            @RequestParam(required = false) BigDecimal precoMax,
            @RequestParam(required = false) Integer ano
    ) {
        return gerenciadorNegocio.listar(marca, modelo, precoMin, precoMax, ano);
    }
    @GetMapping("/{id}")
    public Carro buscar(@PathVariable Long id) {
        return gerenciadorNegocio.buscarDisponivel(id);
    }
    @GetMapping("/{id}/foto")
    public ResponseEntity<Resource> buscarFoto(@PathVariable Long id) {
        Carro veiculo = gerenciadorNegocio.buscarDisponivel(id);
        String nomeInformado = veiculo.getFotoPrincipal();
        Resource recurso = gestorImagens.carregar(nomeInformado);

        MediaType tipoSelecionado = nomeInformado.endsWith(".png")
                ? MediaType.IMAGE_PNG
                : nomeInformado.endsWith(".webp")
                ? MediaType.parseMediaType("image/webp")
                : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(tipoSelecionado)
                .header("X-Content-Type-Options", "nosniff")
                .body(recurso);
    }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Carro> criar(
            @Valid @RequestPart("dados") CarroRequest dadosRequisicao,
            @RequestPart("foto") MultipartFile imagemRecebida
    ) {
        Carro veiculo = gerenciadorNegocio.criar(dadosRequisicao, imagemRecebida);
        return ResponseEntity
                .created(URI.create("/carros/" + veiculo.getId()))
                .body(veiculo);
    }
    @PutMapping("/{id}")
    public Carro atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CarroRequest dadosRequisicao
    ) {
        return gerenciadorNegocio.atualizar(id, dadosRequisicao);
    }
    @PutMapping(
            value = "/{id}/foto",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Carro atualizarFoto(
            @PathVariable Long id,
            @RequestPart("foto") MultipartFile imagemRecebida
    ) {
        return gerenciadorNegocio.atualizarFoto(id, imagemRecebida);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        gerenciadorNegocio.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
