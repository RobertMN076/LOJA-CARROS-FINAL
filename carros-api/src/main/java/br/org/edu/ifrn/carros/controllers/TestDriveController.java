package br.org.edu.ifrn.carros.controllers;
import br.org.edu.ifrn.carros.dto.*;
import br.org.edu.ifrn.carros.services.TestDriveService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/test-drives")
public class TestDriveController {
    private final TestDriveService agenda;
    public TestDriveController(TestDriveService agenda) { this.agenda=agenda; }
    @GetMapping("/disponibilidade")
    public List<LocalTime> disponibilidade(@RequestParam Long carroId, @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate data) {
        return agenda.disponibilidade(carroId,data);
    }
    @PostMapping
    public ResponseEntity<TestDriveResponse> criar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TestDriveRequest pedido) {
        var t=agenda.criar(Long.valueOf(jwt.getSubject()),pedido);
        return ResponseEntity.created(URI.create("/test-drives/"+t.id())).body(t);
    }
    @GetMapping("/{id}")
    public TestDriveResponse buscar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return agenda.buscar(id,Long.valueOf(jwt.getSubject()),"ADMIN".equals(jwt.getClaimAsString("perfil")));
    }
    @GetMapping("/meus")
    public List<TestDriveResponse> meus(@AuthenticationPrincipal Jwt jwt) { return agenda.meus(Long.valueOf(jwt.getSubject())); }
    @GetMapping
    public List<TestDriveResponse> listar(@RequestParam(required=false) Long carroId, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate data) { return agenda.listar(carroId,data); }
    @PatchMapping("/{id}/cancelar")
    public TestDriveResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return agenda.cancelar(id,Long.valueOf(jwt.getSubject()),"ADMIN".equals(jwt.getClaimAsString("perfil")));
    }
    @PatchMapping("/{id}/realizar")
    public TestDriveResponse realizar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) { return agenda.realizar(id,Long.valueOf(jwt.getSubject())); }
}
