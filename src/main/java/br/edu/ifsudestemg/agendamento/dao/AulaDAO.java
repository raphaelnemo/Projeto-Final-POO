package br.edu.ifsudestemg.agendamento.dao;

import br.edu.ifsudestemg.agendamento.model.AulaOficina;
import br.edu.ifsudestemg.agendamento.model.ModalidadeAula;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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

    List<AulaOficina> filtrarPorModalidade(ModalidadeAula modalidade);

    List<AulaOficina> filtrarDisponiveisNoHorario(LocalDateTime inicio, LocalDateTime fim);

    Map<ModalidadeAula, List<AulaOficina>> agruparPorModalidade();
}
