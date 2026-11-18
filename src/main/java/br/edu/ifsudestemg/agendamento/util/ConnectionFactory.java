package br.edu.ifsudestemg.agendamento.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões JDBC para acesso ao banco de dados MySQL.
 */
public final class ConnectionFactory {

    // TODO: Daniel - Configurar credenciais do banco
    private static final String URL = "jdbc:mysql://localhost:3306/db_agendamento_aulas?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "SUA_SENHA_AQUI";

    private ConnectionFactory() {
        // Construtor privado para impedir instanciação
    }

    /**
     * Obtém uma nova conexão ativa com o banco de dados MySQL.
     *
     * @return Instância de {@link Connection}
     * @throws SQLException Caso ocorra falha de comunicação ou autenticação com o SGBD
     */
    public static Connection getConnection() throws SQLException {
        // TODO: Daniel - Configurar credenciais do banco e opcionalmente carregar de arquivo .properties
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
