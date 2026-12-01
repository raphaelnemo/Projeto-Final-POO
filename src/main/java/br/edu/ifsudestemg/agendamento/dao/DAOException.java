package br.edu.ifsudestemg.agendamento.dao;

public class DAOException extends RuntimeException {
    public DAOException(String mensagem) { super(mensagem); }
    public DAOException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
