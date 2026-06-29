package br.com.banco.web.dto.response;

import br.com.banco.domain.model.enums.StatusBoleto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BoletoResponse(
    Long id,
    Long contaId,
    String codigoBarras,
    BigDecimal valor,
    LocalDate vencimento,
    String beneficiario,
    StatusBoleto status,
    LocalDateTime criadoEm,
    LocalDateTime processadoEm,
    String mensagemErro
) {}
