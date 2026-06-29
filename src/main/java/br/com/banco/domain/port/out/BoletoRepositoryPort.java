package br.com.banco.domain.port.out;

import br.com.banco.domain.model.Boleto;
import br.com.banco.domain.model.enums.StatusBoleto;

import java.util.List;
import java.util.Optional;

public interface BoletoRepositoryPort {
    Boleto salvar(Boleto boleto);
    Optional<Boleto> buscarPorId(Long id);
    List<Boleto> listarPorConta(Long contaId);
    List<Boleto> listarPorStatus(StatusBoleto status);
    List<Boleto> listarPorStatusComLimite(StatusBoleto status, int limite);
    long contarPorStatus(StatusBoleto status);
    List<Boleto> listarPendentesVencidos();
}
