package br.edu.ifsudestemg.agendamento.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entidade que representa um espaço físico disponibilizado por um {@link Proprietario}
 * e localizado em um {@link Endereco} (relação de composição/associação).
 */
public class Espaco {

    private Long id;
    private String nome;
    private String descricao;
    private TipoEspaco tipoEspaco;
    private int capacidadeMaxima;
    private BigDecimal valorHora;
    private boolean ativo = true;
    private Endereco endereco;
    private Proprietario proprietario;

    public Espaco() {
    }

    public Espaco(String nome, TipoEspaco tipoEspaco, int capacidadeMaxima, BigDecimal valorHora,
                  Endereco endereco, Proprietario proprietario) {
        this(null, nome, null, tipoEspaco, capacidadeMaxima, valorHora, true, endereco, proprietario);
    }

    public Espaco(Long id, String nome, String descricao, TipoEspaco tipoEspaco, int capacidadeMaxima,
                  BigDecimal valorHora, boolean ativo, Endereco endereco, Proprietario proprietario) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.tipoEspaco = tipoEspaco;
        this.capacidadeMaxima = capacidadeMaxima;
        this.valorHora = valorHora;
        this.ativo = ativo;
        this.endereco = endereco;
        this.proprietario = proprietario;
    }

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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public TipoEspaco getTipoEspaco() {
        return tipoEspaco;
    }

    public void setTipoEspaco(TipoEspaco tipoEspaco) {
        this.tipoEspaco = tipoEspaco;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(int capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public BigDecimal getValorHora() {
        return valorHora;
    }

    public void setValorHora(BigDecimal valorHora) {
        this.valorHora = valorHora;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public Proprietario getProprietario() {
        return proprietario;
    }

    public void setProprietario(Proprietario proprietario) {
        this.proprietario = proprietario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Espaco espaco)) return false;
        return Objects.equals(id, espaco.id) && Objects.equals(nome, espaco.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nome);
    }

    @Override
    public String toString() {
        return String.format("%s (%s - Cap: %d)", nome, tipoEspaco, capacidadeMaxima);
    }
}
