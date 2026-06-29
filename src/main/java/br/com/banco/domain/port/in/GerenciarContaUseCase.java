package br.com.banco.domain.port.in;

import br.com.banco.domain.model.Conta;
import br.com.banco.domain.model.enums.TipoConta;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface GerenciarContaUseCase {
    Conta criar(String titular, String numeroConta, String agencia, TipoConta tipo);
    Optional<Conta> buscarPorId(Long id);
    List<Conta> listarTodas();
    Conta creditar(Long contaId, BigDecimal valor);
    Conta debitar(Long contaId, BigDecimal valor);
    void desativar(Long contaId);
}
