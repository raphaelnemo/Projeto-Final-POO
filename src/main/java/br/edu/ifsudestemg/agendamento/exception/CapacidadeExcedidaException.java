package br.edu.ifsudestemg.agendamento.exception;

/**
 * Exceção personalizada lançada quando o número de vagas de uma aula/oficina
 * ou a capacidade máxima do espaço físico é ultrapassada.
 */
public class CapacidadeExcedidaException extends Exception {

    public CapacidadeExcedidaException(String mensagem) {
        super(mensagem);
    }

    public CapacidadeExcedidaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
