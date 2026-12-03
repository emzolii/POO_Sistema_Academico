package view;

import dao.AlunoDAO;
import dao.ImportadorCSV;
import modelo.Aluno;
import modelo.ArquivoInvalidoException;
import modelo.Endereco;
import modelo.RegistroDuplicadoException;

import java.awt.*;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class PainelAlunos extends JPanel {
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final CardLayout subCards = new CardLayout();
    private final JPanel container = new JPanel(subCards);

    private EstiloSAR.CampoPilula cadNome, cadMatricula, cadEmail, cadRua, cadNumero, cadCidade, cadUf;
    private EstiloSAR.CampoPilula atuBusca, atuNome, atuMatricula, atuEmail, atuRua, atuNumero, atuCidade, atuUf;
    private Aluno alunoEmEdicao;

    private EstiloSAR.CampoPilula busCampo;
    private DefaultTableModel modeloTabela;
    private JTable tabela;

    public PainelAlunos() {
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
        JButton btnImportar = EstiloSAR.criarBotaoMenu("Importar CSV");

        btnCadastrar.addActionListener(e -> {
            limparCadastro();
            subCards.show(container, "CADASTRAR");
        });
        btnAtualizar.addActionListener(e -> {
            limparAtualizacao();
            subCards.show(container, "ATUALIZAR");
        });
        btnBuscar.addActionListener(e -> {
            carregarTabela("");
            subCards.show(container, "BUSCAR");
        });
        btnImportar.addActionListener(e -> importarCSV());

        grid.add(btnCadastrar);
        grid.add(btnAtualizar);
        grid.add(btnBuscar);
        grid.add(btnImportar);

        painel.add(grid);
        return painel;
    }

    private JPanel criarTelaCadastrar() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(EstiloSAR.FUNDO_CLARO);
        painel.setBorder(new EmptyBorder(24, 48, 24, 48));

        JLabel titulo = new JLabel("Dados Pessoais:");
        titulo.setFont(EstiloSAR.FONTE_TITULO);
        titulo.setForeground(EstiloSAR.AZUL_ESCURO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 18));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        cadNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        cadCidade = new EstiloSAR.CampoPilula("Digite a cidade:", 16);
        cadEmail = new EstiloSAR.CampoPilula("Digite o e-mail:", 16);
        cadUf = new EstiloSAR.CampoPilula("Digite a UF:", 8);
        cadRua = new EstiloSAR.CampoPilula("Digite a rua:", 16);
        cadMatricula = new EstiloSAR.CampoPilula("Digite a matrícula:", 14);
        cadNumero = new EstiloSAR.CampoPilula("Digite o número:", 10);

        form.add(cadNome);
        form.add(cadCidade);
        form.add(cadEmail);
        form.add(cadUf);
        form.add(cadRua);
        form.add(cadMatricula);
        form.add(cadNumero);
        form.add(new JLabel());

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");

        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> salvarAluno());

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
        atuBusca = new EstiloSAR.CampoPilula("Buscar aluno (matrícula):", 18);
        JButton btnBuscar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnBuscar.addActionListener(e -> buscarParaAtualizar());
        barraBusca.add(atuBusca, BorderLayout.CENTER);
        barraBusca.add(btnBuscar, BorderLayout.EAST);
        painel.add(barraBusca, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 24, 16));
        form.setBackground(EstiloSAR.FUNDO_CLARO);
        form.setBorder(new EmptyBorder(20, 0, 20, 0));

        atuNome = new EstiloSAR.CampoPilula("Digite o nome:", 16);
        atuCidade = new EstiloSAR.CampoPilula("Digite a cidade:", 16);
        atuEmail = new EstiloSAR.CampoPilula("Digite o e-mail:", 16);
        atuUf = new EstiloSAR.CampoPilula("Digite a UF:", 8);
        atuRua = new EstiloSAR.CampoPilula("Digite a rua:", 16);
        atuMatricula = new EstiloSAR.CampoPilula("Matrícula:", 14);
        atuNumero = new EstiloSAR.CampoPilula("Digite o número:", 10);

        form.add(atuNome);
        form.add(atuCidade);
        form.add(atuEmail);
        form.add(atuUf);
        form.add(atuRua);
        form.add(atuMatricula);
        form.add(atuNumero);
        form.add(new JLabel());

        painel.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        botoes.setBackground(EstiloSAR.FUNDO_CLARO);
        JButton btnCancelar = EstiloSAR.criarBotaoCancelar("Cancelar");
        JButton btnSalvar = EstiloSAR.criarBotaoPrimario("Salvar");

        btnCancelar.addActionListener(e -> mostrarMenu());
        btnSalvar.addActionListener(e -> atualizarAluno());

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
        busCampo = new EstiloSAR.CampoPilula("Buscar alunos:", 22);
        JButton btnFiltrar = EstiloSAR.criarBotaoPrimario("Buscar");
        btnFiltrar.addActionListener(e -> carregarTabela(busCampo.getText().trim()));
        barra.add(busCampo, BorderLayout.CENTER);
        barra.add(btnFiltrar, BorderLayout.EAST);
        painel.add(barra, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Matrícula", "E-mail", "Nome", "Endereço"}, 0) {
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

    private void validarDadosAluno(String nome, String email, String rua, String cidade, String uf, int matricula, int numero) {
        EstiloSAR.validarTextoSemNumeros(nome, "Nome");
        EstiloSAR.validarTextoSemNumeros(cidade, "Cidade");
        EstiloSAR.validarTextoSemNumeros(uf, "UF");
        if (!uf.matches("[a-zA-Z]{2}")) {
            throw new IllegalArgumentException("A UF deve ter exatamente 2 letras (ex: PE).");
        }
        if (rua.isEmpty()) {
            throw new IllegalArgumentException("O campo 'Rua' não pode ficar vazio.");
        }
        int arroba = email.indexOf("@");
        int ponto = email.lastIndexOf(".");
        if (arroba <= 0 || ponto <= arroba + 1 || ponto == email.length() - 1) {
            throw new IllegalArgumentException("Digite um e-mail válido!");
        }
        EstiloSAR.validarPositivo(matricula, "Matrícula");
        EstiloSAR.validarPositivo(numero, "Número");
    }

    private void salvarAluno() {
        try {
            String nome = cadNome.getText().trim();
            String email = cadEmail.getText().trim();
            String rua = cadRua.getText().trim();
            String cidade = cadCidade.getText().trim();
            String uf = cadUf.getText().trim().toUpperCase();
            int matricula = Integer.parseInt(cadMatricula.getText().trim());
            int numero = Integer.parseInt(cadNumero.getText().trim());

            validarDadosAluno(nome, email, rua, cidade, uf, matricula, numero);

            Aluno aluno = new Aluno(nome, matricula, email, new Endereco(rua, numero, cidade, uf));
            alunoDAO.salvar(aluno);
            JOptionPane.showMessageDialog(this, "Aluno cadastrado com sucesso! (ID: " + aluno.getId() + ")");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Matrícula e Número devem ser valores inteiros.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (RegistroDuplicadoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Matrícula Duplicada", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarParaAtualizar() {
        try {
            int mat = Integer.parseInt(atuBusca.getText().trim());
            alunoEmEdicao = alunoDAO.buscarPorMatricula(mat);
            if (alunoEmEdicao == null) {
                JOptionPane.showMessageDialog(this, "Aluno não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            atuNome.setText(alunoEmEdicao.getNome());
            atuMatricula.setText(String.valueOf(alunoEmEdicao.getMatricula()));
            atuEmail.setText(alunoEmEdicao.getEmail());
            if (alunoEmEdicao.getEndereco() != null) {
                atuRua.setText(alunoEmEdicao.getEndereco().getRua());
                atuNumero.setText(String.valueOf(alunoEmEdicao.getEndereco().getNumero()));
                atuCidade.setText(alunoEmEdicao.getEndereco().getCidade());
                atuUf.setText(alunoEmEdicao.getEndereco().getUf());
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um número de matrícula válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarAluno() {
        if (alunoEmEdicao == null) {
            JOptionPane.showMessageDialog(this, "Busque um aluno primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nome = atuNome.getText().trim();
            String email = atuEmail.getText().trim();
            String rua = atuRua.getText().trim();
            String cidade = atuCidade.getText().trim();
            String uf = atuUf.getText().trim().toUpperCase();
            int matricula = Integer.parseInt(atuMatricula.getText().trim());
            int numero = Integer.parseInt(atuNumero.getText().trim());

            validarDadosAluno(nome, email, rua, cidade, uf, matricula, numero);

            alunoEmEdicao.setNome(nome);
            alunoEmEdicao.setMatricula(matricula);
            alunoEmEdicao.setEmail(email);
            alunoEmEdicao.setEndereco(new Endereco(rua, numero, cidade, uf));
            alunoDAO.atualizar(alunoEmEdicao);
            JOptionPane.showMessageDialog(this, "Aluno atualizado com sucesso!");
            mostrarMenu();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Matrícula e Número devem ser valores inteiros.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (RegistroDuplicadoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela(String filtro) {
        modeloTabela.setRowCount(0);
        List<Aluno> lista = filtro.isEmpty() ? alunoDAO.listarTodos() : alunoDAO.buscar(filtro);

        if (!filtro.isEmpty() && filtro.matches("\\d+")) {
            int idBuscado = Integer.parseInt(filtro);
            for (Aluno a : alunoDAO.listarTodos()) {
                if (a.getId() == idBuscado && lista.stream().noneMatch(item -> item.getId() == idBuscado)) {
                    lista.add(0, a);
                }
            }
        }

        for (Aluno a : lista) {
            modeloTabela.addRow(new Object[]{
                a.getId(),
                a.getMatricula(),
                a.getEmail(),
                a.getNome(),
                a.getEndereco() != null ? a.getEndereco().toString() : ""
            });
        }
    }

    private void removerSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na tabela para remover.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        String nome = (String) modeloTabela.getValueAt(linha, 3);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Remover o aluno '" + nome + "'?\n(O endereço e as matrículas dele também serão removidos.)",
            "Confirmar Remoção",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            alunoDAO.remover(id);
            carregarTabela(busCampo.getText().trim());
            JOptionPane.showMessageDialog(this, "Aluno removido com sucesso!");
        }
    }

    private void importarCSV() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Selecione o arquivo CSV de alunos");
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivos CSV (*.csv)", "csv"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File arquivo = chooser.getSelectedFile();
            try {
                ImportadorCSV.ResultadoImportacao res = ImportadorCSV.importarAlunos(arquivo.getAbsolutePath(), alunoDAO);
                StringBuilder msg = new StringBuilder("Importação concluída: " + res.getResumo());
                if (!res.getErros().isEmpty()) {
                    msg.append("\n\nLinhas rejeitadas:\n");
                    for (String erro : res.getErros()) {
                        msg.append("- ").append(erro).append("\n");
                    }
                }
                JOptionPane.showMessageDialog(this, msg.toString(), "Importação CSV", JOptionPane.INFORMATION_MESSAGE);
            } catch (ArquivoInvalidoException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Arquivo Inválido", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparCadastro() {
        cadNome.setText("");
        cadMatricula.setText("");
        cadEmail.setText("");
        cadRua.setText("");
        cadNumero.setText("");
        cadCidade.setText("");
        cadUf.setText("");
    }

    private void limparAtualizacao() {
        alunoEmEdicao = null;
        atuBusca.setText("");
        atuNome.setText("");
        atuMatricula.setText("");
        atuEmail.setText("");
        atuRua.setText("");
        atuNumero.setText("");
        atuCidade.setText("");
        atuUf.setText("");
    }
}
