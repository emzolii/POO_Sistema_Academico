package view;

import dao.DisciplinaDAO;
import dao.ProfessorDAO;
import dao.SalaDAO;
import modelo.Disciplina;
import modelo.RegistroDuplicadoException;
import modelo.SalaSemCapacidadeException;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PainelDisciplinas extends JPanel {
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();
    private final SalaDAO salaDAO = new SalaDAO();
    private final CardLayout subCards = new CardLayout();
    private final JPanel container = new JPanel(subCards);

    private JTextField cadCodigo, cadNome, cadCarga, cadVagas;
    private JTextField atuCodigo, atuNome, atuCarga, atuVagas;
    private Disciplina discEmEdicao;

    private JTextField busCampo;
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private JTextField atrCodDisc, atrIdProf, atrIdSala;

    public PainelDisciplinas() {
        setLayout(new BorderLayout());
        setBackground(EstiloSAR.FUNDO_CLARO);

        container.setBackground(EstiloSAR.FUNDO_CLARO);
        container.add(criarTelaMenu(), "MENU");
        container.add(criarTelaCadastrar(), "CADASTRAR");
        container.add(criarTelaAtualizar(), "ATUALIZAR");
        container.add(criarTelaBuscar(), "BUSCAR");
        container.add(criarTelaAtribuir(), "ATRIBUIR");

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
        JButton btnAtribuir = EstiloSAR.criarBotaoMenu("Atribuir Professor e Sala");

        btnCadastrar.addActionListener(e -> {
            cadCodigo.setText("");
            cadNome.setText("");
            cadCarga.setText("");
            cadVagas.setText("");
            subCards.show(container, "CADASTRAR");
        });
        btnAtualizar.addActionListener(e -> {
            discEmEdicao = null;
            atuCodigo.setText("");
            atuNome.setText("");
            atuCarga.setText("");
            atuVagas.setText("");
            subCards.show(container, "ATUALIZAR");
        });
        btnBuscar.addActionListener(e -> {
            carregarTabela("");
            subCards.show(container, "BUSCAR");
        });
        btnAtribuir.addActionListener(e -> {
            atrCodDisc.setText("");
            atrIdProf.setText("");
            atrIdSala.setText("");
            subCards.show(container, "ATRIBUIR");
        });

        grid.add(btnCadastrar);
        grid.add(btnAtualizar);
        grid.add(btnBuscar);
        grid.add(btnAtribuir);

        painel.add(grid);
        return painel;
    }

    private JPanel criarTelaCadastrar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JLabel titulo = new JLabel("Disciplinas → Cadastrar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 16, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(24, 0, 24, 0));

        cadCodigo = EstiloSAR.criarCampoTexto(12);
        cadNome = EstiloSAR.criarCampoTexto(20);
        cadCarga = EstiloSAR.criarCampoTexto(12);
        cadVagas = EstiloSAR.criarCampoTexto(12);

        form.add(EstiloSAR.criarLabel("Código:"));
        form.add(cadCodigo);
        form.add(EstiloSAR.criarLabel("Nome:"));
        form.add(cadNome);
        form.add(EstiloSAR.criarLabel("Carga Horária (h):"));
        form.add(cadCarga);
        form.add(EstiloSAR.criarLabel("Vagas:"));
        form.add(cadVagas);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> salvarDisciplina());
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
        JLabel titulo = new JLabel("Disciplinas → Atualizar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        atuCodigo = EstiloSAR.criarCampoTexto(10);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar por Código");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barra.add(EstiloSAR.criarLabel("Código:"));
        barra.add(atuCodigo);
        barra.add(btnBuscar);
        topo.add(barra, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 16, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));
        atuNome = EstiloSAR.criarCampoTexto(20);
        atuCarga = EstiloSAR.criarCampoTexto(12);
        atuVagas = EstiloSAR.criarCampoTexto(12);
        form.add(EstiloSAR.criarLabel("Nome:"));
        form.add(atuNome);
        form.add(EstiloSAR.criarLabel("Carga Horária:"));
        form.add(atuCarga);
        form.add(EstiloSAR.criarLabel("Vagas:"));
        form.add(atuVagas);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> atualizarDisciplina());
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
        JLabel titulo = new JLabel("Disciplinas → Buscar");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        topo.add(titulo, BorderLayout.NORTH);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        busCampo = EstiloSAR.criarCampoTexto(22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(EstiloSAR.criarLabel("Buscar disciplinas:"));
        barra.add(busCampo);
        barra.add(btnFiltrar);
        topo.add(barra, BorderLayout.CENTER);
        painel.add(topo, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"Código", "Nome", "Vagas Disp.", "Professor", "Sala"}, 0) {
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

    private JPanel criarTelaAtribuir() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 60, 24, 60));

        JLabel titulo = new JLabel("Disciplinas → Atribuir Professor e Sala");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 16, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(30, 0, 30, 0));

        atrCodDisc = EstiloSAR.criarCampoTexto(12);
        atrIdProf = EstiloSAR.criarCampoTexto(12);
        atrIdSala = EstiloSAR.criarCampoTexto(12);

        form.add(EstiloSAR.criarLabel("Código da Disciplina:"));
        form.add(atrCodDisc);
        form.add(EstiloSAR.criarLabel("ID do Professor:"));
        form.add(atrIdProf);
        form.add(EstiloSAR.criarLabel("ID da Sala:"));
        form.add(atrIdSala);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(EstiloSAR.FUNDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");
        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> atribuirProfessorESala());
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private void salvarDisciplina() {
        try {
            int codigo = Integer.parseInt(cadCodigo.getText().trim());
            String nome = cadNome.getText().trim();
            int carga = Integer.parseInt(cadCarga.getText().trim());
            int vagas = Integer.parseInt(cadVagas.getText().trim());
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o nome da disciplina.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            disciplinaDAO.salvar(new Disciplina(codigo, nome, carga, vagas));
            JOptionPane.showMessageDialog(this, "Disciplina cadastrada!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Código, Carga Horária e Vagas devem ser inteiros.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (RegistroDuplicadoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarParaAtualizar() {
        try {
            int cod = Integer.parseInt(atuCodigo.getText().trim());
            discEmEdicao = disciplinaDAO.buscarPorCodigo(cod);
            if (discEmEdicao == null) {
                JOptionPane.showMessageDialog(this, "Disciplina não encontrada.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            atuNome.setText(discEmEdicao.getNome());
            atuCarga.setText(String.valueOf(discEmEdicao.getCargaHoraria()));
            atuVagas.setText(String.valueOf(discEmEdicao.getVagas()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um código válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarDisciplina() {
        if (discEmEdicao == null) {
            JOptionPane.showMessageDialog(this, "Busque uma disciplina primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            discEmEdicao.setNome(atuNome.getText().trim());
            discEmEdicao.setCargaHoraria(Integer.parseInt(atuCarga.getText().trim()));
            discEmEdicao.setVagas(Integer.parseInt(atuVagas.getText().trim()));
            disciplinaDAO.atualizar(discEmEdicao);
            JOptionPane.showMessageDialog(this, "Disciplina atualizada!");
            mostrarMenu();
        } catch (NumberFormatException | SalaSemCapacidadeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela(String filtro) {
        modeloTabela.setRowCount(0);
        String termo = filtro.toLowerCase();
        for (Disciplina d : disciplinaDAO.listarTodas()) {
            if (termo.isEmpty() || d.getNome().toLowerCase().contains(termo)) {
                String prof = d.getProfessor() != null ? d.getProfessor().getNome() : "-";
                String sala = d.getSala() != null ? (d.getSala().getBloco() + "-" + d.getSala().getNumero()) : "-";
                modeloTabela.addRow(new Object[]{d.getCodigo(), d.getNome(), d.getVagasDisponiveis() + "/" + d.getVagas(), prof, sala});
            }
        }
    }

    private void removerSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma disciplina.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cod = (int) modeloTabela.getValueAt(linha, 0);
        disciplinaDAO.remover(cod);
        carregarTabela(busCampo.getText().trim());
        JOptionPane.showMessageDialog(this, "Disciplina removida.");
    }

    private void atribuirProfessorESala() {
        try {
            int cod = Integer.parseInt(atrCodDisc.getText().trim());
            int idProf = Integer.parseInt(atrIdProf.getText().trim());
            int idSala = Integer.parseInt(atrIdSala.getText().trim());

            if (professorDAO.buscarPorId(idProf) == null || salaDAO.buscarPorId(idSala) == null) {
                JOptionPane.showMessageDialog(this, "Professor ou Sala não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            disciplinaDAO.atribuirProfessorESala(cod, idProf, idSala);
            JOptionPane.showMessageDialog(this, "Professor e sala atribuídos com sucesso!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe números inteiros válidos.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SalaSemCapacidadeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Capacidade Insuficiente", JOptionPane.ERROR_MESSAGE);
        }
    }
}
