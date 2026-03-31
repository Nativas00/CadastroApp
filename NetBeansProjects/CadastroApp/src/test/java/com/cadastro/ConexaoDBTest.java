package com.cadastro;

import com.cadastro.database.ConexaoDB;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ConexaoDBTest {

    // ── Cenário 1: Conexão bem-sucedida ───────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("Cenário 1 - Deve conectar ao banco com sucesso")
    void testConexaoBemSucedida() {
        Connection conn = null;

        try {
            conn = ConexaoDB.obterConexao();

            assertNotNull(conn, "A conexão não deve ser nula");
            assertFalse(conn.isClosed(), "A conexão deve estar aberta");

            System.out.println("✅ Cenário 1 PASSOU: conexão estabelecida com sucesso!");

        } catch (SQLException e) {
            fail("❌ Cenário 1 FALHOU: não foi possível conectar ao banco.\n"
               + "Verifique se o MySQL está rodando e as credenciais estão corretas.\n"
               + "Erro: " + e.getMessage());

        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Test
    @Order(2)
    @DisplayName("Cenário 2 - Deve lançar SQLException com credenciais inválidas")
    void testConexaoComFalha() {
        String urlOriginal     = lerCampoPrivado("URL");
        String usuarioOriginal = lerCampoPrivado("USUARIO");
        String senhaOriginal   = lerCampoPrivado("SENHA");

        try {
            alterarCampoPrivado("URL",     "jdbc:mysql://localhost:9999/banco_inexistente");
            alterarCampoPrivado("USUARIO", "usuario_invalido");
            alterarCampoPrivado("SENHA",   "senha_errada");

            assertThrows(SQLException.class, () -> {
                Connection conn = ConexaoDB.obterConexao();
                if (conn != null) conn.close();
            }, "Deve lançar SQLException ao usar credenciais inválidas");

            System.out.println("✅ Cenário 2 PASSOU: falha de conexão detectada corretamente!");

        } finally {
            alterarCampoPrivado("URL",     urlOriginal);
            alterarCampoPrivado("USUARIO", usuarioOriginal);
            alterarCampoPrivado("SENHA",   senhaOriginal);
        }
    }

    private String lerCampoPrivado(String nomeCampo) {
        try {
            Field field = ConexaoDB.class.getDeclaredField(nomeCampo);
            field.setAccessible(true);
            return (String) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler campo '" + nomeCampo + "': " + e.getMessage(), e);
        }
    }

    private void alterarCampoPrivado(String nomeCampo, String novoValor) {
        try {
            Field field = ConexaoDB.class.getDeclaredField(nomeCampo);
            field.setAccessible(true);
            field.set(null, novoValor);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao alterar campo '" + nomeCampo + "': " + e.getMessage(), e);
        }
    }
}
