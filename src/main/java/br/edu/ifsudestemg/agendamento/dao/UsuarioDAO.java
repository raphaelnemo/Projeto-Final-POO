package br.edu.ifsudestemg.agendamento.dao;

import br.edu.ifsudestemg.agendamento.model.Usuario;

import java.util.List;
import java.util.Optional;

/**
 * Interface de acesso a dados para a hierarquia de {@link Usuario} (Inversão de Dependência).
 */
public interface UsuarioDAO {

    void inserir(Usuario usuario);

    void atualizar(Usuario usuario);

    void deletarPorId(Long id);

    Optional<Usuario> buscarPorId(Long id);

    Optional<Usuario> buscarPorEmailESenha(String email, String senha);

    List<Usuario> listarTodos();
}
