package br.edu.ifsudestemg.agendamento.model;
import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Subclasse concreta que representa o Proprietário de espaços físicos disponibilizados para locação.
 */
public class Proprietario extends Usuario {

    private String chavePix;
    private final List<Espaco> espacosCadastrados = new ArrayList<>();

    public Proprietario() {
        super();
    }

    public Proprietario(String nome, String email, String senha, String cpfCnpj, String chavePix) throws ValidacaoException {
        super(nome, email, senha, cpfCnpj);
        setChavePix(chavePix);
    }

    public Proprietario(Long id, String nome, String email, String senha, String telefone, String cpfCnpj, String chavePix) throws ValidacaoException {
        super(id, nome, email, senha, telefone, cpfCnpj);
        setChavePix(chavePix);
    }

    @Override
    public String getTipoPerfil() {
        return "PROPRIETARIO";
    }

    public String getChavePix() {
        return chavePix;
    }

    public void setChavePix(String chavePix) throws ValidacaoException {
        if (chavePix == null || chavePix.trim().isEmpty()) {
            throw new ValidacaoException("A chave PIX é obrigatória.");
        }
        this.chavePix = chavePix.trim();
    }

    public List<Espaco> getEspacosCadastrados() {
        return Collections.unmodifiableList(espacosCadastrados);
    }

    public void adicionarEspaco(Espaco espaco) {
        if (espaco != null && !espacosCadastrados.contains(espaco)) {
            espacosCadastrados.add(espaco);
        }
    }
}
