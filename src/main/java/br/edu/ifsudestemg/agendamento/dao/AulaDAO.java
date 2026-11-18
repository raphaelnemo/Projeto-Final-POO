package br.edu.ifsudestemg.agendamento.dao;

import br.edu.ifsudestemg.agendamento.model.AulaOficina;

import java.util.List;
import java.util.Optional;

/**
 * Interface de acesso a dados para a entidade {@link AulaOficina} (Inversão de Dependência).
 */
public interface AulaDAO {

    void inserir(AulaOficina aula);

    void atualizar(AulaOficina aula);

    void deletarPorId(Long id);

    Optional<AulaOficina> buscarPorId(Long id);

    List<AulaOficina> listarTodas();

    List<AulaOficina> listarPorInstrutor(Long instrutorId);
}
