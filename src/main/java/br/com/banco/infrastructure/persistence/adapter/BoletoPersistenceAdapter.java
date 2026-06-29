package br.com.banco.infrastructure.persistence.adapter;

import br.com.banco.domain.model.Boleto;
import br.com.banco.domain.model.enums.StatusBoleto;
import br.com.banco.domain.port.out.BoletoRepositoryPort;
import br.com.banco.infrastructure.persistence.mapper.BoletoPersistenceMapper;
import br.com.banco.infrastructure.persistence.repository.BoletoJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class BoletoPersistenceAdapter implements BoletoRepositoryPort {

    private final BoletoJpaRepository repository;
    private final BoletoPersistenceMapper mapper;

    public BoletoPersistenceAdapter(BoletoJpaRepository repository, BoletoPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Boleto salvar(Boleto boleto) {
        var entity = mapper.toEntity(boleto);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Boleto> buscarPorId(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Boleto> listarPorConta(Long contaId) {
        return repository.findByContaIdOrderByCriadoEmDesc(contaId)
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public List<Boleto> listarPorStatus(StatusBoleto status) {
        return repository.findByStatus(status)
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public List<Boleto> listarPorStatusComLimite(StatusBoleto status, int limite) {
        return repository.findByStatusWithLimit(status, PageRequest.of(0, limite))
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    public long contarPorStatus(StatusBoleto status) {
        return repository.countByStatus(status);
    }

    @Override
    public List<Boleto> listarPendentesVencidos() {
        return repository.findPendentesVencidos(LocalDate.now())
            .stream()
            .map(mapper::toDomain)
            .toList();
    }
}
