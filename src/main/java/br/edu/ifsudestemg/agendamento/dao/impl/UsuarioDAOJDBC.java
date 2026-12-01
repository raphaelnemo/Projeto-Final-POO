package br.edu.ifsudestemg.agendamento.dao.impl;

import br.edu.ifsudestemg.agendamento.dao.UsuarioDAO;
import br.edu.ifsudestemg.agendamento.dao.DAOException;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;
import br.edu.ifsudestemg.agendamento.model.*;
import br.edu.ifsudestemg.agendamento.util.ConnectionFactory;
import java.sql.*;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import static br.edu.ifsudestemg.agendamento.dao.impl.JdbcSupport.*;

public class UsuarioDAOJDBC implements UsuarioDAO {
    @Override
    public void inserir(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome,email,telefone,cpf_cnpj,tipo_usuario,chave_pix,especialidade,biografia,matricula,interesses,senha) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        String hash = gerarHashSenha(usuario.getSenha());
        usuario.setId(transacao(c -> JdbcSupport.inserir(c, sql, stmt -> {
            preencher(stmt, usuario);
            stmt.setString(11, hash);
        })));
    }

    @Override
    public void atualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET nome=?,email=?,telefone=?,cpf_cnpj=?,tipo_usuario=?,chave_pix=?,especialidade=?,biografia=?,matricula=?,interesses=?,senha=COALESCE(?,senha) WHERE id=?";
        String hash = usuario.getSenha() == null ? null : gerarHashSenha(usuario.getSenha());
        transacao(c -> {
            verificarPerfil(c, usuario.getId(), usuario.getTipoPerfil());
            alterar(c, sql, stmt -> {
                preencher(stmt, usuario);
                stmt.setString(11, hash);
                stmt.setLong(12, id(usuario.getId()));
            });
            return null;
        });
    }

    private void preencher(PreparedStatement stmt, Usuario u) throws SQLException {
        stmt.setString(1, u.getNome());
        stmt.setString(2, u.getEmail());
        stmt.setString(3, u.getTelefone());
        stmt.setString(4, u.getCpfCnpj());
        stmt.setString(5, u.getTipoPerfil());
        stmt.setString(6, u instanceof Proprietario p ? p.getChavePix() : null);
        stmt.setString(7, u instanceof Instrutor i ? i.getEspecialidade() : null);
        stmt.setString(8, u instanceof Instrutor i ? i.getBiografia() : null);
        stmt.setString(9, u instanceof Aluno a ? a.getMatricula() : null);
        stmt.setString(10, u instanceof Aluno a ? a.getInteresses() : null);
        if (u instanceof Proprietario p && (p.getChavePix() == null || p.getChavePix().isBlank())
                || u instanceof Instrutor i && (i.getEspecialidade() == null || i.getEspecialidade().isBlank())
                || u instanceof Aluno a && (a.getMatricula() == null || a.getMatricula().isBlank())) {
            throw new DAOException("Preencha os dados obrigatórios do perfil.");
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException, ValidacaoException {
        Usuario usuario = switch (rs.getString("tipo_usuario")) {
            case "PROPRIETARIO" -> {
                Proprietario p = new Proprietario();
                p.setChavePix(rs.getString("chave_pix"));
                yield p;
            }
            case "INSTRUTOR" -> {
                Instrutor i = new Instrutor();
                i.setEspecialidade(rs.getString("especialidade"));
                i.setBiografia(rs.getString("biografia"));
                yield i;
            }
            case "ALUNO" -> {
                Aluno a = new Aluno();
                a.setMatricula(rs.getString("matricula"));
                a.setInteresses(rs.getString("interesses"));
                yield a;
            }
            default -> throw new SQLException("Perfil desconhecido.");
        };
        usuario.setId(rs.getLong("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setTelefone(rs.getString("telefone"));
        usuario.setCpfCnpj(rs.getString("cpf_cnpj"));
        return usuario;
    }

    @Override
    public void deletarPorId(Long usuarioId) {
        transacao(c -> {
            alterar(c, "DELETE FROM usuarios WHERE id=?", stmt -> stmt.setLong(1, id(usuarioId)));
            return null;
        });
    }

    @Override
    public Optional<Usuario> buscarPorId(Long usuarioId) {
        return buscar("SELECT * FROM usuarios WHERE id=?", stmt -> stmt.setLong(1, id(usuarioId)), this::mapear);
    }

    @Override
    public List<Usuario> listarTodos() {
        return listar("SELECT * FROM usuarios ORDER BY id", stmt -> {}, this::mapear);
    }

    @Override
    public Optional<Usuario> buscarPorEmailESenha(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) return Optional.empty();
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement stmt = c.prepareStatement("SELECT * FROM usuarios WHERE email=?")) {
            stmt.setString(1, email.trim().toLowerCase(Locale.ROOT));
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next() || !verificarSenha(senha, rs.getString("senha"))) return Optional.empty();
                return Optional.of(mapear(rs));
            }
        } catch (SQLException | ValidacaoException e) {
            throw new DAOException("Erro ao autenticar usuário.", e);
        }
    }

    private String gerarHashSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new DAOException("A senha deve ter ao menos 6 caracteres.");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, 600000, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
            return "p1$600000$" + encoder.encodeToString(salt) + "$" + encoder.encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new DAOException("Erro ao proteger a senha.", e);
        } finally {
            spec.clearPassword();
        }
    }

    private boolean verificarSenha(String senha, String hashArmazenado) {
        if (hashArmazenado == null) {
            return false;
        }
        String[] partes = hashArmazenado.split("\\$", -1);
        if (partes.length != 4 || !"p1".equals(partes[0]) || !"600000".equals(partes[1])) {
            return false;
        }
        byte[] salt;
        byte[] hashEsperado;
        try {
            Base64.Decoder decoder = Base64.getUrlDecoder();
            salt = decoder.decode(partes[2]);
            hashEsperado = decoder.decode(partes[3]);
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (salt.length != 16 || hashEsperado.length != 32) {
            return false;
        }
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, 600000, 256);
        try {
            byte[] hashCalculado = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (GeneralSecurityException e) {
            throw new DAOException("Erro ao verificar senha.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
