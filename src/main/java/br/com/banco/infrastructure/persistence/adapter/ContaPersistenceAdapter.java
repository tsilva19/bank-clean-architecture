package br.com.banco.infrastructure.persistence.adapter;

import br.com.banco.domain.model.Conta;
import br.com.banco.domain.port.out.ContaRepositoryPort;
import br.com.banco.infrastructure.persistence.mapper.ContaPersistenceMapper;
import br.com.banco.infrastructure.persistence.repository.ContaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ContaPersistenceAdapter implements ContaRepositoryPort {

    private final ContaJpaRepository repository;
    private final ContaPersistenceMapper mapper;

    public ContaPersistenceAdapter(ContaJpaRepository repository, ContaPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Conta salvar(Conta conta) {
        var entity = mapper.toEntity(conta);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Conta> buscarPorId(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Conta> listarTodas() {
        return repository.findAllOrderByCriadaEmDesc()
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public long contarAtivas() {
        return repository.countAtivas();
    }
}
