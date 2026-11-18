package br.edu.ifsudestemg.agendamento.model;

/**
 * Modalidades de ensino para as aulas e oficinas ofertadas.
 */
public enum ModalidadeAula {
    PRESENCIAL("Presencial"),
    HIBRIDA("Híbrida"),
    PRATICA_OFICINA("Oficina Prática"),
    TEORICA("Teórica");

    private final String descricao;

    ModalidadeAula(String descricao) {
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
