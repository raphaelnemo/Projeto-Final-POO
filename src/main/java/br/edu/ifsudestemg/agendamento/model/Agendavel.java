package br.edu.ifsudestemg.agendamento.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Interface que define o contrato para entidades agendáveis no sistema.
 */
public interface Agendavel {

    /**
     * Verifica se o item agendável possui disponibilidade de vagas e de horário no intervalo informado.
     *
     * @param inicio Data e hora de início desejada
     * @param fim    Data e hora de término desejada
     * @return {@code true} se estiver disponível, {@code false} caso contrário
     */
    boolean verificarDisponibilidade(LocalDateTime inicio, LocalDateTime fim);

    /**
     * Calcula o valor total associado ao agendamento ou realização do evento.
     *
     * @return Valor total calculado em {@link BigDecimal}
     */
    BigDecimal calcularValorTotal();
}
