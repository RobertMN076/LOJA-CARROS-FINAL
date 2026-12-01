package br.org.edu.ifrn.carros.services;
import br.org.edu.ifrn.carros.dto.CarroRequest;
import br.org.edu.ifrn.carros.model.*;
import br.org.edu.ifrn.carros.repository.CarroRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CarroServiceTest {
    @Mock CarroRepository repo; @Mock ApplicationEventPublisher eventos; @Mock FotoService fotos;
    @InjectMocks CarroService service;
    CarroRequest dados(String modelo){return new CarroRequest("Toyota",modelo,2024,2025,"Prata",100,"Flex","Automático",new BigDecimal("90000"),"Descrição",SituacaoCarro.DISPONIVEL);}
    @Test void criaVeiculoComFoto(){
        var foto=new MockMultipartFile("foto","teste.jpg","image/jpeg",new byte[]{1});
        when(fotos.salvar(foto)).thenReturn("foto.jpg");when(repo.save(any(Carro.class))).thenAnswer(i->i.getArgument(0));
        TransactionSynchronizationManager.initSynchronization();
        try{var c=service.criar(dados("Corolla"),foto);assertEquals("Corolla",c.getModelo());assertEquals("foto.jpg",c.getFotoPrincipal());verify(repo).save(c);}finally{TransactionSynchronizationManager.clearSynchronization();}
    }
    @Test void atualizaVeiculo(){var c=new Carro("Toyota","Antigo",2020,2020,"Azul",0,"Flex","Manual",BigDecimal.TEN,"Teste",SituacaoCarro.DISPONIVEL);when(repo.bloquear(1L)).thenReturn(Optional.of(c));assertEquals("Novo",service.atualizar(1L,dados("Novo")).getModelo());}
    @Test void rejeitaFaixaInvalida(){assertEquals(400,assertThrows(ResponseStatusException.class,()->service.listar(null,null,BigDecimal.TEN,BigDecimal.ONE,null)).getStatusCode().value());verifyNoInteractions(repo);}
}
