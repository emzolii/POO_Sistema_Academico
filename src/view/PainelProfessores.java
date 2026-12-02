package view;

import dao.ProfessorDAO;
import modelo.Professor;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PainelProfessores extends JPanel {
    private final ProfessorDAO professorDAO = new ProfessorDAO();
    private final CardLayout subCards = new CardLayout();
    private final JPanel container = new JPanel(subCards);

    private JTextField cadNome, cadDepto;
    private JTextField atuId, atuNome, atuDepto;
    private Professor profEmEdicao;

    private JTextField busCampo;
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public PainelProfessores() {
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
            cadNome.setText("");
            cadDepto.setText("");
            subCards.show(container, "CADASTRAR");
        });
        btnAtualizar.addActionListener(e -> {
            profEmEdicao = null;
            atuId.setText("");
            atuNome.setText("");
            atuDepto.setText("");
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
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JLabel titulo = new JLabel("Professores → Cadastrar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 16, 20));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(40, 0, 40, 0));

        cadNome = EstiloSAR.criarCampoTexto(20);
        cadDepto = EstiloSAR.criarCampoTexto(20);

        form.add(EstiloSAR.criarLabel("Nome:"));
        form.add(cadNome);
        form.add(EstiloSAR.criarLabel("Departamento:"));
        form.add(cadDepto);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");

        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> salvarProfessor());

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

        JLabel titulo = new JLabel("Professores → Atualizar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        atuId = EstiloSAR.criarCampoTexto(10);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar por ID");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barra.add(EstiloSAR.criarLabel("ID do professor:"));
        barra.add(atuId);
        barra.add(btnBuscar);
        topo.add(barra, BorderLayout.CENTER);

        painel.add(topo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 16, 20));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(24, 0, 24, 0));

        atuNome = EstiloSAR.criarCampoTexto(20);
        atuDepto = EstiloSAR.criarCampoTexto(20);

        form.add(EstiloSAR.criarLabel("Nome:"));
        form.add(atuNome);
        form.add(EstiloSAR.criarLabel("Departamento:"));
        form.add(atuDepto);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");

        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> atualizarProfessor());

        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        painel.add(botoes, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarTelaBuscar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 32, 20, 32));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBackground(EstiloSAR.FUNDO_CLARO);

        JLabel titulo = new JLabel("Professores → Buscar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        busCampo = EstiloSAR.criarCampoTexto(22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(EstiloSAR.criarLabel("Buscar professores:"));
        barra.add(busCampo);
        barra.add(btnFiltrar);
        topo.add(barra, BorderLayout.CENTER);

        painel.add(topo, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Departamento", "Nome", "Disciplinas Ministradas"}, 0) {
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
        JButton btnRemover = EstiloSAR.criarBotaoPerigo("Remover Selecionado");

        btnVoltar.addActionListener(e -> mostrarMenu());
        btnRemover.addActionListener(e -> removerSelecionado());

        rodape.add(btnVoltar);
        rodape.add(btnRemover);
        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    private void salvarProfessor() {
        String nome = cadNome.getText().trim();
        String depto = cadDepto.getText().trim();
        if (nome.isEmpty() || depto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha nome e departamento.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Professor p = new Professor(nome, depto);
        professorDAO.salvar(p);
        JOptionPane.showMessageDialog(this, "Professor cadastrado com sucesso! (ID: " + p.getId() + ")");
        mostrarMenu();
    }

    private void buscarParaAtualizar() {
        try {
            int id = Integer.parseInt(atuId.getText().trim());
            profEmEdicao = professorDAO.buscarPorId(id);
            if (profEmEdicao == null) {
                JOptionPane.showMessageDialog(this, "Professor não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            atuNome.setText(profEmEdicao.getNome());
            atuDepto.setText(profEmEdicao.getDepartamento());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um ID válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarProfessor() {
        if (profEmEdicao == null) {
            JOptionPane.showMessageDialog(this, "Busque um professor primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        profEmEdicao.setNome(atuNome.getText().trim());
        profEmEdicao.setDepartamento(atuDepto.getText().trim());
        professorDAO.atualizar(profEmEdicao);
        JOptionPane.showMessageDialog(this, "Professor atualizado com sucesso!");
        mostrarMenu();
    }

    private void carregarTabela(String filtro) {
        modeloTabela.setRowCount(0);
        String termo = filtro.toLowerCase();
        for (Professor p : professorDAO.listarTodos()) {
            if (termo.isEmpty() || p.getNome().toLowerCase().contains(termo) || p.getDepartamento().toLowerCase().contains(termo)) {
                int qtd = professorDAO.contarDisciplinasMinistradas(p.getId());
                modeloTabela.addRow(new Object[]{p.getId(), p.getDepartamento(), p.getNome(), qtd});
            }
        }
    }

    private void removerSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um professor na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        professorDAO.remover(id);
        carregarTabela(busCampo.getText().trim());
        JOptionPane.showMessageDialog(this, "Professor removido.");
    }
}
