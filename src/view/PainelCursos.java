package view;

import dao.CursoDAO;
import dao.DisciplinaDAO;
import modelo.Curso;
import modelo.Disciplina;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PainelCursos extends JPanel {
    private final CursoDAO cursoDAO = new CursoDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final CardLayout subCards = new CardLayout();
    private final JPanel container = new JPanel(subCards);

    private EstiloSAR.CampoPilula cadNome, cadCarga;
    private EstiloSAR.CampoPilula atuId, atuNome, atuCarga;
    private Curso cursoEmEdicao;

    private EstiloSAR.CampoPilula busCampo;
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private EstiloSAR.CampoPilula assocIdCurso, assocCodDisc;

    public PainelCursos() {
        setLayout(new BorderLayout());
        setBackground(EstiloSAR.FUNDO_CLARO);

        container.setBackground(EstiloSAR.FUNDO_CLARO);
        container.add(criarTelaMenu(), "MENU");
        container.add(criarTelaCadastrar(), "CADASTRAR");
        container.add(criarTelaAtualizar(), "ATUALIZAR");
        container.add(criarTelaBuscar(), "BUSCAR");
        container.add(criarTelaAssociar(), "ASSOCIAR");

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
        JButton btnAssociar = EstiloSAR.criarBotaoMenu("Associar Disciplinas");

        btnCadastrar.addActionListener(e -> {
            cadNome.setText("");
            cadCarga.setText("");
            subCards.show(container, "CADASTRAR");
        });
        btnAtualizar.addActionListener(e -> {
            cursoEmEdicao = null;
            atuId.setText("");
            atuNome.setText("");
            atuCarga.setText("");
            subCards.show(container, "ATUALIZAR");
        });
        btnBuscar.addActionListener(e -> {
            carregarTabela("");
            subCards.show(container, "BUSCAR");
        });
        btnAssociar.addActionListener(e -> {
            assocIdCurso.setText("");
            assocCodDisc.setText("");
            subCards.show(container, "ASSOCIAR");
        });

        grid.add(btnCadastrar);
        grid.add(btnAtualizar);
        grid.add(btnBuscar);
        grid.add(btnAssociar);

        painel.add(grid);
        return painel;
    }

    private JPanel criarTelaCadastrar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 48, 24, 48));

        JLabel titulo = new JLabel("Dados do Curso:");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        cadNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        cadCarga = new EstiloSAR.CampoPilula("Carga horária (h):", 12);

        form.add(cadNome);
        form.add(cadCarga);
        for (int i = 0; i < 6; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");

        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> salvarCurso());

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
        atuId = new EstiloSAR.CampoPilula("Buscar curso (ID):", 18);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barra.add(atuId, BorderLayout.CENTER);
        barra.add(btnBuscar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        atuNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        atuCarga = new EstiloSAR.CampoPilula("Carga horária (h):", 12);

        form.add(atuNome);
        form.add(atuCarga);
        for (int i = 0; i < 6; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> atualizarCurso());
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
        busCampo = new EstiloSAR.CampoPilula("Buscar cursos:", 22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(busCampo, BorderLayout.CENTER);
        barra.add(btnFiltrar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Nome", "Carga Horária"}, 0) {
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

    private JPanel criarTelaAssociar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 48, 24, 48));

        JLabel titulo = new JLabel("Associar Disciplina ao Curso:");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        assocIdCurso = new EstiloSAR.CampoPilula("ID do curso:", 12);
        assocCodDisc = new EstiloSAR.CampoPilula("Código da disciplina:", 12);

        form.add(assocIdCurso);
        form.add(assocCodDisc);
        for (int i = 0; i < 6; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Associar");

        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> associarDisciplina());
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private void salvarCurso() {
        try {
            String nome = cadNome.getText().trim();
            int carga = Integer.parseInt(cadCarga.getText().trim());
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o nome do curso.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Curso c = new Curso(0, nome, carga);
            cursoDAO.salvar(c);
            JOptionPane.showMessageDialog(this, "Curso salvo! (ID: " + c.getIdCurso() + ")");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Carga horária deve ser um número inteiro.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void buscarParaAtualizar() {
        try {
            int id = Integer.parseInt(atuId.getText().trim());
            cursoEmEdicao = cursoDAO.buscarPorId(id);
            if (cursoEmEdicao == null) {
                JOptionPane.showMessageDialog(this, "Curso não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            atuNome.setText(cursoEmEdicao.getNome());
            atuCarga.setText(String.valueOf(cursoEmEdicao.getCargaHoraria()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um ID válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarCurso() {
        if (cursoEmEdicao == null) {
            JOptionPane.showMessageDialog(this, "Busque um curso primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nome = atuNome.getText().trim();
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o nome do curso.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cursoEmEdicao.setNome(nome);
            cursoEmEdicao.setCargaHoraria(Integer.parseInt(atuCarga.getText().trim()));
            cursoDAO.atualizar(cursoEmEdicao);
            JOptionPane.showMessageDialog(this, "Curso atualizado!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Carga horária deve ser um número inteiro.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void carregarTabela(String filtro) {
        modeloTabela.setRowCount(0);
        String termo = filtro.toLowerCase();
        for (Curso c : cursoDAO.listarTodos()) {
            if (termo.isEmpty() || c.getNome().toLowerCase().contains(termo)) {
                modeloTabela.addRow(new Object[]{c.getIdCurso(), c.getNome(), c.getCargaHoraria() + "h"});
            }
        }
    }

    private void removerSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um curso na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        cursoDAO.remover(id);
        carregarTabela(busCampo.getText().trim());
        JOptionPane.showMessageDialog(this, "Curso removido! (As disciplinas permanecem no sistema.)");
    }

    private void associarDisciplina() {
        try {
            int idCurso = Integer.parseInt(assocIdCurso.getText().trim());
            int codDisc = Integer.parseInt(assocCodDisc.getText().trim());
            if (cursoDAO.buscarPorId(idCurso) == null) {
                JOptionPane.showMessageDialog(this, "Curso não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Disciplina d = disciplinaDAO.buscarPorCodigo(codDisc);
            if (d == null) {
                JOptionPane.showMessageDialog(this, "Disciplina não encontrada.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            cursoDAO.associarDisciplina(idCurso, codDisc);
            JOptionPane.showMessageDialog(this, "Disciplina '" + d.getNome() + "' associada ao curso!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe números inteiros válidos.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
