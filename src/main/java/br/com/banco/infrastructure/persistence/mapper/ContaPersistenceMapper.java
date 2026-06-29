package br.com.banco.infrastructure.persistence.mapper;

import br.com.banco.domain.model.Conta;
import br.com.banco.infrastructure.persistence.entity.ContaJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ContaPersistenceMapper {

    public Conta toDomain(ContaJpaEntity entity) {
        Conta conta = new Conta();
        conta.setId(entity.getId());
        conta.setTitular(entity.getTitular());
        conta.setNumeroConta(entity.getNumeroConta());
        conta.setAgencia(entity.getAgencia());
        conta.setSaldo(entity.getSaldo());
        conta.setTipo(entity.getTipo());
        conta.setAtiva(entity.isAtiva());
        conta.setCriadaEm(entity.getCriadaEm());
        conta.setAtualizadaEm(entity.getAtualizadaEm());
        return conta;
    }

    public ContaJpaEntity toEntity(Conta conta) {
        ContaJpaEntity entity = new ContaJpaEntity();
        entity.setId(conta.getId());
        entity.setTitular(conta.getTitular());
        entity.setNumeroConta(conta.getNumeroConta());
        entity.setAgencia(conta.getAgencia());
        entity.setSaldo(conta.getSaldo());
        entity.setTipo(conta.getTipo());
        entity.setAtiva(conta.isAtiva());
        entity.setCriadaEm(conta.getCriadaEm());
        entity.setAtualizadaEm(conta.getAtualizadaEm());
        return entity;
    }
}
