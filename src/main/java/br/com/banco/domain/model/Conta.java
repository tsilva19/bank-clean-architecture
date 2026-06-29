package br.com.banco.domain.model;

import br.com.banco.domain.exception.SaldoInsuficienteException;
import br.com.banco.domain.model.enums.TipoConta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Conta {

    private Long id;
    private String titular;
    private String numeroConta;
    private String agencia;
    private BigDecimal saldo;
    private TipoConta tipo;
    private boolean ativa;
    private LocalDateTime criadaEm;
    private LocalDateTime atualizadaEm;

    public Conta() {}

    public Conta(String titular, String numeroConta, String agencia, TipoConta tipo) {
        this.titular = titular;
        this.numeroConta = numeroConta;
        this.agencia = agencia;
        this.tipo = tipo;
        this.saldo = BigDecimal.ZERO;
        this.ativa = true;
        this.criadaEm = LocalDateTime.now();
        this.atualizadaEm = LocalDateTime.now();
    }

    public void creditar(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor de crédito deve ser positivo");
        }
        this.saldo = this.saldo.add(valor);
        this.atualizadaEm = LocalDateTime.now();
    }

    public void debitar(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor de débito deve ser positivo");
        }
        if (this.saldo.compareTo(valor) < 0) {
            throw new SaldoInsuficienteException(
                "Saldo insuficiente. Saldo: " + this.saldo + ", Débito: " + valor);
        }
        this.saldo = this.saldo.subtract(valor);
        this.atualizadaEm = LocalDateTime.now();
    }

    public void desativar() {
        this.ativa = false;
        this.atualizadaEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitular() { return titular; }
    public void setTitular(String titular) { this.titular = titular; }

    public String getNumeroConta() { return numeroConta; }
    public void setNumeroConta(String numeroConta) { this.numeroConta = numeroConta; }

    public String getAgencia() { return agencia; }
    public void setAgencia(String agencia) { this.agencia = agencia; }

    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }

    public TipoConta getTipo() { return tipo; }
    public void setTipo(TipoConta tipo) { this.tipo = tipo; }

    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }

    public LocalDateTime getAtualizadaEm() { return atualizadaEm; }
    public void setAtualizadaEm(LocalDateTime atualizadaEm) { this.atualizadaEm = atualizadaEm; }
}
