package br.edu.ifsudestemg.agendamento.exception;

/**
 * Exceção personalizada para erros de validação de regras de negócio e campos obrigatórios.
 */
public class ValidacaoException extends Exception {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }

    public ValidacaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
