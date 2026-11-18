package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.AulaDAO;
import br.edu.ifsudestemg.agendamento.model.AulaOficina;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de {@link AulaOficina}.
 */
public class AulaDAOJDBC implements AulaDAO {

    @Override
    public void inserir(AulaOficina aula) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (INSERT INTO aulas_oficinas ...)
    }

    @Override
    public void atualizar(AulaOficina aula) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (UPDATE aulas_oficinas SET ...)
    }

    @Override
    public void deletarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (DELETE FROM aulas_oficinas WHERE id = ?)
    }

    @Override
    public Optional<AulaOficina> buscarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM aulas_oficinas WHERE id = ?)
        return Optional.empty();
    }

    @Override
    public List<AulaOficina> listarTodas() {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM aulas_oficinas)
        return Collections.emptyList();
    }

    @Override
    public List<AulaOficina> listarPorInstrutor(Long instrutorId) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM aulas_oficinas WHERE instrutor_id = ?)
        return Collections.emptyList();
    }
}
