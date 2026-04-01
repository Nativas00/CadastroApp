package com.cadastro.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDB {

    private static final String URL = "jdbc:mysql://localhost:3306/cadastro_db"
                                 + "?useSSL=false&serverTimezone=America/Sao_Paulo"
                                 + "&allowPublicKeyRetrieval=true";
    private static final String USUARIO  = "root";   
    private static final String SENHA    = "c@tolic@";   // a minha senha MySQL no meu computador pessoal é 4444, para funcionar no pc da catolica tem que ser c@tolic@

    public static Connection obterConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
