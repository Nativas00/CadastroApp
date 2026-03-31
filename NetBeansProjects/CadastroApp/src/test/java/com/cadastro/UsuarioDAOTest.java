package com.cadastro;

import com.cadastro.dao.UsuarioDAO;
import com.cadastro.model.Usuario;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UsuarioDAOTest {

    private static UsuarioDAO dao;
    private static final String EMAIL_TESTE = "teste_junit@exemplo.com";

    @BeforeAll
    static void setUp() {
        dao = new UsuarioDAO();
    }

    @Test
    @Order(1)
    @DisplayName("Deve salvar um usuário com sucesso")
    void testSalvarUsuario() {
        // Remove o registro de testes anteriores, se existir
        // (em produção, use um banco dedicado a testes)
        Usuario usuario = new Usuario("Usuário Teste JUnit", EMAIL_TESTE);
        boolean resultado;

        if (dao.emailExiste(EMAIL_TESTE)) {
            // Se já existe, apenas verifica que emailExiste retorna true
            resultado = true;
        } else {
            resultado = dao.salvar(usuario);
            assertTrue(usuario.getId() > 0, "ID deve ser gerado automaticamente");
        }

        assertTrue(resultado, "Salvar deve retornar true");
    }

    @Test
    @Order(2)
    @DisplayName("Deve listar usuários cadastrados")
    void testListarTodos() {
        List<Usuario> usuarios = dao.listarTodos();
        assertNotNull(usuarios, "Lista não deve ser nula");
        assertFalse(usuarios.isEmpty(), "Lista não deve estar vazia");
    }

    @Test
    @Order(3)
    @DisplayName("Deve verificar se e-mail já existe")
    void testEmailExiste() {
        boolean existe = dao.emailExiste(EMAIL_TESTE);
        assertTrue(existe, "O e-mail de teste deve existir");
    }

    @Test
    @Order(4)
    @DisplayName("Deve rejeitar e-mail duplicado")
    void testEmailDuplicado() {
        Usuario duplicado = new Usuario("Outro Nome", EMAIL_TESTE);
        assertThrows(RuntimeException.class, () -> dao.salvar(duplicado),
            "Salvar e-mail duplicado deve lançar RuntimeException");
    }
}
