package br.com.banco.application.usecase;

import br.com.banco.domain.exception.ContaNaoEncontradaException;
import br.com.banco.domain.model.Conta;
import br.com.banco.domain.model.enums.TipoConta;
import br.com.banco.domain.port.in.GerenciarContaUseCase;
import br.com.banco.domain.port.out.ContaRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GerenciarContaUseCaseImpl implements GerenciarContaUseCase {

    private final ContaRepositoryPort contaRepository;

    public GerenciarContaUseCaseImpl(ContaRepositoryPort contaRepository) {
        this.contaRepository = contaRepository;
    }

    @Override
    public Conta criar(String titular, String numeroConta, String agencia, TipoConta tipo) {
        Conta conta = new Conta(titular, numeroConta, agencia, tipo);
        return contaRepository.salvar(conta);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Conta> buscarPorId(Long id) {
        return contaRepository.buscarPorId(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Conta> listarTodas() {
        return contaRepository.listarTodas();
    }

    @Override
    public Conta creditar(Long contaId, BigDecimal valor) {
        Conta conta = contaRepository.buscarPorId(contaId)
            .orElseThrow(() -> new ContaNaoEncontradaException(contaId));
        conta.creditar(valor);
        return contaRepository.salvar(conta);
    }

    @Override
    public Conta debitar(Long contaId, BigDecimal valor) {
        Conta conta = contaRepository.buscarPorId(contaId)
            .orElseThrow(() -> new ContaNaoEncontradaException(contaId));
        conta.debitar(valor);
        return contaRepository.salvar(conta);
    }

    @Override
    public void desativar(Long contaId) {
        Conta conta = contaRepository.buscarPorId(contaId)
            .orElseThrow(() -> new ContaNaoEncontradaException(contaId));
        conta.desativar();
        contaRepository.salvar(conta);
    }
}
