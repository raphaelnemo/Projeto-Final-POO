package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.AulaDAO;
import br.edu.ifsudestemg.agendamento.model.AulaOficina;
import br.edu.ifsudestemg.agendamento.model.ModalidadeAula;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
        // TODO: Beatriz - Implementar SQL via PreparedStatement populando um ArrayList<AulaOficina>
        return new ArrayList<>();
    }

    @Override
    public List<AulaOficina> listarPorInstrutor(Long instrutorId) {
        // TODO: Beatriz - Implementar SQL via PreparedStatement (SELECT * FROM aulas_oficinas WHERE instrutor_id = ?)
        return new ArrayList<>();
    }

    @Override
    public List<AulaOficina> filtrarPorModalidade(ModalidadeAula modalidade) {
        // TODO: Beatriz - Exemplo de manipulação de coleções (ArrayList + Streams) exigido no edital
        return listarTodas().stream()
                .filter(a -> a.getModalidade() == modalidade)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public List<AulaOficina> filtrarDisponiveisNoHorario(LocalDateTime inicio, LocalDateTime fim) {
        // TODO: Beatriz - Filtrar horários disponíveis usando ArrayList/Streams
        return listarTodas().stream()
                .filter(a -> a.verificarDisponibilidade(inicio, fim))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public Map<ModalidadeAula, List<AulaOficina>> agruparPorModalidade() {
        // TODO: Beatriz - Relatório/agrupamento em memória por categoria usando Map e Streams
        return listarTodas().stream()
                .collect(Collectors.groupingBy(AulaOficina::getModalidade));
    }
}
