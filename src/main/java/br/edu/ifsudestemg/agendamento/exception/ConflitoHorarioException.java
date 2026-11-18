package br.edu.ifsudestemg.agendamento.exception;

/**
 * Exceção personalizada lançada quando há choque de horário na reserva de um espaço
 * ou na inscrição de um aluno/instrutor.
 */
public class ConflitoHorarioException extends Exception {

    public ConflitoHorarioException(String mensagem) {
        super(mensagem);
    }

    public ConflitoHorarioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
