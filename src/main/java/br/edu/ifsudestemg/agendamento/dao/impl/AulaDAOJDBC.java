package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.*;
import br.edu.ifsudestemg.agendamento.exception.*;
import br.edu.ifsudestemg.agendamento.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import static br.edu.ifsudestemg.agendamento.dao.impl.JdbcSupport.*;

public class AulaDAOJDBC implements AulaDAO {
    private final EspacoDAO espacos;
    private final UsuarioDAO usuarios;
    public AulaDAOJDBC() { this(new EspacoDAOJDBC(), new UsuarioDAOJDBC()); }
    public AulaDAOJDBC(EspacoDAO espacos, UsuarioDAO usuarios) {
        this.espacos = Objects.requireNonNull(espacos);
        this.usuarios = Objects.requireNonNull(usuarios);
    }

    @Override
    public void inserir(AulaOficina obj) {
        String sql = "INSERT INTO aulas_oficinas (titulo,descricao,modalidade,data_hora_inicio,data_hora_fim,vagas_totais,valor_inscricao,espaco_id,instrutor_id) VALUES (?,?,?,?,?,?,?,?,?)";
        obj.setId(transacao(c -> {
            validar(c, obj, false);
            return JdbcSupport.inserir(c, sql, stmt -> preencher(stmt, obj));
        }));
    }

    @Override
    public void atualizar(AulaOficina obj) {
        String sql = "UPDATE aulas_oficinas SET titulo=?,descricao=?,modalidade=?,data_hora_inicio=?,data_hora_fim=?,vagas_totais=?,valor_inscricao=?,espaco_id=?,instrutor_id=? WHERE id=?";
        transacao(c -> {
            validar(c, obj, true);
            alterar(c, sql, stmt -> {
                preencher(stmt, obj);
                stmt.setLong(10, id(obj.getId()));
            });
            return null;
        });
    }

    private void validar(Connection c, AulaOficina obj, boolean atualizacao) throws SQLException {
        validarAula(c, obj, atualizacao);
    }

    private void preencher(PreparedStatement stmt, AulaOficina obj) throws SQLException {
        stmt.setString(1, obj.getTitulo());
        stmt.setString(2, obj.getDescricao());
        stmt.setString(3, obj.getModalidade().name());
        stmt.setTimestamp(4, Timestamp.valueOf(obj.getDataHoraInicio()));
        stmt.setTimestamp(5, Timestamp.valueOf(obj.getDataHoraFim()));
        stmt.setInt(6, obj.getVagasTotais());
        stmt.setBigDecimal(7, obj.getValorInscricao());
        stmt.setLong(8, id(obj.getEspaco().getId()));
        stmt.setLong(9, id(obj.getInstrutor().getId()));
    }

    private AulaOficina mapear(ResultSet rs) throws SQLException, ValidacaoException, CapacidadeExcedidaException {
        Espaco espaco = espacos.buscarPorId(rs.getLong("espaco_id"))
                .orElseThrow(() -> new DAOException("Espaço não encontrado."));
        Usuario usuario = usuarios.buscarPorId(rs.getLong("instrutor_id"))
                .orElseThrow(() -> new DAOException("Instrutor não encontrado."));
        if (!(usuario instanceof Instrutor instrutor)) throw new DAOException("Perfil de instrutor inválido.");
        return new AulaOficina(rs.getLong("id"), rs.getString("titulo"), rs.getString("descricao"),
                ModalidadeAula.valueOf(rs.getString("modalidade")), rs.getTimestamp("data_hora_inicio").toLocalDateTime(),
                rs.getTimestamp("data_hora_fim").toLocalDateTime(), rs.getInt("vagas_totais"),
                rs.getBigDecimal("valor_inscricao"), espaco, instrutor);
    }

    @Override
    public void deletarPorId(Long registroId) {
        transacao(c -> {
            alterar(c, "DELETE FROM aulas_oficinas WHERE id=?", stmt -> stmt.setLong(1, id(registroId)));
            return null;
        });
    }

    @Override
    public Optional<AulaOficina> buscarPorId(Long registroId) {
        return buscar("SELECT * FROM aulas_oficinas WHERE id=?", stmt -> stmt.setLong(1, id(registroId)), this::mapear);
    }

    @Override
    public List<AulaOficina> listarTodas() {
        return listar("SELECT * FROM aulas_oficinas ORDER BY id", stmt -> {}, this::mapear);
    }

    @Override
    public List<AulaOficina> listarPorInstrutor(Long filtroId) {
        return listar("SELECT * FROM aulas_oficinas WHERE instrutor_id=? ORDER BY id", stmt -> stmt.setLong(1, id(filtroId)), this::mapear);
    }

    private void validarAula(Connection c, AulaOficina obj, boolean atualizacao) throws SQLException {
        verificarPerfil(c, obj.getInstrutor().getId(), "INSTRUTOR");
        if (obj.getDataHoraInicio() == null || obj.getDataHoraFim() == null
                || !obj.getDataHoraInicio().isBefore(obj.getDataHoraFim()) || obj.getVagasTotais() <= 0) {
            throw new DAOException("Horário ou quantidade de vagas inválidos.");
        }
        try (PreparedStatement stmt = c.prepareStatement("SELECT capacidade_maxima, ativo FROM espacos WHERE id=? FOR UPDATE")) {
            stmt.setLong(1, id(obj.getEspaco().getId()));
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("ativo")) throw new DAOException("Espaço indisponível.");
                if (obj.getVagasTotais() > rs.getInt("capacidade_maxima"))
                    throw new DAOException("Vagas excedem a capacidade do espaço.", new CapacidadeExcedidaException("Capacidade excedida."));
            }
        }
        String sql = "SELECT id FROM aulas_oficinas WHERE (espaco_id=? OR instrutor_id=?) AND data_hora_inicio < ? AND data_hora_fim > ? AND id <> ?";
        try (PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setLong(1, id(obj.getEspaco().getId()));
            stmt.setLong(2, id(obj.getInstrutor().getId()));
            stmt.setTimestamp(3, Timestamp.valueOf(obj.getDataHoraFim()));
            stmt.setTimestamp(4, Timestamp.valueOf(obj.getDataHoraInicio()));
            stmt.setLong(5, atualizacao ? id(obj.getId()) : 0L);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) throw new DAOException("Conflito de horário do espaço ou instrutor.", new ConflitoHorarioException("Horários sobrepostos."));
            }
        }
        if (atualizacao) {
            try (PreparedStatement stmt = c.prepareStatement("SELECT id FROM aulas_oficinas WHERE id=? FOR UPDATE")) {
                stmt.setLong(1, id(obj.getId()));
                try (ResultSet rs = stmt.executeQuery()) { if (!rs.next()) throw new DAOException("Aula não encontrada."); }
            }
            try (PreparedStatement stmt = c.prepareStatement("SELECT COUNT(*) FROM agendamentos WHERE aula_id=? AND status <> 'CANCELADO'")) {
                stmt.setLong(1, id(obj.getId()));
                try (ResultSet rs = stmt.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > obj.getVagasTotais()) throw new DAOException("Aula já possui mais inscrições do que as novas vagas.");
                }
            }
        }
    }

    @Override
    public List<AulaOficina> filtrarPorModalidade(ModalidadeAula modalidade) {
        return listarTodas().stream().filter(a -> a.getModalidade() == modalidade)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    @Override
    public List<AulaOficina> filtrarDisponiveisNoHorario(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)) return new ArrayList<>();
        Set<Long> disponiveis = new HashSet<>(listar("SELECT a.id FROM aulas_oficinas a JOIN espacos e ON e.id=a.espaco_id WHERE e.ativo=TRUE AND a.vagas_totais > (SELECT COUNT(*) FROM agendamentos g WHERE g.aula_id=a.id AND g.status <> 'CANCELADO')", stmt -> {}, rs -> rs.getLong("id")));
        return listarTodas().stream().filter(a -> disponiveis.contains(a.getId())
                && !a.getDataHoraInicio().isBefore(inicio) && !a.getDataHoraFim().isAfter(fim))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    @Override
    public Map<ModalidadeAula, List<AulaOficina>> agruparPorModalidade() {
        Map<ModalidadeAula, List<AulaOficina>> grupos = new EnumMap<>(ModalidadeAula.class);
        for (AulaOficina aula : listarTodas()) grupos.computeIfAbsent(aula.getModalidade(), chave -> new ArrayList<>()).add(aula);
        return grupos;
    }
}
