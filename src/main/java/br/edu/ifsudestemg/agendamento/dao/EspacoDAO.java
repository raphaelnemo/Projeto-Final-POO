package br.edu.ifsudestemg.agendamento.dao;

import br.edu.ifsudestemg.agendamento.model.Espaco;

import java.util.List;
import java.util.Optional;

/**
 * Interface de acesso a dados para a entidade {@link Espaco} (Inversão de Dependência).
 */
public interface EspacoDAO {

    void inserir(Espaco espaco);

    void atualizar(Espaco espaco);

    void deletarPorId(Long id);

    Optional<Espaco> buscarPorId(Long id);

    List<Espaco> listarTodos();

    List<Espaco> listarPorProprietario(Long proprietarioId);
}
