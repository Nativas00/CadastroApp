package com.cadastro.view;

import com.cadastro.dao.UsuarioDAO;
import com.cadastro.model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaCadastro extends JFrame {

    private final JTextField campoNome;
    private final JTextField campoEmail;
    private final JButton    btnCadastrar;
    private final JButton    btnLimpar;
    private final JTable     tabelaUsuarios;
    private final DefaultTableModel modeloTabela;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private static final Color COR_FUNDO      = new Color(245, 247, 250);
    private static final Color COR_PRIMARIA   = new Color(67, 97, 238);
    private static final Color COR_SECUNDARIA = new Color(240, 242, 255);
    private static final Color COR_TEXTO      = new Color(33, 37, 41);
    private static final Color COR_BORDA      = new Color(206, 212, 218);

    public TelaCadastro() {
        setTitle("Sistema de Cadastro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(680, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(COR_FUNDO);
        setLayout(new BorderLayout(0, 0));

        JPanel painelTitulo = new JPanel();
        painelTitulo.setBackground(COR_PRIMARIA);
        painelTitulo.setPreferredSize(new Dimension(680, 64));
        painelTitulo.setLayout(new FlowLayout(FlowLayout.LEFT, 24, 16));

        JLabel lblTitulo = new JLabel("📋  Sistema de Cadastro");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        painelTitulo.add(lblTitulo);

        add(painelTitulo, BorderLayout.NORTH);

        JPanel painelForm = new JPanel();
        painelForm.setBackground(COR_FUNDO);
        painelForm.setLayout(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(6, 6, 6, 6);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        painelForm.add(criarLabel("Nome:"), gbc);

        campoNome = criarCampoTexto("Digite seu nome completo");
        gbc.gridx = 1; gbc.weightx = 1;
        painelForm.add(campoNome, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        painelForm.add(criarLabel("E-mail:"), gbc);

        campoEmail = criarCampoTexto("Digite seu e-mail");
        gbc.gridx = 1; gbc.weightx = 1;
        painelForm.add(campoEmail, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        painelBotoes.setBackground(COR_FUNDO);

        btnCadastrar = criarBotao("Cadastrar", COR_PRIMARIA, Color.WHITE);
        btnLimpar    = criarBotao("Limpar",    COR_BORDA,    COR_TEXTO);

        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnLimpar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1;
        gbc.insets = new Insets(16, 6, 6, 6);
        painelForm.add(painelBotoes, gbc);

        add(painelForm, BorderLayout.CENTER);

        JPanel painelTabela = new JPanel(new BorderLayout());
        painelTabela.setBackground(COR_SECUNDARIA);
        painelTabela.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COR_BORDA),
            BorderFactory.createEmptyBorder(12, 20, 20, 20)
        ));

        JLabel lblLista = new JLabel("Usuários Cadastrados");
        lblLista.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblLista.setForeground(COR_TEXTO);
        lblLista.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        painelTabela.add(lblLista, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new String[]{"ID", "Nome", "E-mail"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tabelaUsuarios = new JTable(modeloTabela);
        tabelaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelaUsuarios.setRowHeight(28);
        tabelaUsuarios.setGridColor(COR_BORDA);
        tabelaUsuarios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabelaUsuarios.getTableHeader().setBackground(COR_PRIMARIA);
        tabelaUsuarios.getTableHeader().setForeground(Color.WHITE);
        tabelaUsuarios.getColumnModel().getColumn(0).setMaxWidth(50);

        JScrollPane scrollPane = new JScrollPane(tabelaUsuarios);
        scrollPane.setPreferredSize(new Dimension(600, 160));
        scrollPane.setBorder(BorderFactory.createLineBorder(COR_BORDA));
        painelTabela.add(scrollPane, BorderLayout.CENTER);

        add(painelTabela, BorderLayout.SOUTH);

        btnCadastrar.addActionListener(e -> cadastrar());
        btnLimpar.addActionListener(e -> limparCampos());

        campoEmail.addActionListener(e -> cadastrar());

        carregarTabela();
    }

    private void cadastrar() {
        String nome  = campoNome.getText().trim();
        String email = campoEmail.getText().trim();

        // Validações básicas
        if (nome.isEmpty() || email.isEmpty()) {
            mostrarErro("Por favor, preencha todos os campos.");
            return;
        }

        if (!email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            mostrarErro("Por favor, informe um e-mail válido.");
            campoEmail.requestFocus();
            return;
        }

        try {
            Usuario usuario = new Usuario(nome, email);
            boolean sucesso = usuarioDAO.salvar(usuario);

            if (sucesso) {
                JOptionPane.showMessageDialog(this,
                    "✅  Usuário cadastrado com sucesso!\nID gerado: " + usuario.getId(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparCampos();
                carregarTabela();
            }

        } catch (RuntimeException ex) {
            mostrarErro(ex.getMessage());
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0); // limpa a tabela
        try {
            List<Usuario> usuarios = usuarioDAO.listarTodos();
            for (Usuario u : usuarios) {
                modeloTabela.addRow(new Object[]{u.getId(), u.getNome(), u.getEmail()});
            }
        } catch (RuntimeException ex) {
            mostrarErro("Não foi possível carregar os usuários:\n" + ex.getMessage());
        }
    }

    private void limparCampos() {
        campoNome.setText("");
        campoEmail.setText("");
        campoNome.requestFocus();
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(COR_TEXTO);
        label.setPreferredSize(new Dimension(70, 36));
        return label;
    }

    private JTextField criarCampoTexto(String placeholder) {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setPreferredSize(new Dimension(380, 36));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COR_BORDA),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        campo.setForeground(Color.GRAY);
        campo.setText(placeholder);

        // Comportamento de placeholder
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (campo.getText().equals(placeholder)) {
                    campo.setText("");
                    campo.setForeground(COR_TEXTO);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (campo.getText().isEmpty()) {
                    campo.setText(placeholder);
                    campo.setForeground(Color.GRAY);
                }
            }
        });

        return campo;
    }

    private JButton criarBotao(String texto, Color fundo, Color corTexto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(fundo);
        btn.setForeground(corTexto);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 38));
        return btn;
    }

    public static void main(String[] args) {
        // Usa o tema visual do sistema operacional
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new TelaCadastro().setVisible(true));
    }
}
