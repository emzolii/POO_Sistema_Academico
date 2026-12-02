package view;

import dao.SalaDAO;
import modelo.Sala;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PainelSalas extends JPanel {
    private final SalaDAO salaDAO = new SalaDAO();
    private final CardLayout subCards = new CardLayout();
    private final JPanel container = new JPanel(subCards);

    private JTextField cadBloco, cadNumero, cadCapacidade;
    private JTextField atuId, atuBloco, atuNumero, atuCapacidade;
    private Sala salaEmEdicao;

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public PainelSalas() {
        setLayout(new BorderLayout());
        setBackground(EstiloSAR.FUNDO_CLARO);

        container.setBackground(EstiloSAR.FUNDO_CLARO);
        container.add(criarTelaMenu(), "MENU");
        container.add(criarTelaCadastrar(), "CADASTRAR");
        container.add(criarTelaAtualizar(), "ATUALIZAR");
        container.add(criarTelaBuscar(), "BUSCAR");

        add(container, BorderLayout.CENTER);
        mostrarMenu();
    }

    public void mostrarMenu() {
        subCards.show(container, "MENU");
    }

    private JPanel criarTelaMenu() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(EstiloSAR.FUNDO_CLARO);

        JPanel grid = new JPanel(new GridLayout(2, 2, 24, 24));
        grid.setBackground(EstiloSAR.FUNDO_CLARO);

        JButton btnCadastrar = EstiloSAR.criarBotaoMenu("Cadastrar");
        JButton btnAtualizar = EstiloSAR.criarBotaoMenu("Atualizar");
        JButton btnBuscar = EstiloSAR.criarBotaoMenu("Buscar");

        btnCadastrar.addActionListener(e -> {
            cadBloco.setText("");
            cadNumero.setText("");
            cadCapacidade.setText("");
            subCards.show(container, "CADASTRAR");
        });
        btnAtualizar.addActionListener(e -> {
            salaEmEdicao = null;
            atuId.setText("");
            atuBloco.setText("");
            atuNumero.setText("");
            atuCapacidade.setText("");
            subCards.show(container, "ATUALIZAR");
        });
        btnBuscar.addActionListener(e -> {
            carregarTabela();
            subCards.show(container, "BUSCAR");
        });

        grid.add(btnCadastrar);
        grid.add(btnAtualizar);
        grid.add(btnBuscar);
        grid.add(new JLabel());

        painel.add(grid);
        return painel;
    }

    private JPanel criarTelaCadastrar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JLabel titulo = new JLabel("Salas → Cadastrar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 16, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(30, 0, 30, 0));

        cadBloco = EstiloSAR.criarCampoTexto(8);
        cadNumero = EstiloSAR.criarCampoTexto(10);
        cadCapacidade = EstiloSAR.criarCampoTexto(10);

        form.add(EstiloSAR.criarLabel("Bloco (ex: B):"));
        form.add(cadBloco);
        form.add(EstiloSAR.criarLabel("Número:"));
        form.add(cadNumero);
        form.add(EstiloSAR.criarLabel("Capacidade:"));
        form.add(cadCapacidade);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> salvarSala());
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarTelaAtualizar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBackground(EstiloSAR.FUNDO_CLARO);
        JLabel titulo = new JLabel("Salas → Atualizar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        atuId = EstiloSAR.criarCampoTexto(10);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar por ID");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barra.add(EstiloSAR.criarLabel("ID da Sala:"));
        barra.add(atuId);
        barra.add(btnBuscar);
        topo.add(barra, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 16, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));
        atuBloco = EstiloSAR.criarCampoTexto(8);
        atuNumero = EstiloSAR.criarCampoTexto(10);
        atuCapacidade = EstiloSAR.criarCampoTexto(10);
        form.add(EstiloSAR.criarLabel("Bloco:"));
        form.add(atuBloco);
        form.add(EstiloSAR.criarLabel("Número:"));
        form.add(atuNumero);
        form.add(EstiloSAR.criarLabel("Capacidade:"));
        form.add(atuCapacidade);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> atualizarSala());
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarTelaBuscar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 32, 20, 32));

        JLabel titulo = new JLabel("Salas → Listar / Buscar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Bloco", "Número", "Capacidade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        EstiloSAR.estilizarTabela(tabela);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rodape.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnVoltar = EstiloSAR.criarBotaoCancelar("Voltar");
        JButton btnRemover = EstiloSAR.criarBotaoPerigo("Remover Selecionada");
        btnVoltar.addActionListener(e -> mostrarMenu());
        btnRemover.addActionListener(e -> removerSelecionada());
        rodape.add(btnVoltar);
        rodape.add(btnRemover);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private void salvarSala() {
        try {
            String blocoStr = cadBloco.getText().trim();
            if (blocoStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o bloco.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            char bloco = blocoStr.charAt(0);
            int numero = Integer.parseInt(cadNumero.getText().trim());
            int cap = Integer.parseInt(cadCapacidade.getText().trim());
            Sala s = new Sala(bloco, numero, cap);
            salaDAO.salvar(s);
            JOptionPane.showMessageDialog(this, "Sala cadastrada! (ID: " + s.getId() + ")");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Número e Capacidade devem ser inteiros.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarParaAtualizar() {
        try {
            int id = Integer.parseInt(atuId.getText().trim());
            salaEmEdicao = salaDAO.buscarPorId(id);
            if (salaEmEdicao == null) {
                JOptionPane.showMessageDialog(this, "Sala não encontrada.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            atuBloco.setText(String.valueOf(salaEmEdicao.getBloco()));
            atuNumero.setText(String.valueOf(salaEmEdicao.getNumero()));
            atuCapacidade.setText(String.valueOf(salaEmEdicao.getCapacidade()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um ID válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarSala() {
        if (salaEmEdicao == null) {
            JOptionPane.showMessageDialog(this, "Busque uma sala primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            salaEmEdicao.setBloco(atuBloco.getText().trim().charAt(0));
            salaEmEdicao.setNumero(Integer.parseInt(atuNumero.getText().trim()));
            salaEmEdicao.setCapacidade(Integer.parseInt(atuCapacidade.getText().trim()));
            salaDAO.atualizar(salaEmEdicao);
            JOptionPane.showMessageDialog(this, "Sala atualizada!");
            mostrarMenu();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dados inválidos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Sala s : salaDAO.listarTodas()) {
            modeloTabela.addRow(new Object[]{s.getId(), s.getBloco(), s.getNumero(), s.getCapacidade()});
        }
    }

    private void removerSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma sala.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        salaDAO.remover(id);
        carregarTabela();
        JOptionPane.showMessageDialog(this, "Sala removida.");
    }
}
