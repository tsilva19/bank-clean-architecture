package br.com.banco.domain.model;

import br.com.banco.domain.model.enums.StatusBoleto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Boleto {

    private Long id;
    private Long contaId;
    private String codigoBarras;
    private BigDecimal valor;
    private LocalDate vencimento;
    private String beneficiario;
    private StatusBoleto status;
    private LocalDateTime criadoEm;
    private LocalDateTime processadoEm;
    private String mensagemErro;

    public Boleto() {}

    public Boleto(Long contaId, String codigoBarras, BigDecimal valor,
                  LocalDate vencimento, String beneficiario) {
        this.contaId = contaId;
        this.codigoBarras = codigoBarras;
        this.valor = valor;
        this.vencimento = vencimento;
        this.beneficiario = beneficiario;
        this.status = StatusBoleto.PENDENTE;
        this.criadoEm = LocalDateTime.now();
    }

    public boolean isVencido() {
        return this.vencimento.isBefore(LocalDate.now());
    }

    public boolean isPendente() {
        return this.status == StatusBoleto.PENDENTE;
    }

    public void marcarComoProcessando() {
        this.status = StatusBoleto.PROCESSANDO;
    }

    public void marcarComoPago() {
        this.status = StatusBoleto.PAGO;
        this.processadoEm = LocalDateTime.now();
        this.mensagemErro = null;
    }

    public void marcarComoVencido() {
        this.status = StatusBoleto.VENCIDO;
        this.mensagemErro = "Vencido em " + this.vencimento;
    }

    public void marcarComoErro(String mensagem) {
        this.status = StatusBoleto.ERRO;
        this.mensagemErro = mensagem;
    }

    public void resetarParaPendente() {
        this.status = StatusBoleto.PENDENTE;
        this.mensagemErro = null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getContaId() { return contaId; }
    public void setContaId(Long contaId) { this.contaId = contaId; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public LocalDate getVencimento() { return vencimento; }
    public void setVencimento(LocalDate vencimento) { this.vencimento = vencimento; }

    public String getBeneficiario() { return beneficiario; }
    public void setBeneficiario(String beneficiario) { this.beneficiario = beneficiario; }

    public StatusBoleto getStatus() { return status; }
    public void setStatus(StatusBoleto status) { this.status = status; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public LocalDateTime getProcessadoEm() { return processadoEm; }
    public void setProcessadoEm(LocalDateTime processadoEm) { this.processadoEm = processadoEm; }

    public String getMensagemErro() { return mensagemErro; }
    public void setMensagemErro(String mensagemErro) { this.mensagemErro = mensagemErro; }
}
