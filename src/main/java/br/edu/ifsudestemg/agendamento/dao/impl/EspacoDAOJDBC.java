package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.*;
import br.edu.ifsudestemg.agendamento.exception.*;
import br.edu.ifsudestemg.agendamento.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import static br.edu.ifsudestemg.agendamento.dao.impl.JdbcSupport.*;

public class EspacoDAOJDBC implements EspacoDAO {
    private final UsuarioDAO usuarios;
    public EspacoDAOJDBC() { this(new UsuarioDAOJDBC()); }
    public EspacoDAOJDBC(UsuarioDAO usuarios) { this.usuarios = Objects.requireNonNull(usuarios); }

    @Override
    public void inserir(Espaco obj) {
        String sql = "INSERT INTO espacos (nome,descricao,tipo_espaco,capacidade_maxima,valor_hora,ativo,logradouro,numero,complemento,bairro,cidade,uf,cep,proprietario_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        obj.setId(transacao(c -> {
            validar(c, obj, false);
            return JdbcSupport.inserir(c, sql, stmt -> preencher(stmt, obj));
        }));
    }

    @Override
    public void atualizar(Espaco obj) {
        String sql = "UPDATE espacos SET nome=?,descricao=?,tipo_espaco=?,capacidade_maxima=?,valor_hora=?,ativo=?,logradouro=?,numero=?,complemento=?,bairro=?,cidade=?,uf=?,cep=?,proprietario_id=? WHERE id=?";
        transacao(c -> {
            validar(c, obj, true);
            alterar(c, sql, stmt -> {
                preencher(stmt, obj);
                stmt.setLong(15, id(obj.getId()));
            });
            return null;
        });
    }

    private void validar(Connection c, Espaco obj, boolean atualizacao) throws SQLException {
        verificarPerfil(c, obj.getProprietario().getId(), "PROPRIETARIO");
        if (atualizacao) {
            try (PreparedStatement stmt = c.prepareStatement("SELECT id FROM espacos WHERE id=? FOR UPDATE")) {
                stmt.setLong(1, id(obj.getId()));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) throw new DAOException("Espaço não encontrado.");
                }
            }
            try (PreparedStatement stmt = c.prepareStatement("SELECT MAX(vagas_totais) FROM aulas_oficinas WHERE espaco_id=?")) {
                stmt.setLong(1, id(obj.getId()));
                try (ResultSet rs = stmt.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > obj.getCapacidadeMaxima()) {
                        throw new DAOException("A nova capacidade é inferior às vagas de uma aula cadastrada.");
                    }
                }
            }
        }
    }

    private void preencher(PreparedStatement stmt, Espaco obj) throws SQLException {
        Endereco endereco = Objects.requireNonNull(obj.getEndereco(), "Endereço obrigatório.");
        stmt.setString(1, obj.getNome());
        stmt.setString(2, obj.getDescricao());
        stmt.setString(3, obj.getTipoEspaco().name());
        stmt.setInt(4, obj.getCapacidadeMaxima());
        stmt.setBigDecimal(5, obj.getValorHora());
        stmt.setBoolean(6, obj.isAtivo());
        stmt.setString(7, endereco.getLogradouro());
        stmt.setString(8, endereco.getNumero());
        stmt.setString(9, endereco.getComplemento());
        stmt.setString(10, endereco.getBairro());
        stmt.setString(11, endereco.getCidade());
        stmt.setString(12, endereco.getUf());
        stmt.setString(13, endereco.getCep());
        stmt.setLong(14, id(obj.getProprietario().getId()));
    }

    private Espaco mapear(ResultSet rs) throws SQLException, ValidacaoException, CapacidadeExcedidaException {
        Usuario usuario = usuarios.buscarPorId(rs.getLong("proprietario_id"))
                .orElseThrow(() -> new DAOException("Proprietário não encontrado."));
        if (!(usuario instanceof Proprietario proprietario)) throw new DAOException("Perfil de proprietário inválido.");
        Endereco endereco = new Endereco(rs.getString("logradouro"), rs.getString("numero"),
                rs.getString("complemento"), rs.getString("bairro"), rs.getString("cidade"),
                rs.getString("uf"), rs.getString("cep"));
        return new Espaco(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao"),
                TipoEspaco.valueOf(rs.getString("tipo_espaco")), rs.getInt("capacidade_maxima"),
                rs.getBigDecimal("valor_hora"), rs.getBoolean("ativo"), endereco, proprietario);
    }

    @Override
    public void deletarPorId(Long registroId) {
        transacao(c -> {
            alterar(c, "DELETE FROM espacos WHERE id=?", stmt -> stmt.setLong(1, id(registroId)));
            return null;
        });
    }

    @Override
    public Optional<Espaco> buscarPorId(Long registroId) {
        return buscar("SELECT * FROM espacos WHERE id=?", stmt -> stmt.setLong(1, id(registroId)), this::mapear);
    }

    @Override
    public List<Espaco> listarTodos() {
        return listar("SELECT * FROM espacos ORDER BY id", stmt -> {}, this::mapear);
    }

    @Override
    public List<Espaco> listarPorProprietario(Long filtroId) {
        return listar("SELECT * FROM espacos WHERE proprietario_id=? ORDER BY id", stmt -> stmt.setLong(1, id(filtroId)), this::mapear);
    }

    
}
