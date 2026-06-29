package br.com.banco.web.mapper;

import br.com.banco.domain.model.Boleto;
import br.com.banco.web.dto.response.BoletoResponse;
import org.springframework.stereotype.Component;

@Component
public class BoletoWebMapper {

    public BoletoResponse toResponse(Boleto boleto) {
        return new BoletoResponse(
            boleto.getId(),
            boleto.getContaId(),
            boleto.getCodigoBarras(),
            boleto.getValor(),
            boleto.getVencimento(),
            boleto.getBeneficiario(),
            boleto.getStatus(),
            boleto.getCriadoEm(),
            boleto.getProcessadoEm(),
            boleto.getMensagemErro()
        );
    }
}
