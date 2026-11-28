package br.edu.ifsudestemg.agendamento.model;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;

/**
 * Subclasse concreta que representa o Aluno que se inscreve nas aulas e oficinas.
 */
public class Aluno extends Usuario {

    private String matricula;
    private String interesses;

    public Aluno() {
        super();
    }

    public Aluno(String nome, String email, String senha, String cpfCnpj, String matricula) throws ValidacaoException {
        super(nome, email, senha, cpfCnpj);
        this.matricula = matricula;
    }

    public Aluno(Long id, String nome, String email, String senha, String telefone, String cpfCnpj,
                 String matricula, String interesses) throws ValidacaoException {
        super(id, nome, email, senha, telefone, cpfCnpj);
        this.matricula = matricula;
        this.interesses = interesses;
    }

    @Override
    public String getTipoPerfil() {
        return "ALUNO";
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) throws ValidacaoException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new ValidacaoException("A matricula do aluno é obrigatória");
        }
        this.matricula = matricula.trim();
    }

    public String getInteresses() {
        return interesses;
    }

    public void setInteresses(String interesses) {
        this.interesses = interesses;
    }
}
