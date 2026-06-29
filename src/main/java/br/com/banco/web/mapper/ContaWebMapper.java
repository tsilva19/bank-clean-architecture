package br.com.banco.web.mapper;

import br.com.banco.domain.model.Conta;
import br.com.banco.web.dto.response.ContaResponse;
import org.springframework.stereotype.Component;

@Component
public class ContaWebMapper {

    public ContaResponse toResponse(Conta conta) {
        return new ContaResponse(
            conta.getId(),
            conta.getTitular(),
            conta.getNumeroConta(),
            conta.getAgencia(),
            conta.getSaldo(),
            conta.getTipo(),
            conta.isAtiva(),
            conta.getCriadaEm(),
            conta.getAtualizadaEm()
        );
    }
}
