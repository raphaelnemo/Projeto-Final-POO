package br.edu.ifsudestemg.agendamento.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {
    private static final String URL = "jdbc:mysql://localhost:3306/db_agendamento_aulas"
            + "?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true";

    private ConnectionFactory() {}

    public static Connection getConnection() throws SQLException {
        String usuario = System.getenv().getOrDefault("DB_USER", "agendamento");
        String senha = System.getenv("DB_PASSWORD");
        if (senha == null) {
            throw new SQLException("Configure a variável DB_PASSWORD antes de executar o sistema.");
        }
        return DriverManager.getConnection(URL, usuario, senha);
    }
}
