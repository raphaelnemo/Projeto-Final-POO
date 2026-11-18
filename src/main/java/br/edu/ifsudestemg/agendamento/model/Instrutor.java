package br.edu.ifsudestemg.agendamento.model;

/**
 * Subclasse concreta que representa o Instrutor responsável por criar e ministrar aulas e oficinas.
 */
public class Instrutor extends Usuario {

    private String especialidade;
    private String biografia;

    public Instrutor() {
        super();
    }

    public Instrutor(String nome, String email, String senha, String cpfCnpj, String especialidade) {
        super(nome, email, senha, cpfCnpj);
        this.especialidade = especialidade;
    }

    public Instrutor(Long id, String nome, String email, String senha, String telefone, String cpfCnpj,
                     String especialidade, String biografia) {
        super(id, nome, email, senha, telefone, cpfCnpj);
        this.especialidade = especialidade;
        this.biografia = biografia;
    }

    @Override
    public String getTipoPerfil() {
        return "INSTRUTOR";
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }
}
