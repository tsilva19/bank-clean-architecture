package br.com.banco.web.dto.response;

import br.com.banco.domain.model.enums.TipoConta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ContaResponse(
    Long id,
    String titular,
    String numeroConta,
    String agencia,
    BigDecimal saldo,
    TipoConta tipo,
    boolean ativa,
    LocalDateTime criadaEm,
    LocalDateTime atualizadaEm
) {}
