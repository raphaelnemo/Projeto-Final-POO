package br.edu.ifsudestemg.agendamento.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidade que representa o agendamento/inscrição de um {@link Aluno} em uma {@link AulaOficina}.
 */
public class Agendamento {

    private Long id;
    private LocalDateTime dataSolicitacao;
    private StatusAgendamento status;
    private BigDecimal valorPago;
    private String observacoes;
    private AulaOficina aulaOficina;
    private Aluno aluno;

    public Agendamento() {
        this.dataSolicitacao = LocalDateTime.now();
        this.status = StatusAgendamento.PENDENTE;
    }

    public Agendamento(AulaOficina aulaOficina, Aluno aluno, BigDecimal valorPago) {
        this(null, LocalDateTime.now(), StatusAgendamento.PENDENTE, valorPago, null, aulaOficina, aluno);
    }

    public Agendamento(Long id, LocalDateTime dataSolicitacao, StatusAgendamento status,
                       BigDecimal valorPago, String observacoes, AulaOficina aulaOficina, Aluno aluno) {
        this.id = id;
        this.dataSolicitacao = dataSolicitacao;
        this.status = status;
        this.valorPago = valorPago;
        this.observacoes = observacoes;
        this.aulaOficina = aulaOficina;
        this.aluno = aluno;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDateTime dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public void setStatus(StatusAgendamento status) {
        this.status = status;
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public void setValorPago(BigDecimal valorPago) {
        this.valorPago = valorPago;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public AulaOficina getAulaOficina() {
        return aulaOficina;
    }

    public void setAulaOficina(AulaOficina aulaOficina) {
        this.aulaOficina = aulaOficina;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Agendamento that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Agendamento #%d [%s] - Aula: %s",
                id, status, aulaOficina != null ? aulaOficina.getTitulo() : "N/A");
    }
}
