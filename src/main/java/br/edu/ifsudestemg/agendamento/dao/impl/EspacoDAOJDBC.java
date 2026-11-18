package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.EspacoDAO;
import br.edu.ifsudestemg.agendamento.model.Espaco;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de {@link Espaco}.
 */
public class EspacoDAOJDBC implements EspacoDAO {

    @Override
    public void inserir(Espaco espaco) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (INSERT INTO espacos ...)
    }

    @Override
    public void atualizar(Espaco espaco) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (UPDATE espacos SET ...)
    }

    @Override
    public void deletarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (DELETE FROM espacos WHERE id = ?)
    }

    @Override
    public Optional<Espaco> buscarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM espacos WHERE id = ?)
        return Optional.empty();
    }

    @Override
    public List<Espaco> listarTodos() {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM espacos)
        return Collections.emptyList();
    }

    @Override
    public List<Espaco> listarPorProprietario(Long proprietarioId) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM espacos WHERE proprietario_id = ?)
        return Collections.emptyList();
    }
}
