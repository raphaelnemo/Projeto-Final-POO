package br.edu.ifsudestemg.agendamento.model;

import br.edu.ifsudestemg.agendamento.exception.ValidacaoException;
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

    public Agendamento(AulaOficina aulaOficina, Aluno aluno, BigDecimal valorPago) throws ValidacaoException {
        this(null, LocalDateTime.now(), StatusAgendamento.PENDENTE, valorPago, null, aulaOficina, aluno);
    }

    public Agendamento(Long id, LocalDateTime dataSolicitacao, StatusAgendamento status,
                       BigDecimal valorPago, String observacoes, AulaOficina aulaOficina, Aluno aluno) throws ValidacaoException {
        this.id = id;
        setDataSolicitacao(dataSolicitacao != null ? dataSolicitacao : LocalDateTime.now());
        setStatus(status);
        setValorPago(valorPago);
        setObservacoes(observacoes);
        setAulaOficina(aulaOficina);
        setAluno(aluno);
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

    public void setDataSolicitacao(LocalDateTime dataSolicitacao) throws ValidacaoException {
        if (dataSolicitacao == null) {
            throw new ValidacaoException("A data de solicitação é obrigatória.");
        }
        this.dataSolicitacao = dataSolicitacao;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public void setStatus(StatusAgendamento status) throws ValidacaoException {
        if (status == null) {
            throw new ValidacaoException("O status do agendamento é obrigatório.");
        }
        this.status = status;
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public void setValorPago(BigDecimal valorPago) throws ValidacaoException {
        if (valorPago == null || valorPago.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidacaoException("O valor pago não pode ser negativo ou nulo.");
        }
        if (valorPago.scale() > 2 || (valorPago.precision() - valorPago.scale()) > 8) {
            throw new ValidacaoException("O valor pago excede o limite permitido (máximo 8 dígitos inteiros e 2 decimais).");
        }
        this.valorPago = valorPago;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) throws ValidacaoException {
        if (observacoes != null && observacoes.trim().length() > 255) {
            throw new ValidacaoException("As observações devem ter no máximo 255 caracteres.");
        }
        this.observacoes = observacoes != null ? observacoes.trim() : null;
    }

    public AulaOficina getAulaOficina() {
        return aulaOficina;
    }

    public void setAulaOficina(AulaOficina aulaOficina) throws ValidacaoException {
        if (aulaOficina == null) {
            throw new ValidacaoException("A aula ou oficina do agendamento é obrigatória.");
        }
        this.aulaOficina = aulaOficina;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) throws ValidacaoException {
        if (aluno == null) {
            throw new ValidacaoException("O aluno do agendamento é obrigatório.");
        }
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