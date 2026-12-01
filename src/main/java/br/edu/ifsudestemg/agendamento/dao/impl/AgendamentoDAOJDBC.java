package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.*;
import br.edu.ifsudestemg.agendamento.exception.*;
import br.edu.ifsudestemg.agendamento.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import static br.edu.ifsudestemg.agendamento.dao.impl.JdbcSupport.*;

public class AgendamentoDAOJDBC implements AgendamentoDAO {
    private final AulaDAO aulas;
    private final UsuarioDAO usuarios;
    public AgendamentoDAOJDBC() { this(new AulaDAOJDBC(), new UsuarioDAOJDBC()); }
    public AgendamentoDAOJDBC(AulaDAO aulas, UsuarioDAO usuarios) {
        this.aulas = Objects.requireNonNull(aulas);
        this.usuarios = Objects.requireNonNull(usuarios);
    }

    @Override
    public void inserir(Agendamento obj) {
        String sql = "INSERT INTO agendamentos (data_solicitacao,status,valor_pago,observacoes,aula_id,aluno_id) VALUES (?,?,?,?,?,?)";
        obj.setId(transacao(c -> {
            validar(c, obj, false);
            return JdbcSupport.inserir(c, sql, stmt -> preencher(stmt, obj));
        }));
    }

    @Override
    public void atualizar(Agendamento obj) {
        String sql = "UPDATE agendamentos SET data_solicitacao=?,status=?,valor_pago=?,observacoes=?,aula_id=?,aluno_id=? WHERE id=?";
        transacao(c -> {
            validar(c, obj, true);
            alterar(c, sql, stmt -> {
                preencher(stmt, obj);
                stmt.setLong(7, id(obj.getId()));
            });
            return null;
        });
    }

    private void validar(Connection c, Agendamento obj, boolean atualizacao) throws SQLException {
        validarInscricao(c, obj, atualizacao);
    }

    private void preencher(PreparedStatement stmt, Agendamento obj) throws SQLException {
        stmt.setTimestamp(1, Timestamp.valueOf(obj.getDataSolicitacao()));
        stmt.setString(2, obj.getStatus().name());
        stmt.setBigDecimal(3, obj.getValorPago());
        stmt.setString(4, obj.getObservacoes());
        stmt.setLong(5, id(obj.getAulaOficina().getId()));
        stmt.setLong(6, id(obj.getAluno().getId()));
    }

    private Agendamento mapear(ResultSet rs) throws SQLException, ValidacaoException, CapacidadeExcedidaException {
        AulaOficina aula = aulas.buscarPorId(rs.getLong("aula_id"))
                .orElseThrow(() -> new DAOException("Aula não encontrada."));
        Usuario usuario = usuarios.buscarPorId(rs.getLong("aluno_id"))
                .orElseThrow(() -> new DAOException("Aluno não encontrado."));
        if (!(usuario instanceof Aluno aluno)) throw new DAOException("Perfil de aluno inválido.");
        return new Agendamento(rs.getLong("id"), rs.getTimestamp("data_solicitacao").toLocalDateTime(),
                StatusAgendamento.valueOf(rs.getString("status")), rs.getBigDecimal("valor_pago"),
                rs.getString("observacoes"), aula, aluno);
    }

    @Override
    public void deletarPorId(Long registroId) {
        transacao(c -> {
            alterar(c, "DELETE FROM agendamentos WHERE id=?", stmt -> stmt.setLong(1, id(registroId)));
            return null;
        });
    }

    @Override
    public Optional<Agendamento> buscarPorId(Long registroId) {
        return buscar("SELECT * FROM agendamentos WHERE id=?", stmt -> stmt.setLong(1, id(registroId)), this::mapear);
    }

    @Override
    public List<Agendamento> listarTodos() {
        return listar("SELECT * FROM agendamentos ORDER BY id", stmt -> {}, this::mapear);
    }

    @Override
    public List<Agendamento> listarPorAluno(Long filtroId) {
        return listar("SELECT * FROM agendamentos WHERE aluno_id=? ORDER BY id", stmt -> stmt.setLong(1, id(filtroId)), this::mapear);
    }

    @Override
    public List<Agendamento> listarPorAula(Long filtroId) {
        return listar("SELECT * FROM agendamentos WHERE aula_id=? ORDER BY id", stmt -> stmt.setLong(1, id(filtroId)), this::mapear);
    }

    private void validarInscricao(Connection c, Agendamento obj, boolean atualizacao) throws SQLException {
        verificarPerfil(c, obj.getAluno().getId(), "ALUNO");
        long aulaId = id(obj.getAulaOficina().getId());
        long alunoId = id(obj.getAluno().getId());
        long atualId = atualizacao ? id(obj.getId()) : 0L;
        int vagas;
        Timestamp inicio;
        Timestamp fim;
        try (PreparedStatement stmt = c.prepareStatement("SELECT vagas_totais,data_hora_inicio,data_hora_fim FROM aulas_oficinas WHERE id=? FOR UPDATE")) {
            stmt.setLong(1, aulaId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) throw new DAOException("Aula não encontrada.");
                vagas = rs.getInt("vagas_totais");
                inicio = rs.getTimestamp("data_hora_inicio");
                fim = rs.getTimestamp("data_hora_fim");
            }
        }
        try (PreparedStatement stmt = c.prepareStatement("SELECT id FROM agendamentos WHERE aula_id=? AND aluno_id=? AND id<>?")) {
            stmt.setLong(1, aulaId);
            stmt.setLong(2, alunoId);
            stmt.setLong(3, atualId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) throw new DAOException("Aluno já possui inscrição nesta aula.");
            }
        }
        if (obj.getStatus() == StatusAgendamento.CANCELADO) return;
        try (PreparedStatement stmt = c.prepareStatement("SELECT COUNT(*) FROM agendamentos WHERE aula_id=? AND status<>'CANCELADO' AND id<>?")) {
            stmt.setLong(1, aulaId);
            stmt.setLong(2, atualId);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                if (rs.getInt(1) >= vagas) throw new DAOException("Não há vagas disponíveis.", new CapacidadeExcedidaException("Aula lotada."));
            }
        }
        String sql = "SELECT g.id FROM agendamentos g JOIN aulas_oficinas a ON a.id=g.aula_id WHERE g.aluno_id=? AND g.status<>'CANCELADO' AND g.id<>? AND a.data_hora_inicio<? AND a.data_hora_fim>?";
        try (PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setLong(1, alunoId);
            stmt.setLong(2, atualId);
            stmt.setTimestamp(3, fim);
            stmt.setTimestamp(4, inicio);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) throw new DAOException("Aluno possui outra inscrição no horário.", new ConflitoHorarioException("Horários sobrepostos."));
            }
        }
    }
}
