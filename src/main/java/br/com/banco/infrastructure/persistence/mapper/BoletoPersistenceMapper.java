package br.com.banco.infrastructure.persistence.mapper;

import br.com.banco.domain.model.Boleto;
import br.com.banco.infrastructure.persistence.entity.BoletoJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class BoletoPersistenceMapper {

    public Boleto toDomain(BoletoJpaEntity entity) {
        Boleto boleto = new Boleto();
        boleto.setId(entity.getId());
        boleto.setContaId(entity.getContaId());
        boleto.setCodigoBarras(entity.getCodigoBarras());
        boleto.setValor(entity.getValor());
        boleto.setVencimento(entity.getVencimento());
        boleto.setBeneficiario(entity.getBeneficiario());
        boleto.setStatus(entity.getStatus());
        boleto.setCriadoEm(entity.getCriadoEm());
        boleto.setProcessadoEm(entity.getProcessadoEm());
        boleto.setMensagemErro(entity.getMensagemErro());
        return boleto;
    }

    public BoletoJpaEntity toEntity(Boleto boleto) {
        BoletoJpaEntity entity = new BoletoJpaEntity();
        entity.setId(boleto.getId());
        entity.setContaId(boleto.getContaId());
        entity.setCodigoBarras(boleto.getCodigoBarras());
        entity.setValor(boleto.getValor());
        entity.setVencimento(boleto.getVencimento());
        entity.setBeneficiario(boleto.getBeneficiario());
        entity.setStatus(boleto.getStatus());
        entity.setCriadoEm(boleto.getCriadoEm());
        entity.setProcessadoEm(boleto.getProcessadoEm());
        entity.setMensagemErro(boleto.getMensagemErro());
        return entity;
    }
}
