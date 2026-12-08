package br.org.edu.ifrn.carros.services;

import br.org.edu.ifrn.carros.dto.CarroRequest;
import br.org.edu.ifrn.carros.events.CarroEvento;
import br.org.edu.ifrn.carros.model.Carro;
import br.org.edu.ifrn.carros.model.SituacaoCarro;
import br.org.edu.ifrn.carros.repository.CarroRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CarroService {
    private final CarroRepository repositorioDados;
    private final ApplicationEventPublisher publicadorDominio;
    private final FotoService gestorImagens;

    public CarroService(
            CarroRepository repositorioDados,
            ApplicationEventPublisher publicadorDominio,
            FotoService gestorImagens
    ) {
        this.repositorioDados = repositorioDados;
        this.publicadorDominio = publicadorDominio;
        this.gestorImagens = gestorImagens;
    }

    @Transactional(readOnly = true)
    public List<Carro> listar(String marcaInformada, String modeloInformado,
                              BigDecimal precoInicial, BigDecimal precoFinal,
                              Integer anoReferencia) {
        if ((precoInicial != null && precoInicial.signum() < 0)
                || (precoFinal != null && precoFinal.signum() < 0)
                || (precoInicial != null && precoFinal != null
                && precoInicial.compareTo(precoFinal) > 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Faixa de preço inválida.");
        }

        return repositorioDados.pesquisar(
                marcaInformada == null || marcaInformada.isBlank() ? null : marcaInformada.trim(),
                modeloInformado == null || modeloInformado.isBlank() ? null : modeloInformado.trim(),
                precoInicial,
                precoFinal,
                anoReferencia
        );
    }

    @Transactional(readOnly = true)
    public List<Carro> listarTodos() {
        return repositorioDados.findAll();
    }

    @Transactional(readOnly = true)
    public Carro buscar(Long identificadorRegistro) {
        return repositorioDados.findById(identificadorRegistro)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Carro não encontrado."));
    }

    @Transactional(readOnly = true)
    public Carro buscarDisponivel(Long identificadorRegistro) {
        Carro veiculo = buscar(identificadorRegistro);
        if (veiculo.getSituacao() != SituacaoCarro.DISPONIVEL) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Carro não encontrado.");
        }
        return veiculo;
    }

    @Transactional
    public Carro criar(CarroRequest dadosRequisicao, MultipartFile imagemRecebida) {
        String arquivoLocal = gestorImagens.salvar(imagemRecebida);
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int estadoOperacao) {
                        if (estadoOperacao != STATUS_COMMITTED) {
                            gestorImagens.apagar(arquivoLocal);
                        }
                    }
                }
        );
        Carro veiculo = new Carro(
                dadosRequisicao.marca(),
                dadosRequisicao.modelo(),
                dadosRequisicao.anoFabricacao(),
                dadosRequisicao.anoModelo(),
                dadosRequisicao.cor(),
                dadosRequisicao.quilometragem(),
                dadosRequisicao.combustivel(),
                dadosRequisicao.transmissao(),
                dadosRequisicao.preco(),
                dadosRequisicao.descricao(),
                dadosRequisicao.situacao()
        );

        veiculo.definirFoto(arquivoLocal);
        Carro registroPersistido = repositorioDados.save(veiculo);
        emitirEvento("CARRO_CRIADO", registroPersistido);
        return registroPersistido;
    }

    @Transactional
    public Carro atualizar(Long identificadorRegistro, CarroRequest dadosRequisicao) {
        Carro veiculo = bloquear(identificadorRegistro);
        veiculo.atualizar(
                dadosRequisicao.marca(),
                dadosRequisicao.modelo(),
                dadosRequisicao.anoFabricacao(),
                dadosRequisicao.anoModelo(),
                dadosRequisicao.cor(),
                dadosRequisicao.quilometragem(),
                dadosRequisicao.combustivel(),
                dadosRequisicao.transmissao(),
                dadosRequisicao.preco(),
                dadosRequisicao.descricao(),
                dadosRequisicao.situacao()
        );
        emitirEvento("CARRO_ATUALIZADO", veiculo);
        return veiculo;
    }

    @Transactional
    public Carro atualizarFoto(Long identificadorRegistro, MultipartFile imagemRecebida) {
        Carro veiculo = bloquear(identificadorRegistro);
        String imagemAnterior = veiculo.getFotoPrincipal();
        String imagemAtualizada = gestorImagens.salvar(imagemRecebida);
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int estadoOperacao) {
                        if (estadoOperacao == STATUS_COMMITTED) {
                            if (imagemAnterior != null) {
                                gestorImagens.apagar(imagemAnterior);
                            }
                        } else {
                            gestorImagens.apagar(imagemAtualizada);
                        }
                    }
                }
        );

        veiculo.definirFoto(imagemAtualizada);
        emitirEvento("CARRO_FOTO_ATUALIZADA", veiculo);
        return veiculo;
    }

    @Transactional
    public void excluir(Long identificadorRegistro) {
        Carro veiculo = bloquear(identificadorRegistro);
        veiculo.desativar();
        emitirEvento("CARRO_DESATIVADO", veiculo);
    }
    private Carro bloquear(Long id) {
        return repositorioDados.bloquear(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Carro não encontrado."));
    }
    private void emitirEvento(String acao, Carro veiculo) {
        publicadorDominio.publishEvent(new CarroEvento(
                UUID.randomUUID().toString(),
                acao,
                veiculo.getId(),
                veiculo.getModelo(),
                veiculo.getAnoFabricacao(),
                veiculo.getPreco(),
                Instant.now().toString()
        ));
    }
}
