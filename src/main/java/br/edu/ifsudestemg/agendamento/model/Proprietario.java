package br.edu.ifsudestemg.agendamento.model;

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

    public Proprietario(String nome, String email, String senha, String cpfCnpj, String chavePix) {
        super(nome, email, senha, cpfCnpj);
        this.chavePix = chavePix;
    }

    public Proprietario(Long id, String nome, String email, String senha, String telefone, String cpfCnpj, String chavePix) {
        super(id, nome, email, senha, telefone, cpfCnpj);
        this.chavePix = chavePix;
    }

    @Override
    public String getTipoPerfil() {
        return "PROPRIETARIO";
    }

    public String getChavePix() {
        return chavePix;
    }

    public void setChavePix(String chavePix) {
        this.chavePix = chavePix;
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
