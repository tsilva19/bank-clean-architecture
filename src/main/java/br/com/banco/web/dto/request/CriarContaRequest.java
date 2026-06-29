package br.com.banco.web.dto.request;

import br.com.banco.domain.model.enums.TipoConta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarContaRequest(
    @NotBlank @Size(max = 100) String titular,
    @NotBlank @Size(max = 20)  String numeroConta,
    @NotBlank @Size(max = 10)  String agencia,
    @NotNull                   TipoConta tipo
) {}
