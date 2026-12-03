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

    private EstiloSAR.CampoPilula cadBloco, cadNumero, cadCapacidade;
    private EstiloSAR.CampoPilula atuId, atuBloco, atuNumero, atuCapacidade;
    private Sala salaEmEdicao;

    private EstiloSAR.CampoPilula busCampo;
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

        JPanel grid = new JPanel(new GridLayout(2, 2, 32, 28));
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
            carregarTabela("");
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
        painel.setBorder(new EmptyBorder(24, 48, 24, 48));

        JLabel titulo = new JLabel("Dados da Sala:");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        cadBloco = new EstiloSAR.CampoPilula("Digite o bloco (ex: B):", 8);
        cadNumero = new EstiloSAR.CampoPilula("Digite o número:", 10);
        cadCapacidade = new EstiloSAR.CampoPilula("Capacidade da sala:", 10);

        form.add(cadBloco);
        form.add(cadNumero);
        form.add(cadCapacidade);
        for (int i = 0; i < 5; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
        painel.setBorder(new EmptyBorder(20, 48, 20, 48));

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        atuId = new EstiloSAR.CampoPilula("Buscar sala (ID):", 18);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barra.add(atuId, BorderLayout.CENTER);
        barra.add(btnBuscar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        atuBloco = new EstiloSAR.CampoPilula("Digite o bloco:", 8);
        atuNumero = new EstiloSAR.CampoPilula("Digite o número:", 10);
        atuCapacidade = new EstiloSAR.CampoPilula("Capacidade da sala:", 10);

        form.add(atuBloco);
        form.add(atuNumero);
        form.add(atuCapacidade);
        for (int i = 0; i < 5; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
        JPanel painel = new JPanel(new BorderLayout(10, 12));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 36, 20, 36));

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        busCampo = new EstiloSAR.CampoPilula("Buscar salas (bloco):", 22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(busCampo, BorderLayout.CENTER);
        barra.add(btnFiltrar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Bloco", "Número", "Capacidade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        EstiloSAR.estilizarTabela(tabela);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
            String blocoStr = EstiloSAR.validarTextoSemNumeros(cadBloco.getText(), "Bloco");
            if (blocoStr.length() != 1) {
                throw new IllegalArgumentException("O bloco deve ser apenas 1 letra (ex: B).");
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
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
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
            String blocoStr = EstiloSAR.validarTextoSemNumeros(atuBloco.getText(), "Bloco");
            if (blocoStr.length() != 1) {
                throw new IllegalArgumentException("O bloco deve ser apenas 1 letra (ex: B).");
            }
            salaEmEdicao.setBloco(blocoStr.charAt(0));
            salaEmEdicao.setNumero(Integer.parseInt(atuNumero.getText().trim()));
            salaEmEdicao.setCapacidade(Integer.parseInt(atuCapacidade.getText().trim()));
            salaDAO.atualizar(salaEmEdicao);
            JOptionPane.showMessageDialog(this, "Sala atualizada!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Número e Capacidade devem ser inteiros.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela(String filtro) {
        modeloTabela.setRowCount(0);
        String termo = filtro.toLowerCase();
        for (Sala s : salaDAO.listarTodas()) {
            String desc = s.getBloco() + "-" + s.getNumero();
            if (termo.isEmpty() || desc.toLowerCase().contains(termo)) {
                modeloTabela.addRow(new Object[]{s.getId(), s.getBloco(), s.getNumero(), s.getCapacidade()});
            }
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
        carregarTabela(busCampo.getText().trim());
        JOptionPane.showMessageDialog(this, "Sala removida.");
    }
}
