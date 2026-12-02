package view;

import dao.ConexaoSQLite;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TelaPrincipalSAR extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel painelConteudo = new JPanel(cards);
    private JLabel lblTituloCabecalho;

    private PainelAlunos painelAlunos;
    private PainelProfessores painelProfessores;
    private PainelCursos painelCursos;
    private PainelDisciplinas painelDisciplinas;
    private PainelSalas painelSalas;
    private PainelMatriculas painelMatriculas;

    public TelaPrincipalSAR() {
        setTitle("SAR - Sistema Acadêmico Rural");
        setSize(940, 620);
        setMinimumSize(new Dimension(780, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(criarCabecalho(), BorderLayout.NORTH);

        painelAlunos = new PainelAlunos();
        painelProfessores = new PainelProfessores();
        painelCursos = new PainelCursos();
        painelDisciplinas = new PainelDisciplinas();
        painelSalas = new PainelSalas();
        painelMatriculas = new PainelMatriculas();

        painelConteudo.setBackground(EstiloSAR.FUNDO_CLARO);
        painelConteudo.add(criarTelaInicio(), "INICIO");
        painelConteudo.add(painelAlunos, "ALUNOS");
        painelConteudo.add(painelProfessores, "PROFESSORES");
        painelConteudo.add(painelCursos, "CURSOS");
        painelConteudo.add(painelDisciplinas, "DISCIPLINAS");
        painelConteudo.add(painelSalas, "SALAS");
        painelConteudo.add(painelMatriculas, "MATRICULAS");

        add(painelConteudo, BorderLayout.CENTER);
        add(EstiloSAR.criarRodape(() -> navegarPara("INICIO", "Sistema Acadêmico Rural")), BorderLayout.SOUTH);

        navegarPara("INICIO", "Sistema Acadêmico Rural");
    }

    private JPanel criarCabecalho() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(EstiloSAR.AZUL_ESCURO);
        topo.setPreferredSize(new Dimension(0, 70));
        topo.setBorder(new EmptyBorder(8, 20, 8, 20));

        EstiloSAR.LogoSAR logoTopo = new EstiloSAR.LogoSAR(true, 50);
        logoTopo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navegarPara("INICIO", "Sistema Acadêmico Rural");
            }
        });

        lblTituloCabecalho = new JLabel("Sistema Acadêmico Rural");
        lblTituloCabecalho.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTituloCabecalho.setForeground(EstiloSAR.BRANCO);
        lblTituloCabecalho.setBorder(new EmptyBorder(0, 14, 0, 0));

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        esquerda.setOpaque(false);
        esquerda.add(logoTopo);
        esquerda.add(lblTituloCabecalho);

        JButton btnMenu = new JButton("☰");
        btnMenu.setFont(new Font("SansSerif", Font.BOLD, 26));
        btnMenu.setForeground(EstiloSAR.BRANCO);
        btnMenu.setBackground(EstiloSAR.AZUL_ESCURO);
        btnMenu.setBorderPainted(false);
        btnMenu.setFocusPainted(false);
        btnMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMenu.addActionListener(e -> abrirMenuLateral(btnMenu));

        topo.add(esquerda, BorderLayout.WEST);
        topo.add(btnMenu, BorderLayout.EAST);
        return topo;
    }

    private void abrirMenuLateral(Component origem) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(EstiloSAR.BRANCO);
        menu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 222), 2),
            new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel lista = new JPanel(new GridLayout(0, 1, 0, 10));
        lista.setBackground(EstiloSAR.BRANCO);

        adicionarBotaoMenuPopup(lista, menu, "Disciplinas", () -> {
            painelDisciplinas.mostrarMenu();
            navegarPara("DISCIPLINAS", "Disciplinas");
        });
        adicionarBotaoMenuPopup(lista, menu, "Salas", () -> {
            painelSalas.mostrarMenu();
            navegarPara("SALAS", "Salas");
        });
        adicionarBotaoMenuPopup(lista, menu, "Matrículas", () -> {
            painelMatriculas.mostrarMenu();
            navegarPara("MATRICULAS", "Matrículas");
        });

        JSeparator sep = new JSeparator();
        lista.add(sep);

        adicionarBotaoMenuSecundario(lista, menu, "Início", () -> navegarPara("INICIO", "Sistema Acadêmico Rural"));
        adicionarBotaoMenuSecundario(lista, menu, "Alunos", () -> {
            painelAlunos.mostrarMenu();
            navegarPara("ALUNOS", "Alunos");
        });
        adicionarBotaoMenuSecundario(lista, menu, "Professores", () -> {
            painelProfessores.mostrarMenu();
            navegarPara("PROFESSORES", "Professores");
        });
        adicionarBotaoMenuSecundario(lista, menu, "Cursos", () -> {
            painelCursos.mostrarMenu();
            navegarPara("CURSOS", "Cursos");
        });

        menu.add(lista);
        menu.show(origem, -175, origem.getHeight() + 6);
    }

    private void adicionarBotaoMenuPopup(JPanel lista, JPopupMenu menu, String texto, Runnable acao) {
        EstiloSAR.BotaoPilula btn = new EstiloSAR.BotaoPilula(texto, EstiloSAR.AZUL_ESCURO, EstiloSAR.BRANCO, 32);
        btn.setBorder(new EmptyBorder(10, 42, 10, 42));
        btn.addActionListener(e -> {
            menu.setVisible(false);
            acao.run();
        });
        lista.add(btn);
    }

    private void adicionarBotaoMenuSecundario(JPanel lista, JPopupMenu menu, String texto, Runnable acao) {
        EstiloSAR.BotaoPilula btn = new EstiloSAR.BotaoPilula(texto, EstiloSAR.CINZA_BOTAO, EstiloSAR.AZUL_ESCURO, 28);
        btn.setBorder(new EmptyBorder(8, 30, 8, 30));
        btn.addActionListener(e -> {
            menu.setVisible(false);
            acao.run();
        });
        lista.add(btn);
    }

    private JPanel criarTelaInicio() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(EstiloSAR.FUNDO_CLARO);

        JPanel linhaCards = new JPanel(new GridLayout(1, 3, 60, 20));
        linhaCards.setBackground(EstiloSAR.FUNDO_CLARO);

        linhaCards.add(criarCardPrincipal("Alunos", EstiloSAR.BotaoCircularSAR.Icone.ALUNOS, () -> {
            painelAlunos.mostrarMenu();
            navegarPara("ALUNOS", "Alunos");
        }));
        linhaCards.add(criarCardPrincipal("Professores", EstiloSAR.BotaoCircularSAR.Icone.PROFESSORES, () -> {
            painelProfessores.mostrarMenu();
            navegarPara("PROFESSORES", "Professores");
        }));
        linhaCards.add(criarCardPrincipal("Cursos", EstiloSAR.BotaoCircularSAR.Icone.CURSOS, () -> {
            painelCursos.mostrarMenu();
            navegarPara("CURSOS", "Cursos");
        }));

        painel.add(linhaCards);
        return painel;
    }

    private JPanel criarCardPrincipal(String titulo, EstiloSAR.BotaoCircularSAR.Icone icone, Runnable acao) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(EstiloSAR.FUNDO_CLARO);

        EstiloSAR.BotaoCircularSAR btn = new EstiloSAR.BotaoCircularSAR(icone);
        btn.addActionListener(e -> acao.run());

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setForeground(EstiloSAR.AZUL_ESCURO);

        card.add(btn, BorderLayout.CENTER);
        card.add(lblTitulo, BorderLayout.SOUTH);
        return card;
    }

    private void navegarPara(String chaveCard, String tituloCabecalho) {
        lblTituloCabecalho.setText(tituloCabecalho);
        cards.show(painelConteudo, chaveCard);
    }

    public static void main(String[] args) {
        ConexaoSQLite.inicializarBanco();
        SwingUtilities.invokeLater(() -> {
            TelaPrincipalSAR tela = new TelaPrincipalSAR();
            tela.setVisible(true);
        });
    }
}
