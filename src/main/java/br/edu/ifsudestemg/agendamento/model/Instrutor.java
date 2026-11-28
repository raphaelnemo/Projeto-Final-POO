package br.edu.ifsudestemg.agendamento.model;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;

/**
 * Subclasse concreta que representa o Instrutor responsável por criar e ministrar aulas e oficinas.
 */
public class Instrutor extends Usuario {

    private String especialidade;
    private String biografia;

    public Instrutor() {
        super();
    }

    public Instrutor(String nome, String email, String senha, String cpfCnpj, String especialidade) throws ValidacaoException {
        super(nome, email, senha, cpfCnpj);
        setEspecialidade(especialidade);
    }

    public Instrutor(Long id, String nome, String email, String senha, String telefone, String cpfCnpj,
                     String especialidade, String biografia) throws ValidacaoException {
        super(id, nome, email, senha, telefone, cpfCnpj);
        setEspecialidade(especialidade);
        setBiografia(biografia);
    }

    @Override
    public String getTipoPerfil() {
        return "INSTRUTOR";
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) throws ValidacaoException {
        if (especialidade == null || especialidade.trim().isEmpty()) {
            throw new ValidacaoException("A especialidade do instrutor é obrigatória.");
        }
        this.especialidade = especialidade.trim();
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }
}
