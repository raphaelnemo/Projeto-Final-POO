package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.UsuarioDAO;
import br.edu.ifsudestemg.agendamento.model.Usuario;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC do repositório de {@link Usuario}.
 */
public class UsuarioDAOJDBC implements UsuarioDAO {

    @Override
    public void inserir(Usuario usuario) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (INSERT INTO usuarios ...)
    }

    @Override
    public void atualizar(Usuario usuario) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (UPDATE usuarios SET ...)
    }

    @Override
    public void deletarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (DELETE FROM usuarios WHERE id = ?)
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM usuarios WHERE id = ?)
        return Optional.empty();
    }

    @Override
    public Optional<Usuario> buscarPorEmailESenha(String email, String senha) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM usuarios WHERE email = ? AND senha = ?)
        return Optional.empty();
    }

    @Override
    public List<Usuario> listarTodos() {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM usuarios)
        return Collections.emptyList();
    }
}
