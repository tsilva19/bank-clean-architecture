package br.com.banco.domain.exception;

public class BoletoNaoEncontradoException extends RuntimeException {
    public BoletoNaoEncontradoException(Long id) {
        super("Boleto não encontrado: " + id);
    }
}
