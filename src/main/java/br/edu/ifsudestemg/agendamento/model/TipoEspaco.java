package br.edu.ifsudestemg.agendamento.model;

/**
 * Categorias de espaços físicos disponibilizados pelos proprietários.
 */
public enum TipoEspaco {
    SALA_AULA("Sala de Aula"),
    LABORATORIO("Laboratório"),
    ESTUDIO("Estúdio"),
    QUADRA("Quadra Esportiva"),
    AUDITORIO("Auditório"),
    COZINHA_EXPERIMENTAL("Cozinha Experimental"),
    ATELIE("Ateliê");

    private final String descricao;

    TipoEspaco(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
