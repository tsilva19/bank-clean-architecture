package br.com.banco.domain.port.out;

import br.com.banco.domain.model.Conta;

import java.util.List;
import java.util.Optional;

public interface ContaRepositoryPort {
    Conta salvar(Conta conta);
    Optional<Conta> buscarPorId(Long id);
    List<Conta> listarTodas();
    long contarAtivas();
}
