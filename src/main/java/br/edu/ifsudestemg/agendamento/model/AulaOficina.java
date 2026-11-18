package br.edu.ifsudestemg.agendamento.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidade que representa uma Aula ou Oficina ministrada por um {@link Instrutor}
 * em um determinado {@link Espaco}, implementando o contrato {@link Agendavel}.
 */
public class AulaOficina implements Agendavel {

    private Long id;
    private String titulo;
    private String descricao;
    private ModalidadeAula modalidade;
    private LocalDateTime dataHoraInicio;
    private LocalDateTime dataHoraFim;
    private int vagasTotais;
    private BigDecimal valorInscricao;
    private Espaco espaco;
    private Instrutor instrutor;

    public AulaOficina() {
    }

    public AulaOficina(String titulo, ModalidadeAula modalidade, LocalDateTime dataHoraInicio,
                       LocalDateTime dataHoraFim, int vagasTotais, BigDecimal valorInscricao,
                       Espaco espaco, Instrutor instrutor) {
        this(null, titulo, null, modalidade, dataHoraInicio, dataHoraFim, vagasTotais, valorInscricao, espaco, instrutor);
    }

    public AulaOficina(Long id, String titulo, String descricao, ModalidadeAula modalidade,
                       LocalDateTime dataHoraInicio, LocalDateTime dataHoraFim, int vagasTotais,
                       BigDecimal valorInscricao, Espaco espaco, Instrutor instrutor) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.modalidade = modalidade;
        this.dataHoraInicio = dataHoraInicio;
        this.dataHoraFim = dataHoraFim;
        this.vagasTotais = vagasTotais;
        this.valorInscricao = valorInscricao;
        this.espaco = espaco;
        this.instrutor = instrutor;
    }

    @Override
    public boolean verificarDisponibilidade(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || dataHoraInicio == null || dataHoraFim == null) {
            return false;
        }
        boolean semConflitoHorario = fim.isBefore(dataHoraInicio) || inicio.isAfter(dataHoraFim);
        return semConflitoHorario && vagasTotais > 0;
    }

    /**
     * Sobrecarga de método (Overloading): verifica disponibilidade informando data/hora inicial e duração em horas.
     */
    public boolean verificarDisponibilidade(LocalDateTime inicio, int duracaoHoras) {
        if (inicio == null || duracaoHoras <= 0) {
            return false;
        }
        return verificarDisponibilidade(inicio, inicio.plusHours(duracaoHoras));
    }

    @Override
    public BigDecimal calcularValorTotal() {
        if (espaco != null && espaco.getValorHora() != null && dataHoraInicio != null && dataHoraFim != null) {
            long horas = Math.max(1, Duration.between(dataHoraInicio, dataHoraFim).toHours());
            return espaco.getValorHora().multiply(BigDecimal.valueOf(horas));
        }
        return valorInscricao != null ? valorInscricao : BigDecimal.ZERO;
    }

    /**
     * Sobrecarga de método (Overloading): calcula o valor total aplicando um percentual de desconto (0 a 100).
     */
    public BigDecimal calcularValorTotal(BigDecimal percentualDesconto) {
        BigDecimal base = calcularValorTotal();
        if (percentualDesconto == null || percentualDesconto.compareTo(BigDecimal.ZERO) <= 0) {
            return base;
        }
        BigDecimal fator = BigDecimal.ONE.subtract(percentualDesconto.divide(BigDecimal.valueOf(100)));
        return base.multiply(fator.max(BigDecimal.ZERO));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public ModalidadeAula getModalidade() {
        return modalidade;
    }

    public void setModalidade(ModalidadeAula modalidade) {
        this.modalidade = modalidade;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public void setDataHoraInicio(LocalDateTime dataHoraInicio) {
        this.dataHoraInicio = dataHoraInicio;
    }

    public LocalDateTime getDataHoraFim() {
        return dataHoraFim;
    }

    public void setDataHoraFim(LocalDateTime dataHoraFim) {
        this.dataHoraFim = dataHoraFim;
    }

    public int getVagasTotais() {
        return vagasTotais;
    }

    public void setVagasTotais(int vagasTotais) {
        this.vagasTotais = vagasTotais;
    }

    public BigDecimal getValorInscricao() {
        return valorInscricao;
    }

    public void setValorInscricao(BigDecimal valorInscricao) {
        this.valorInscricao = valorInscricao;
    }

    public Espaco getEspaco() {
        return espaco;
    }

    public void setEspaco(Espaco espaco) {
        this.espaco = espaco;
    }

    public Instrutor getInstrutor() {
        return instrutor;
    }

    public void setInstrutor(Instrutor instrutor) {
        this.instrutor = instrutor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AulaOficina that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(titulo, that.titulo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, titulo);
    }

    @Override
    public String toString() {
        return String.format("%s (%s - R$ %s)", titulo, modalidade, valorInscricao);
    }
}
