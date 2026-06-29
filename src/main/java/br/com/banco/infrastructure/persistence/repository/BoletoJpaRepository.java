package br.com.banco.infrastructure.persistence.repository;

import br.com.banco.domain.model.enums.StatusBoleto;
import br.com.banco.infrastructure.persistence.entity.BoletoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BoletoJpaRepository extends JpaRepository<BoletoJpaEntity, Long> {

    @Query("SELECT b FROM BoletoJpaEntity b WHERE b.contaId = :contaId ORDER BY b.criadoEm DESC")
    List<BoletoJpaEntity> findByContaIdOrderByCriadoEmDesc(@Param("contaId") Long contaId);

    List<BoletoJpaEntity> findByStatus(StatusBoleto status);

    @Query("SELECT b FROM BoletoJpaEntity b WHERE b.status = :status ORDER BY b.criadoEm ASC")
    List<BoletoJpaEntity> findByStatusWithLimit(@Param("status") StatusBoleto status,
                                                 org.springframework.data.domain.Pageable pageable);

    long countByStatus(StatusBoleto status);

    @Query("SELECT b FROM BoletoJpaEntity b WHERE b.status = 'PENDENTE' AND b.vencimento < :hoje")
    List<BoletoJpaEntity> findPendentesVencidos(@Param("hoje") LocalDate hoje);
}
