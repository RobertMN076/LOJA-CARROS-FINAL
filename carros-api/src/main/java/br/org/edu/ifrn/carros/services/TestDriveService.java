package br.org.edu.ifrn.carros.services;

import br.org.edu.ifrn.carros.dto.*;
import br.org.edu.ifrn.carros.events.ModuloEvento;
import br.org.edu.ifrn.carros.model.*;
import br.org.edu.ifrn.carros.repository.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
public class TestDriveService {
    private static final LocalTime ABERTURA = LocalTime.of(8, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(18, 0);
    private static final int DURACAO = 30;
    private final TestDriveRepository agenda;
    private final CarroRepository carros;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;
    private final Clock relogio;

    public TestDriveService(TestDriveRepository agenda, CarroRepository carros, UsuarioRepository usuarios,
                            ApplicationEventPublisher eventos, Clock relogio) {
        this.agenda=agenda; this.carros=carros; this.usuarios=usuarios; this.eventos=eventos; this.relogio=relogio;
    }
    private LocalDateTime agora() { return LocalDateTime.now(relogio); }
    private ResponseStatusException erro(HttpStatus status, String mensagem) { return new ResponseStatusException(status, mensagem); }
    private void exigirDisponivel(Carro carro) {
        if (carro.getSituacao() != SituacaoCarro.DISPONIVEL) throw erro(HttpStatus.CONFLICT, "Veículo indisponível para test drive.");
    }
    private boolean dentroDoExpediente(LocalDateTime inicio) {
        return inicio.getDayOfWeek() != DayOfWeek.SUNDAY && !inicio.toLocalTime().isBefore(ABERTURA)
            && inicio.toLocalDate().equals(inicio.plusMinutes(DURACAO).toLocalDate())
            && !inicio.plusMinutes(DURACAO).toLocalTime().isAfter(FECHAMENTO);
    }
    @Transactional(readOnly=true)
    public List<LocalTime> disponibilidade(Long carroId, LocalDate data) {
        exigirDisponivel(carros.findById(carroId).orElseThrow(() -> erro(HttpStatus.NOT_FOUND,"Veículo não encontrado.")));
        LocalDateTime agora = agora();
        if (data.isBefore(agora.toLocalDate())) throw erro(HttpStatus.BAD_REQUEST,"Data passada.");
        if (data.getDayOfWeek()==DayOfWeek.SUNDAY) return List.of();
        var ocupados=agenda.findByCarroIdAndSituacaoAndDataHoraGreaterThanEqualAndDataHoraLessThan(carroId,
            SituacaoTestDrive.CONFIRMADO,data.atStartOfDay().minusMinutes(DURACAO),data.plusDays(1).atStartOfDay());
        List<LocalTime> livres=new ArrayList<>();
        for (LocalTime hora=ABERTURA; hora.isBefore(FECHAMENTO); hora=hora.plusMinutes(DURACAO)) {
            LocalDateTime inicio=data.atTime(hora);
            if (inicio.isAfter(agora) && ocupados.stream().noneMatch(t -> t.getDataHora().isBefore(inicio.plusMinutes(DURACAO))
                && t.getDataHora().plusMinutes(DURACAO).isAfter(inicio))) livres.add(hora);
        }
        return livres;
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public TestDriveResponse criar(Long usuarioId, TestDriveRequest pedido) {
        LocalDateTime inicio=pedido.dataHora();
        if (inicio==null || inicio.getSecond()!=0 || inicio.getNano()!=0 || !inicio.isAfter(agora()))
            throw erro(HttpStatus.BAD_REQUEST,"Informe um horário futuro, com precisão de minutos.");
        if (!dentroDoExpediente(inicio)) throw erro(HttpStatus.BAD_REQUEST,"Horário fora do expediente (segunda a sábado, 08h às 18h).");
        Carro carro=carros.bloquear(pedido.carroId()).orElseThrow(() -> erro(HttpStatus.NOT_FOUND,"Veículo não encontrado."));
        exigirDisponivel(carro);
        if (!inicio.isAfter(agora())) throw erro(HttpStatus.BAD_REQUEST,"O horário já passou.");
        if (agenda.existsByCarroIdAndSituacaoAndDataHoraGreaterThanAndDataHoraLessThan(pedido.carroId(),
            SituacaoTestDrive.CONFIRMADO,inicio.minusMinutes(DURACAO),inicio.plusMinutes(DURACAO)))
            throw erro(HttpStatus.CONFLICT,"Este horário está ocupado. Escolha outro horário.");
        Usuario usuario=usuarios.findById(usuarioId).orElseThrow(() -> erro(HttpStatus.UNAUTHORIZED,"Usuário não encontrado."));
        if (usuario.getPerfil()!=PerfilUsuario.CLIENTE) throw erro(HttpStatus.FORBIDDEN,"Somente clientes podem agendar.");
        TestDrive t=agenda.save(new TestDrive(carro,usuario,inicio,agora()));
        emitir("TEST_DRIVE_AGENDADO",t,usuarioId);
        return TestDriveResponse.de(t);
    }
    @Transactional(readOnly=true)
    public TestDriveResponse buscar(Long id, Long ator, boolean admin) {
        TestDrive t=agenda.findById(id).orElseThrow(() -> erro(HttpStatus.NOT_FOUND,"Agendamento não encontrado."));
        if (!admin && !t.getUsuario().getId().equals(ator)) throw erro(HttpStatus.NOT_FOUND,"Agendamento não encontrado.");
        return TestDriveResponse.de(t);
    }
    @Transactional(readOnly=true)
    public List<TestDriveResponse> meus(Long usuarioId) {
        return agenda.findByUsuarioIdOrderByDataHoraDesc(usuarioId).stream().map(TestDriveResponse::de).toList();
    }
    @Transactional(readOnly=true)
    public List<TestDriveResponse> listar(Long carroId, LocalDate data) {
        LocalDateTime inicio=data==null ? LocalDateTime.of(1000,1,1,0,0) : data.atStartOfDay();
        LocalDateTime fim=data==null ? LocalDateTime.of(9999,12,31,23,59) : data.plusDays(1).atStartOfDay();
        return agenda.consultar(carroId,inicio,fim).stream().map(TestDriveResponse::de).toList();
    }
    @Transactional
    public TestDriveResponse cancelar(Long id, Long ator, boolean admin) {
        TestDrive t=agenda.bloquear(id).orElseThrow(() -> erro(HttpStatus.NOT_FOUND,"Agendamento não encontrado."));
        if (!admin && !t.getUsuario().getId().equals(ator)) throw erro(HttpStatus.NOT_FOUND,"Agendamento não encontrado.");
        if (t.getSituacao()!=SituacaoTestDrive.CONFIRMADO || !t.getDataHora().isAfter(agora()))
            throw erro(HttpStatus.CONFLICT,"Somente agendamentos futuros e confirmados podem ser cancelados.");
        t.cancelar(); emitir("TEST_DRIVE_CANCELADO",t,ator); return TestDriveResponse.de(t);
    }
    @Transactional
    public TestDriveResponse realizar(Long id, Long ator) {
        TestDrive t=agenda.bloquear(id).orElseThrow(() -> erro(HttpStatus.NOT_FOUND,"Agendamento não encontrado."));
        if (t.getSituacao()!=SituacaoTestDrive.CONFIRMADO || t.getDataHora().plusMinutes(DURACAO).isAfter(agora()))
            throw erro(HttpStatus.CONFLICT,"Somente test drives confirmados cujo horário terminou podem ser concluídos.");
        t.realizar(); emitir("TEST_DRIVE_REALIZADO",t,ator); return TestDriveResponse.de(t);
    }
    private void emitir(String acao, TestDrive t, Long ator) {
        eventos.publishEvent(new ModuloEvento(UUID.randomUUID().toString(),"TEST_DRIVE",acao,t.getId(),
            "Ator="+ator+"; cliente="+t.getUsuario().getId()+"; veículo="+t.getCarro().getId()+"; início="+t.getDataHora(),Instant.now(relogio).toString()));
    }
}
