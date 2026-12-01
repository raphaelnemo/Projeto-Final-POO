package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.DAOException;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;
import br.edu.ifsudestemg.agendamento.exception.CapacidadeExcedidaException;
import br.edu.ifsudestemg.agendamento.util.ConnectionFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class JdbcSupport {
    private JdbcSupport() {}

    @FunctionalInterface
    interface Parametros { void preencher(PreparedStatement stmt) throws SQLException; }
    @FunctionalInterface
    interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException, ValidacaoException, CapacidadeExcedidaException;
    }
    @FunctionalInterface
    interface Operacao<T> { T executar(Connection conexao) throws SQLException; }

    static long id(Long id) {
        if (id == null || id <= 0) throw new DAOException("Identificador inválido.");
        return id;
    }

    static <T> T transacao(Operacao<T> operacao) {
        try (Connection conexao = ConnectionFactory.getConnection()) {
            conexao.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conexao.setAutoCommit(false);
            try {
                T resultado = operacao.executar(conexao);
                conexao.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                try { conexao.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Falha na transação do banco de dados.", e);
        }
    }

    static long inserir(Connection conexao, String sql, Parametros parametros) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametros.preencher(stmt);
            exigirUmaLinha(stmt.executeUpdate());
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("Identificador não retornado pelo banco.");
                return rs.getLong(1);
            }
        }
    }

    static void alterar(Connection conexao, String sql, Parametros parametros) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            parametros.preencher(stmt);
            exigirUmaLinha(stmt.executeUpdate());
        }
    }

    static void exigirUmaLinha(int linhas) throws SQLException {
        if (linhas != 1) throw new SQLException("Operação não afetou exatamente um registro.");
    }

    static <T> List<T> listar(String sql, Parametros parametros, Mapeador<T> mapeador) {
        List<T> lista = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {
            parametros.preencher(stmt);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) lista.add(mapeador.mapear(rs));
            }
            return lista;
        } catch (SQLException | ValidacaoException | CapacidadeExcedidaException e) {
            throw new DAOException("Erro ao consultar ou converter os dados do banco.", e);
        }
    }

    static <T> Optional<T> buscar(String sql, Parametros parametros, Mapeador<T> mapeador) {
        List<T> lista = listar(sql, parametros, mapeador);
        return lista.stream().findFirst();
    }

    static void verificarPerfil(Connection conexao, Long usuarioId, String perfil) throws SQLException {
        try (PreparedStatement stmt = conexao.prepareStatement("SELECT tipo_usuario FROM usuarios WHERE id = ? FOR UPDATE")) {
            stmt.setLong(1, id(usuarioId));
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next() || !perfil.equals(rs.getString(1))) {
                    throw new DAOException("Usuário não encontrado ou perfil incorreto: " + perfil);
                }
            }
        }
    }
}
