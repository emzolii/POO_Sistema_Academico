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

    private EstiloSAR.CampoPilula cadNome, cadDepto;
    private EstiloSAR.CampoPilula atuId, atuNome, atuDepto;
    private Professor profEmEdicao;

    private EstiloSAR.CampoPilula busCampo;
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

        JPanel grid = new JPanel(new GridLayout(2, 2, 32, 28));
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
        painel.setBorder(new EmptyBorder(24, 48, 24, 48));

        JLabel titulo = new JLabel("Dados do Professor:");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        cadNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        cadDepto = new EstiloSAR.CampoPilula("Digite o departamento:", 16);

        form.add(cadNome);
        form.add(cadDepto);
        for (int i = 0; i < 6; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
        painel.setBorder(new EmptyBorder(20, 48, 20, 48));

        JPanel barraBusca = new JPanel(new BorderLayout(12, 0));
        barraBusca.setBackground(EstiloSAR.FUNDO_CLARO);
        atuId = new EstiloSAR.CampoPilula("Buscar professor (ID):", 18);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barraBusca.add(atuId, BorderLayout.CENTER);
        barraBusca.add(btnBuscar, BorderLayout.EAST);
        painel.add(barraBusca, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        atuNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        atuDepto = new EstiloSAR.CampoPilula("Digite o departamento:", 16);

        form.add(atuNome);
        form.add(atuDepto);
        for (int i = 0; i < 6; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
        JPanel painel = new JPanel(new BorderLayout(10, 12));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 36, 20, 36));

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        busCampo = new EstiloSAR.CampoPilula("Buscar professores:", 22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(busCampo, BorderLayout.CENTER);
        barra.add(btnFiltrar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Departamento", "Nome", "Disciplinas Ministradas"}, 0) {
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
        JButton btnRemover = EstiloSAR.criarBotaoPerigo("Remover Selecionado");

        btnVoltar.addActionListener(e -> mostrarMenu());
        btnRemover.addActionListener(e -> removerSelecionado());

        rodape.add(btnVoltar);
        rodape.add(btnRemover);
        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    private void salvarProfessor() {
        try {
            String nome = EstiloSAR.validarTextoSemNumeros(cadNome.getText(), "Nome");
            String depto = EstiloSAR.validarTextoSemNumeros(cadDepto.getText(), "Departamento");
            Professor p = new Professor(nome, depto);
            professorDAO.salvar(p);
            JOptionPane.showMessageDialog(this, "Professor cadastrado com sucesso! (ID: " + p.getId() + ")");
            mostrarMenu();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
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
        try {
            String nome = EstiloSAR.validarTextoSemNumeros(atuNome.getText(), "Nome");
            String depto = EstiloSAR.validarTextoSemNumeros(atuDepto.getText(), "Departamento");
            profEmEdicao.setNome(nome);
            profEmEdicao.setDepartamento(depto);
            professorDAO.atualizar(profEmEdicao);
            JOptionPane.showMessageDialog(this, "Professor atualizado com sucesso!");
            mostrarMenu();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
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
