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

    private EstiloSAR.CampoPilula cadCodigo, cadNome, cadCarga, cadVagas;
    private EstiloSAR.CampoPilula atuCodigo, atuNome, atuCarga, atuVagas;
    private Disciplina discEmEdicao;

    private EstiloSAR.CampoPilula busCampo;
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private EstiloSAR.CampoPilula atrCodDisc, atrIdProf, atrIdSala;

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

        JPanel grid = new JPanel(new GridLayout(2, 2, 32, 28));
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
        painel.setBorder(new EmptyBorder(24, 48, 24, 48));

        JLabel titulo = new JLabel("Dados da Disciplina:");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        cadCodigo = new EstiloSAR.CampoPilula("Digite o código:", 12);
        cadNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        cadCarga = new EstiloSAR.CampoPilula("Carga horária (h):", 12);
        cadVagas = new EstiloSAR.CampoPilula("Quantidade de vagas:", 12);

        form.add(cadCodigo);
        form.add(cadNome);
        form.add(cadCarga);
        form.add(cadVagas);
        for (int i = 0; i < 4; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
        painel.setBorder(new EmptyBorder(20, 48, 20, 48));

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        atuCodigo = new EstiloSAR.CampoPilula("Buscar disciplina (código):", 18);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barra.add(atuCodigo, BorderLayout.CENTER);
        barra.add(btnBuscar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        atuNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        atuCarga = new EstiloSAR.CampoPilula("Carga horária (h):", 12);
        atuVagas = new EstiloSAR.CampoPilula("Quantidade de vagas:", 12);

        form.add(atuNome);
        form.add(atuCarga);
        form.add(atuVagas);
        for (int i = 0; i < 5; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
        JPanel painel = new JPanel(new BorderLayout(10, 12));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(20, 36, 20, 36));

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setBackground(EstiloSAR.FUNDO_CLARO);
        busCampo = new EstiloSAR.CampoPilula("Buscar disciplinas:", 22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(busCampo, BorderLayout.CENTER);
        barra.add(btnFiltrar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"Código", "Nome", "Vagas Disp.", "Professor", "Sala"}, 0) {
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

    private JPanel criarTelaAtribuir() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 48, 24, 48));

        JLabel titulo = new JLabel("Atribuir Professor e Sala:");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        atrCodDisc = new EstiloSAR.CampoPilula("Código da disciplina:", 12);
        atrIdProf = new EstiloSAR.CampoPilula("ID do professor:", 12);
        atrIdSala = new EstiloSAR.CampoPilula("ID da sala:", 12);

        form.add(atrCodDisc);
        form.add(atrIdProf);
        form.add(atrIdSala);
        for (int i = 0; i < 5; i++) {
            form.add(new JLabel());
        }

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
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
            int codigo = EstiloSAR.validarPositivo(Integer.parseInt(cadCodigo.getText().trim()), "Código");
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
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (RegistroDuplicadoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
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
            String nome = atuNome.getText().trim();
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o nome da disciplina.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            discEmEdicao.setNome(nome);
            discEmEdicao.setCargaHoraria(Integer.parseInt(atuCarga.getText().trim()));
            discEmEdicao.setVagas(Integer.parseInt(atuVagas.getText().trim()));
            disciplinaDAO.atualizar(discEmEdicao);
            JOptionPane.showMessageDialog(this, "Disciplina atualizada!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Carga Horária e Vagas devem ser inteiros.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (SalaSemCapacidadeException e) {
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
