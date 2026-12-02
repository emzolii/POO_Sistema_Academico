package view;

import dao.AlunoDAO;
import dao.DisciplinaDAO;
import dao.MatriculaDAO;
import modelo.Aluno;
import modelo.Disciplina;
import modelo.Matricula;
import modelo.MatriculaDuplicadaException;
import modelo.SalaSemCapacidadeException;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PainelMatriculas extends JPanel {
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final MatriculaDAO matriculaDAO = new MatriculaDAO();
    private final CardLayout subCards = new CardLayout();
    private final JPanel container = new JPanel(subCards);

    // Matricular
    private JComboBox<String> matSemestre;
    private JTextField matCodDisc, matNumAluno;

    // Atualizar notas (RF3.8 extra)
    private JTextField atuCodDisc;
    private DefaultTableModel modNotas;
    private JTable tabNotas;
    private List<Matricula> matriculasDisciplinaAtual;

    // Buscar Matrícula (RF3.5)
    private JTextField busNumAluno;
    private DefaultTableModel modBusca;
    private JTable tabBusca;

    public PainelMatriculas() {
        setLayout(new BorderLayout());
        setBackground(EstiloSAR.FUNDO_CLARO);

        container.setBackground(EstiloSAR.FUNDO_CLARO);
        container.add(criarTelaMenu(), "MENU");
        container.add(criarTelaMatricular(), "MATRICULAR");
        container.add(criarTelaAtualizarNotas(), "ATUALIZAR");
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

        JButton btnBuscar = EstiloSAR.criarBotaoMenu("Buscar Matrícula");
        JButton btnMatricular = EstiloSAR.criarBotaoMenu("Matricular");
        JButton btnAtualizar = EstiloSAR.criarBotaoMenu("Atualizar (Notas)");

        btnBuscar.addActionListener(e -> {
            busNumAluno.setText("");
            modBusca.setRowCount(0);
            subCards.show(container, "BUSCAR");
        });
        btnMatricular.addActionListener(e -> {
            matCodDisc.setText("");
            matNumAluno.setText("");
            subCards.show(container, "MATRICULAR");
        });
        btnAtualizar.addActionListener(e -> {
            atuCodDisc.setText("");
            modNotas.setRowCount(0);
            subCards.show(container, "ATUALIZAR");
        });

        grid.add(btnBuscar);
        grid.add(btnMatricular);
        grid.add(btnAtualizar);
        grid.add(new JLabel());

        painel.add(grid);
        return painel;
    }

    private JPanel criarTelaMatricular() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JLabel titulo = new JLabel("Matrículas → Matricular");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 16, 20));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(30, 0, 30, 0));

        matSemestre = new JComboBox<>(new String[]{"2026.1", "2026.2", "2027.1"});
        matSemestre.setEditable(true);
        matSemestre.setFont(EstiloSAR.FONTE_TEXTO);
        matCodDisc = EstiloSAR.criarCampoTexto(16);
        matNumAluno = EstiloSAR.criarCampoTexto(16);

        form.add(EstiloSAR.criarLabel("Selecione o semestre:"));
        form.add(matSemestre);
        form.add(EstiloSAR.criarLabel("Código da disciplina:"));
        form.add(matCodDisc);
        form.add(EstiloSAR.criarLabel("Matrícula do aluno:"));
        form.add(matNumAluno);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> realizarMatricula());
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        painel.add(botoes, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarTelaAtualizarNotas() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 32, 20, 32));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBackground(EstiloSAR.FUNDO_CLARO);
        JLabel titulo = new JLabel("Matrículas → Lançar Notas e Situação");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        atuCodDisc = EstiloSAR.criarCampoTexto(12);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar Disciplina");
        btnBuscar.addActionListener(e -> carregarNotasDisciplina());
        barra.add(EstiloSAR.criarLabel("Código da disciplina:"));
        barra.add(atuCodDisc);
        barra.add(btnBuscar);
        topo.add(barra, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        modNotas = new DefaultTableModel(new Object[]{"Matrícula", "Nome", "Semestre", "Nota 1", "Nota 2", "Média", "Situação"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3 || column == 4;
            }
        };
        tabNotas = new JTable(modNotas);
        EstiloSAR.estilizarTabela(tabNotas);
        painel.add(new JScrollPane(tabNotas), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rodape.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar Notas");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> salvarNotas());
        rodape.add(btnCancelar);
        rodape.add(btnSalvar);
        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarTelaBuscar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 32, 20, 32));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBackground(EstiloSAR.FUNDO_CLARO);
        JLabel titulo = new JLabel("Matrículas → Buscar por Aluno");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        busNumAluno = EstiloSAR.criarCampoTexto(14);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnBuscar.addActionListener(e -> buscarMatriculasAluno());
        barra.add(EstiloSAR.criarLabel("Matrícula do aluno:"));
        barra.add(busNumAluno);
        barra.add(btnBuscar);
        topo.add(barra, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        modBusca = new DefaultTableModel(new Object[]{"Código", "Disciplina", "Semestre", "Média", "Situação"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabBusca = new JTable(modBusca);
        EstiloSAR.estilizarTabela(tabBusca);
        painel.add(new JScrollPane(tabBusca), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rodape.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnVoltar = EstiloSAR.criarBotaoCancelar("Voltar");
        btnVoltar.addActionListener(e -> mostrarMenu());
        rodape.add(btnVoltar);
        painel.add(rodape, BorderLayout.SOUTH);

        return painel;
    }

    private void realizarMatricula() {
        try {
            String semestre = String.valueOf(matSemestre.getSelectedItem()).trim();
            int codDisc = Integer.parseInt(matCodDisc.getText().trim());
            int numMat = Integer.parseInt(matNumAluno.getText().trim());

            Aluno aluno = alunoDAO.buscarPorMatricula(numMat);
            if (aluno == null) {
                JOptionPane.showMessageDialog(this, "Aluno não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Disciplina disc = disciplinaDAO.buscarPorCodigo(codDisc);
            if (disc == null) {
                JOptionPane.showMessageDialog(this, "Disciplina não encontrada.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            matriculaDAO.matricular(new Matricula(aluno, disc, semestre));
            JOptionPane.showMessageDialog(this, "Matrícula realizada com sucesso!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Código e Matrícula devem ser números inteiros.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (MatriculaDuplicadaException | SalaSemCapacidadeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Regra de Matrícula", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarNotasDisciplina() {
        try {
            int cod = Integer.parseInt(atuCodDisc.getText().trim());
            matriculasDisciplinaAtual = matriculaDAO.listarPorDisciplina(cod);
            modNotas.setRowCount(0);
            for (Matricula m : matriculasDisciplinaAtual) {
                modNotas.addRow(new Object[]{
                    m.getAluno().getMatricula(),
                    m.getAluno().getNome(),
                    m.getSemestre(),
                    m.getNota01(),
                    m.getNota02(),
                    m.getMedia(),
                    m.getSituacao()
                });
            }
            if (matriculasDisciplinaAtual.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhuma matrícula encontrada para esta disciplina.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um código válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarNotas() {
        if (matriculasDisciplinaAtual == null || matriculasDisciplinaAtual.isEmpty()) {
            return;
        }
        if (tabNotas.isEditing()) {
            tabNotas.getCellEditor().stopCellEditing();
        }
        try {
            for (int i = 0; i < matriculasDisciplinaAtual.size(); i++) {
                Matricula m = matriculasDisciplinaAtual.get(i);
                double n1 = Double.parseDouble(modNotas.getValueAt(i, 3).toString());
                double n2 = Double.parseDouble(modNotas.getValueAt(i, 4).toString());
                m.setNota01(n1);
                m.setNota02(n2);
                matriculaDAO.atualizarNotasESituacao(m);
            }
            carregarNotasDisciplina();
            JOptionPane.showMessageDialog(this, "Notas e situações atualizadas no banco!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Digite apenas números válidos para as notas.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarMatriculasAluno() {
        try {
            int numMat = Integer.parseInt(busNumAluno.getText().trim());
            Aluno aluno = alunoDAO.buscarPorMatricula(numMat);
            if (aluno == null) {
                JOptionPane.showMessageDialog(this, "Aluno não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            modBusca.setRowCount(0);
            for (Matricula m : matriculaDAO.listarPorAluno(aluno.getId())) {
                modBusca.addRow(new Object[]{
                    m.getDisciplina().getCodigo(),
                    m.getDisciplina().getNome(),
                    m.getSemestre(),
                    m.getMedia(),
                    m.getSituacao()
                });
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um número de matrícula válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
