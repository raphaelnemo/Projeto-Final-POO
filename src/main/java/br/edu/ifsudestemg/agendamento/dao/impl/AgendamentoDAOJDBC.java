package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.AgendamentoDAO;
import br.edu.ifsudestemg.agendamento.model.Agendamento;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de {@link Agendamento}.
 */
public class AgendamentoDAOJDBC implements AgendamentoDAO {

    @Override
    public void inserir(Agendamento agendamento) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (INSERT INTO agendamentos ...)
    }

    @Override
    public void atualizar(Agendamento agendamento) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (UPDATE agendamentos SET ...)
    }

    @Override
    public void deletarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (DELETE FROM agendamentos WHERE id = ?)
    }

    @Override
    public Optional<Agendamento> buscarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM agendamentos WHERE id = ?)
        return Optional.empty();
    }

    @Override
    public List<Agendamento> listarTodos() {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM agendamentos)
        return Collections.emptyList();
    }

    @Override
    public List<Agendamento> listarPorAluno(Long alunoId) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM agendamentos WHERE aluno_id = ?)
        return Collections.emptyList();
    }

    @Override
    public List<Agendamento> listarPorAula(Long aulaId) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM agendamentos WHERE aula_id = ?)
        return Collections.emptyList();
    }
}
