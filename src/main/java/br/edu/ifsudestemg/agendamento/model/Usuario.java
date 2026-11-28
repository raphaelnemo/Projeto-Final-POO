package br.edu.ifsudestemg.agendamento.model;

import java.util.Objects;

import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;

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

    protected Usuario(String nome, String email, String senha, String cpfCnpj) throws ValidacaoException {
        this(null, nome, email, senha, null, cpfCnpj);
    }

protected Usuario(Long id, String nome, String email, String senha, String telefone, String cpfCnpj) throws ValidacaoException {
        this.id = id;
        setNome(nome);
        setEmail(email);
        setSenha(senha);
        setTelefone(telefone);
        setCpfCnpj(cpfCnpj);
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

    public void setNome(String nome) throws ValidacaoException {
        if (nome == null || nome.trim().length() < 3){
            throw new ValidacaoException("O nome precisa ter ao menos 3 caracteres.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws ValidacaoException {
        if (email == null || !email.contains("@")){
            throw new ValidacaoException("Email inválido: " + email);
        }
            this.email = email.trim().toLowerCase();
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) throws ValidacaoException {
        if (senha == null || senha.length() < 6){
            throw new ValidacaoException("A senha deve ter ao menos 6 caracteres");
        }
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone != null ? telefone.trim() : null;
    }

    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public void setCpfCnpj(String cpfCnpj) throws ValidacaoException {
        if (cpfCnpj == null || cpfCnpj.trim().isEmpty()) {
            throw new ValidacaoException("CPF ou CNPJ é obrigatório.");
        }
        String apenasDigitos = cpfCnpj.replaceAll("\\D", "");
        if (apenasDigitos.length() != 11 && apenasDigitos.length() != 14) {
            throw new ValidacaoException("CPF deve conter 11 digitos e CNPJ 14.");
        }
        this.cpfCnpj = apenasDigitos;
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
