package br.com.banco.application.usecase;

import br.com.banco.domain.exception.BoletoNaoEncontradoException;
import br.com.banco.domain.exception.ContaNaoEncontradaException;
import br.com.banco.domain.model.Boleto;
import br.com.banco.domain.model.Conta;
import br.com.banco.domain.port.in.GerenciarBoletoUseCase;
import br.com.banco.domain.port.out.BoletoMessagePort;
import br.com.banco.domain.port.out.BoletoRepositoryPort;
import br.com.banco.domain.port.out.ContaRepositoryPort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class GerenciarBoletoUseCaseImpl implements GerenciarBoletoUseCase {

    private final BoletoRepositoryPort boletoRepository;
    private final ContaRepositoryPort contaRepository;
    private final BoletoMessagePort boletoMessagePort;

    public GerenciarBoletoUseCaseImpl(BoletoRepositoryPort boletoRepository,
                                      ContaRepositoryPort contaRepository,
                                      BoletoMessagePort boletoMessagePort) {
        this.boletoRepository = boletoRepository;
        this.contaRepository = contaRepository;
        this.boletoMessagePort = boletoMessagePort;
    }

    @Override
    public Boleto emitir(Long contaId, BigDecimal valor, LocalDate vencimento, String beneficiario) {
        Conta conta = contaRepository.buscarPorId(contaId)
            .orElseThrow(() -> new ContaNaoEncontradaException(contaId));

        String codigoBarras = gerarCodigoBarras(conta, valor);
        Boleto boleto = new Boleto(contaId, codigoBarras, valor, vencimento, beneficiario);
        return boletoRepository.salvar(boleto);
    }

    @Override
    @Async
    @Transactional
    public void processarAsync(Long boletoId) {
        System.out.printf("[BoletoUseCase] [Thread: %s] Iniciando boleto %d%n",
            Thread.currentThread().getName(), boletoId);

        Boleto boleto = boletoRepository.buscarPorId(boletoId)
            .orElseThrow(() -> new BoletoNaoEncontradoException(boletoId));

        try {
            boleto.marcarComoProcessando();
            boletoRepository.salvar(boleto);

            TimeUnit.SECONDS.sleep(2);

            if (boleto.isVencido()) {
                boleto.marcarComoVencido();
            } else {
                Conta conta = contaRepository.buscarPorId(boleto.getContaId())
                    .orElseThrow(() -> new ContaNaoEncontradaException(boleto.getContaId()));

                if (conta.getSaldo().compareTo(boleto.getValor()) >= 0) {
                    conta.debitar(boleto.getValor());
                    contaRepository.salvar(conta);
                    boleto.marcarComoPago();
                } else {
                    boleto.marcarComoErro("Saldo insuficiente");
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            boleto.marcarComoErro("Processamento interrompido");
        } catch (Exception e) {
            boleto.marcarComoErro("Erro: " + e.getMessage());
            System.err.printf("[BoletoUseCase] ERRO no boleto %d: %s%n", boletoId, e.getMessage());
        }

        boletoRepository.salvar(boleto);
        System.out.printf("[BoletoUseCase] [Thread: %s] Boleto %d finalizado: %s%n",
            Thread.currentThread().getName(), boletoId, boleto.getStatus());
    }

    @Override
    public void publicarNaFila(Long boletoId) {
        if (boletoRepository.buscarPorId(boletoId).isEmpty()) {
            throw new BoletoNaoEncontradoException(boletoId);
        }
        boletoMessagePort.publicarBoleto(boletoId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Boleto> buscarPorId(Long id) {
        return boletoRepository.buscarPorId(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Boleto> listarPorConta(Long contaId) {
        return boletoRepository.listarPorConta(contaId);
    }

    private String gerarCodigoBarras(Conta conta, BigDecimal valor) {
        String base = "341"
            + conta.getAgencia()
            + conta.getNumeroConta().replaceAll("[^0-9]", "")
            + String.format("%010d", valor.multiply(new BigDecimal("100")).longValue());

        return base.length() >= 47
            ? base.substring(0, 47)
            : String.format("%-47s", base).replace(' ', '0');
    }
}
