package br.com.banco.web.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmitirBoletoRequest(
    @NotNull @DecimalMin("0.01") BigDecimal valor,
    @NotNull @FutureOrPresent    LocalDate vencimento,
    @NotBlank                    String beneficiario
) {}
