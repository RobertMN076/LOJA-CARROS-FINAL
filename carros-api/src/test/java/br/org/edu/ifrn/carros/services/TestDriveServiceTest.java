package br.org.edu.ifrn.carros.services;

import br.org.edu.ifrn.carros.dto.*;
import br.org.edu.ifrn.carros.model.*;
import br.org.edu.ifrn.carros.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static br.org.edu.ifrn.carros.model.SituacaoTestDrive.*;

@ExtendWith(MockitoExtension.class)
class TestDriveServiceTest {
    @Mock TestDriveRepository agenda;
    @Mock CarroRepository carros;
    @Mock UsuarioRepository usuarios;
    @Mock ApplicationEventPublisher eventos;
    TestDriveService service;
    Carro carro;
    Usuario cliente;
    final LocalDateTime horario=LocalDateTime.of(2030,1,8,14,0);
    @BeforeEach void preparar() {
        service=new TestDriveService(agenda,carros,usuarios,eventos,Clock.fixed(Instant.parse("2030-01-07T12:00:00Z"),ZoneId.of("America/Fortaleza")));
        carro=mock(Carro.class); cliente=mock(Usuario.class);
    }
    void veiculoDisponivel(){when(carros.bloquear(1L)).thenReturn(Optional.of(carro));when(carro.getSituacao()).thenReturn(SituacaoCarro.DISPONIVEL);}
    void identidade(){when(carro.getId()).thenReturn(1L);when(cliente.getId()).thenReturn(2L);}
    TestDriveRequest pedido(LocalDateTime h){return new TestDriveRequest(1L,h);}
    void status(int esperado, org.junit.jupiter.api.function.Executable acao){assertEquals(esperado,assertThrows(ResponseStatusException.class,acao).getStatusCode().value());}
    @Test @DisplayName("Confirma uma reserva de 30 minutos e registra a criação") void confirma(){
        veiculoDisponivel(); identidade(); when(usuarios.findById(2L)).thenReturn(Optional.of(cliente));when(cliente.getPerfil()).thenReturn(PerfilUsuario.CLIENTE);
        when(agenda.save(any(TestDrive.class))).thenAnswer(i->i.getArgument(0));
        var t=service.criar(2L,pedido(horario));assertEquals(CONFIRMADO,t.situacao());assertEquals(horario.plusMinutes(30),t.fim());assertEquals(2L,t.usuarioId());assertNotNull(t.criadoEm());
        verify(agenda).save(any(TestDrive.class));verify(eventos).publishEvent(any(br.org.edu.ifrn.carros.events.ModuloEvento.class));
    }
    @Test @DisplayName("Conflito parcial de 15 minutos devolve HTTP 409") void conflito(){
        veiculoDisponivel();var h=horario.plusMinutes(15);when(agenda.existsByCarroIdAndSituacaoAndDataHoraGreaterThanAndDataHoraLessThan(1L,CONFIRMADO,h.minusMinutes(30),h.plusMinutes(30))).thenReturn(true);
        status(409,()->service.criar(2L,pedido(h)));verify(agenda,never()).save(any());verifyNoInteractions(eventos);
    }
    @Test void dataPassada(){status(400,()->service.criar(2L,pedido(horario.minusDays(10))));verifyNoInteractions(carros,agenda);}
    @Test void foraDoExpediente(){status(400,()->service.criar(2L,pedido(horario.withHour(18))));verifyNoInteractions(carros,agenda);}
    @Test void domingoFechado(){status(400,()->service.criar(2L,pedido(horario.with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.SUNDAY)))));}
    @Test void naoTerminaAntesDoFechamento(){status(400,()->service.criar(2L,pedido(horario.withHour(17).withMinute(45))));}
    @Test void vendido(){when(carros.bloquear(1L)).thenReturn(Optional.of(carro));when(carro.getSituacao()).thenReturn(SituacaoCarro.VENDIDO);status(409,()->service.criar(2L,pedido(horario)));verify(agenda,never()).save(any());}
    @Test void inativo(){when(carros.bloquear(1L)).thenReturn(Optional.of(carro));when(carro.getSituacao()).thenReturn(SituacaoCarro.INATIVO);status(409,()->service.criar(2L,pedido(horario)));}
    @Test void disponibilidadeRetiraDoisHorariosSobrepostos(){
        when(carros.findById(1L)).thenReturn(Optional.of(carro));when(carro.getSituacao()).thenReturn(SituacaoCarro.DISPONIVEL);
        var ocupado=new TestDrive(carro,cliente,horario.plusMinutes(15),horario.minusDays(1));
        when(agenda.findByCarroIdAndSituacaoAndDataHoraGreaterThanEqualAndDataHoraLessThan(eq(1L),eq(CONFIRMADO),any(),any())).thenReturn(List.of(ocupado));
        var livres=service.disponibilidade(1L,horario.toLocalDate());assertFalse(livres.contains(LocalTime.of(14,0)));assertFalse(livres.contains(LocalTime.of(14,30)));assertTrue(livres.contains(LocalTime.of(15,0)));assertEquals(18,livres.size());
    }
    @Test void cancelaFuturo(){identidade();var t=new TestDrive(carro,cliente,horario,horario.minusDays(1));when(agenda.bloquear(9L)).thenReturn(Optional.of(t));assertEquals(CANCELADO,service.cancelar(9L,2L,false).situacao());assertEquals(CANCELADO,t.getSituacao());verify(eventos).publishEvent(any(br.org.edu.ifrn.carros.events.ModuloEvento.class));}
    @Test void naoCancelaDeOutroCliente(){when(cliente.getId()).thenReturn(2L);var t=new TestDrive(carro,cliente,horario,horario.minusDays(1));when(agenda.bloquear(9L)).thenReturn(Optional.of(t));status(404,()->service.cancelar(9L,3L,false));assertEquals(CONFIRMADO,t.getSituacao());verifyNoInteractions(eventos);}
    @Test void naoCancelaPassado(){when(cliente.getId()).thenReturn(2L);var t=new TestDrive(carro,cliente,horario.minusDays(3),horario.minusDays(4));when(agenda.bloquear(9L)).thenReturn(Optional.of(t));status(409,()->service.cancelar(9L,2L,false));}
    @Test void adminPodeMarcarRealizadoDepoisDoHorario(){identidade();var t=new TestDrive(carro,cliente,horario.minusDays(3),horario.minusDays(4));when(agenda.bloquear(9L)).thenReturn(Optional.of(t));assertEquals(REALIZADO,service.realizar(9L,5L).situacao());}
    @Test void naoRealizaFuturo(){var t=new TestDrive(carro,cliente,horario,horario.minusDays(1));when(agenda.bloquear(9L)).thenReturn(Optional.of(t));status(409,()->service.realizar(9L,5L));}
}
