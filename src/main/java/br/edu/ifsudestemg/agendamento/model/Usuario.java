package br.edu.ifsudestemg.agendamento.model;

import java.util.Objects;

/**
 * Superclasse abstrata que representa um usuário genérico do sistema.
 * Demonstra encapsulamento, herança, polimorfismo, sobrecarga de construtores
 * e sobrescrita de métodos de Object (equals, hashCode e toString).
 */
public abstract class Usuario {

    private Long id;
    private String nome;
    private String email;
    private String senha;
    private String telefone;
    private String cpfCnpj;

    protected Usuario() {
    }

    protected Usuario(String nome, String email, String senha, String cpfCnpj) {
        this(null, nome, email, senha, null, cpfCnpj);
    }

    protected Usuario(Long id, String nome, String email, String senha, String telefone, String cpfCnpj) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.cpfCnpj = cpfCnpj;
    }

    /**
     * Retorna o identificador do perfil do usuário (ex: "PROPRIETARIO", "INSTRUTOR", "ALUNO").
     *
     * @return Tipo do perfil do usuário
     */
    public abstract String getTipoPerfil();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public void setCpfCnpj(String cpfCnpj) {
        this.cpfCnpj = cpfCnpj;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario usuario)) return false;
        if (id != null && usuario.id != null) {
            return Objects.equals(id, usuario.id);
        }
        return Objects.equals(email, usuario.email) && Objects.equals(cpfCnpj, usuario.cpfCnpj);
    }

    @Override
    public int hashCode() {
        return id != null ? Objects.hash(id) : Objects.hash(email, cpfCnpj);
    }

    @Override
    public String toString() {
        return String.format("%s [id=%d, nome='%s', email='%s']",
                getTipoPerfil(), id, nome, email);
    }
}
