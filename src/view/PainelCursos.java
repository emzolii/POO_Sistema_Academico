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

    private JTextField cadNome, cadCarga;
    private JTextField atuId, atuNome, atuCarga;
    private Curso cursoEmEdicao;

    private JTextField busCampo;
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private JTextField assocIdCurso, assocCodDisc;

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

        JPanel grid = new JPanel(new GridLayout(2, 2, 24, 24));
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
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JLabel titulo = new JLabel("Cursos → Cadastrar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 16, 20));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(40, 0, 40, 0));

        cadNome = EstiloSAR.criarCampoTexto(20);
        cadCarga = EstiloSAR.criarCampoTexto(12);

        form.add(EstiloSAR.criarLabel("Nome do curso:"));
        form.add(cadNome);
        form.add(EstiloSAR.criarLabel("Carga Horária (h):"));
        form.add(cadCarga);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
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
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBackground(EstiloSAR.FUNDO_CLARO);
        JLabel titulo = new JLabel("Cursos → Atualizar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        atuId = EstiloSAR.criarCampoTexto(10);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar por ID");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barra.add(EstiloSAR.criarLabel("ID do curso:"));
        barra.add(atuId);
        barra.add(btnBuscar);
        topo.add(barra, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 16, 20));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(24, 0, 24, 0));
        atuNome = EstiloSAR.criarCampoTexto(20);
        atuCarga = EstiloSAR.criarCampoTexto(12);
        form.add(EstiloSAR.criarLabel("Nome:"));
        form.add(atuNome);
        form.add(EstiloSAR.criarLabel("Carga Horária:"));
        form.add(atuCarga);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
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
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 32, 20, 32));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setBackground(EstiloSAR.FUNDO_CLARO);
        JLabel titulo = new JLabel("Cursos → Buscar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        busCampo = EstiloSAR.criarCampoTexto(22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(EstiloSAR.criarLabel("Buscar cursos:"));
        barra.add(busCampo);
        barra.add(btnFiltrar);
        topo.add(barra, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Nome", "Carga Horária"}, 0) {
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

    private JPanel criarTelaAssociar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JLabel titulo = new JLabel("Cursos → Associar Disciplina");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 16, 20));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(40, 0, 40, 0));

        assocIdCurso = EstiloSAR.criarCampoTexto(12);
        assocCodDisc = EstiloSAR.criarCampoTexto(12);

        form.add(EstiloSAR.criarLabel("ID do Curso:"));
        form.add(assocIdCurso);
        form.add(EstiloSAR.criarLabel("Código da Disciplina:"));
        form.add(assocCodDisc);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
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
            cursoEmEdicao.setNome(atuNome.getText().trim());
            cursoEmEdicao.setCargaHoraria(Integer.parseInt(atuCarga.getText().trim()));
            cursoDAO.atualizar(cursoEmEdicao);
            JOptionPane.showMessageDialog(this, "Curso atualizado!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Carga horária inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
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
