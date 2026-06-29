package br.com.banco.domain.port.in;

import br.com.banco.domain.model.Boleto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GerenciarBoletoUseCase {
    Boleto emitir(Long contaId, BigDecimal valor, LocalDate vencimento, String beneficiario);
    void processarAsync(Long boletoId);
    void publicarNaFila(Long boletoId);
    Optional<Boleto> buscarPorId(Long id);
    List<Boleto> listarPorConta(Long contaId);
}
