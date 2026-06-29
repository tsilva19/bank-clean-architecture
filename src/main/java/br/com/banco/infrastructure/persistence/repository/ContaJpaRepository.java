package br.com.banco.infrastructure.persistence.repository;

import br.com.banco.infrastructure.persistence.entity.ContaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ContaJpaRepository extends JpaRepository<ContaJpaEntity, Long> {

    @Query("SELECT c FROM ContaJpaEntity c ORDER BY c.criadaEm DESC")
    List<ContaJpaEntity> findAllOrderByCriadaEmDesc();

    @Query("SELECT COUNT(c) FROM ContaJpaEntity c WHERE c.ativa = true")
    long countAtivas();
}
