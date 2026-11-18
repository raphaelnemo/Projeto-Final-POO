package br.edu.ifsudestemg.agendamento.dao;

import br.edu.ifsudestemg.agendamento.model.Agendamento;

import java.util.List;
import java.util.Optional;

/**
 * Interface de acesso a dados para a entidade {@link Agendamento} (Inversão de Dependência).
 */
public interface AgendamentoDAO {

    void inserir(Agendamento agendamento);

    void atualizar(Agendamento agendamento);

    void deletarPorId(Long id);

    Optional<Agendamento> buscarPorId(Long id);

    List<Agendamento> listarTodos();

    List<Agendamento> listarPorAluno(Long alunoId);

    List<Agendamento> listarPorAula(Long aulaId);
}
