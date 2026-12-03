package view;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EstiloSAR {
    public static final Color AZUL_ESCURO = new Color(11, 0, 168);
    public static final Color FUNDO_CLARO = new Color(242, 242, 242);
    public static final Color CINZA_BOTAO = new Color(208, 215, 222);
    public static final Color VERMELHO = new Color(220, 38, 38);
    public static final Color BRANCO = Color.WHITE;

    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONTE_BOTAO = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONTE_TEXTO = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONTE_LABEL = new Font("SansSerif", Font.BOLD, 14);

    public static class BotaoPilula extends JButton {
        private final Color corFundo;
        private final Color corTexto;
        private final int raio;

        public BotaoPilula(String texto, Color corFundo, Color corTexto, int raio) {
            super(texto);
            this.corFundo = corFundo;
            this.corTexto = corTexto;
            this.raio = raio;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(corTexto);
            setFont(FONTE_BOTAO);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 26, 10, 26));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fundo = getModel().isPressed() ? corFundo.darker() : corFundo;
            g2.setColor(fundo);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), raio, raio));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class CampoPilula extends JPanel {
        private final JTextField campo;
        private boolean focado = false;
        private static final int RAIO = 14;

        public CampoPilula(String rotulo, int colunas) {
            setLayout(new BorderLayout(10, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setCursor(new Cursor(Cursor.TEXT_CURSOR));

            JLabel lbl = new JLabel(rotulo);
            lbl.setFont(FONTE_LABEL);
            lbl.setForeground(AZUL_ESCURO);

            campo = new JTextField(colunas);
            campo.setFont(FONTE_TEXTO);
            campo.setOpaque(false);
            campo.setForeground(new Color(30, 35, 45));
            campo.setCaretColor(AZUL_ESCURO);
            campo.setBorder(null);

            campo.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    focado = true;
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    focado = false;
                    repaint();
                }
            });

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    campo.requestFocusInWindow();
                }
            });

            add(lbl, BorderLayout.WEST);
            add(campo, BorderLayout.CENTER);
        }

        public JTextField getCampo() {
            return campo;
        }

        public String getText() {
            return campo.getText();
        }

        public void setText(String texto) {
            campo.setText(texto);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(BRANCO);
            g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, RAIO, RAIO));

            if (focado) {
                g2.setColor(AZUL_ESCURO);
                g2.setStroke(new BasicStroke(2f));
            } else {
                g2.setColor(new Color(195, 202, 212));
                g2.setStroke(new BasicStroke(1.2f));
            }
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, RAIO, RAIO));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class LogoSAR extends JComponent {
        private final boolean invertido; // true = fundo branco com texto azul (header), false = fundo azul com texto branco (footer)

        public LogoSAR(boolean invertido, int tamanho) {
            this.invertido = invertido;
            setPreferredSize(new Dimension(tamanho, tamanho));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color corFundo = invertido ? BRANCO : AZUL_ESCURO;
            Color corFrente = invertido ? AZUL_ESCURO : BRANCO;

            // Círculo principal limpo (com borda branca discreta no rodapé)
            g2.setColor(corFundo);
            g2.fill(new Ellipse2D.Float(2, 2, w - 4, h - 4));
            if (!invertido) {
                g2.setColor(BRANCO);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new Ellipse2D.Float(2, 2, w - 4, h - 4));
            }

            // Texto "SAR" grande e centralizado
            g2.setColor(corFrente);
            g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, (int) (h * 0.34))));
            FontMetrics fm = g2.getFontMetrics();
            String txt = "SAR";
            int tx = (w - fm.stringWidth(txt)) / 2;
            int ty = (h + fm.getAscent() - fm.getDescent()) / 2 + (int) (h * 0.10);
            g2.drawString(txt, tx, ty);

            // Chapéu de formatura (capelo) inclinado sobre o "S" e "A"
            Graphics2D gCap = (Graphics2D) g2.create();
            gCap.translate(w * 0.38, h * 0.28);
            gCap.rotate(Math.toRadians(-12));

            double cw = w * 0.38;
            double ch = h * 0.16;
            Path2D topo = new Path2D.Float();
            topo.moveTo(0, -ch * 0.55);
            topo.lineTo(cw * 0.55, 0);
            topo.lineTo(0, ch * 0.55);
            topo.lineTo(-cw * 0.55, 0);
            topo.closePath();
            gCap.fill(topo);

            // Base do capelo
            Path2D base = new Path2D.Float();
            base.moveTo(-cw * 0.26, ch * 0.35);
            base.lineTo(0, ch * 0.60);
            base.lineTo(cw * 0.26, ch * 0.35);
            base.lineTo(cw * 0.26, ch * 0.90);
            base.quadTo(0, ch * 1.15, -cw * 0.26, ch * 0.90);
            base.closePath();
            gCap.fill(base);

            // Pendão lateral esquerdo
            gCap.setStroke(new BasicStroke(Math.max(1.2f, w * 0.03f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            gCap.drawLine((int) (-cw * 0.44), 0, (int) (-cw * 0.44), (int) (ch * 1.10));
            gCap.dispose();

            g2.dispose();
        }
    }

    public static class BotaoCircularSAR extends JButton {
        public enum Icone { ALUNOS, PROFESSORES, CURSOS }
        private final Icone icone;

        public BotaoCircularSAR(Icone icone) {
            this.icone = icone;
            setPreferredSize(new Dimension(160, 160));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color fundo = getModel().isPressed() ? AZUL_ESCURO.darker() : AZUL_ESCURO;

            // Círculo principal + detalhe orgânico igual ao SAR.pdf
            g2.setColor(fundo);
            g2.fill(new Ellipse2D.Float(4, 4, w - 16, h - 16));
            g2.fill(new Ellipse2D.Float(w * 0.45f, h * 0.42f, w * 0.50f, h * 0.50f));

            g2.setColor(BRANCO);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if (icone == Icone.ALUNOS) {
                // Cabeça + livro aberto
                g2.fill(new Ellipse2D.Float(w * 0.36f, h * 0.18f, w * 0.22f, h * 0.22f));
                Path2D ombros = new Path2D.Float();
                ombros.moveTo(w * 0.25f, h * 0.56f);
                ombros.quadTo(w * 0.47f, h * 0.40f, w * 0.69f, h * 0.56f);
                ombros.lineTo(w * 0.69f, h * 0.72f);
                ombros.lineTo(w * 0.25f, h * 0.72f);
                ombros.closePath();
                g2.fill(ombros);

                // Livro branco destacado na frente
                g2.setColor(fundo);
                g2.fillRoundRect((int) (w * 0.29f), (int) (h * 0.53f), (int) (w * 0.36f), (int) (h * 0.22f), 6, 6);
                g2.setColor(BRANCO);
                Path2D livro = new Path2D.Float();
                livro.moveTo(w * 0.31f, h * 0.54f);
                livro.lineTo(w * 0.47f, h * 0.58f);
                livro.lineTo(w * 0.63f, h * 0.54f);
                livro.lineTo(w * 0.63f, h * 0.73f);
                livro.lineTo(w * 0.47f, h * 0.77f);
                livro.lineTo(w * 0.31f, h * 0.73f);
                livro.closePath();
                g2.fill(livro);
            } else if (icone == Icone.PROFESSORES) {
                // Capelo (chapéu de formatura)
                Path2D topo = new Path2D.Float();
                topo.moveTo(w * 0.47f, h * 0.26f);
                topo.lineTo(w * 0.78f, h * 0.42f);
                topo.lineTo(w * 0.47f, h * 0.58f);
                topo.lineTo(w * 0.16f, h * 0.42f);
                topo.closePath();
                g2.fill(topo);

                Path2D base = new Path2D.Float();
                base.moveTo(w * 0.30f, h * 0.52f);
                base.lineTo(w * 0.47f, h * 0.61f);
                base.lineTo(w * 0.64f, h * 0.52f);
                base.lineTo(w * 0.64f, h * 0.65f);
                base.quadTo(w * 0.47f, h * 0.74f, w * 0.30f, h * 0.65f);
                base.closePath();
                g2.fill(base);

                // Pendão lateral
                g2.drawLine((int) (w * 0.23f), (int) (h * 0.45f), (int) (w * 0.23f), (int) (h * 0.66f));
            } else {
                // Cursos: 3 pessoas + livro aberto
                g2.fill(new Ellipse2D.Float(w * 0.40f, h * 0.22f, w * 0.14f, h * 0.14f));
                g2.fill(new Ellipse2D.Float(w * 0.24f, h * 0.27f, w * 0.12f, h * 0.12f));
                g2.fill(new Ellipse2D.Float(w * 0.58f, h * 0.27f, w * 0.12f, h * 0.12f));
                Path2D livro = new Path2D.Float();
                livro.moveTo(w * 0.20f, h * 0.48f);
                livro.lineTo(w * 0.47f, h * 0.54f);
                livro.lineTo(w * 0.74f, h * 0.48f);
                livro.lineTo(w * 0.74f, h * 0.70f);
                livro.lineTo(w * 0.47f, h * 0.76f);
                livro.lineTo(w * 0.20f, h * 0.70f);
                livro.closePath();
                g2.fill(livro);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton criarBotaoMenu(String texto) {
        BotaoPilula btn = new BotaoPilula(texto, CINZA_BOTAO, AZUL_ESCURO, 36);
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.setBorder(new EmptyBorder(16, 36, 16, 36));
        return btn;
    }

    public static JButton criarBotaoPrimario(String texto) {
        return new BotaoPilula(texto, AZUL_ESCURO, BRANCO, 30);
    }

    public static JButton criarBotaoCancelar(String texto) {
        return new BotaoPilula(texto, CINZA_BOTAO, VERMELHO, 30);
    }

    public static JButton criarBotaoPerigo(String texto) {
        return new BotaoPilula(texto, VERMELHO, BRANCO, 28);
    }

    public static JTextField criarCampoTexto(int colunas) {
        JTextField campo = new JTextField(colunas);
        campo.setFont(FONTE_TEXTO);
        campo.setBackground(CINZA_BOTAO);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 188, 196)),
            new EmptyBorder(6, 10, 6, 10)
        ));
        return campo;
    }

    public static JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONTE_LABEL);
        lbl.setForeground(AZUL_ESCURO);
        return lbl;
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(FONTE_TEXTO);
        tabela.setRowHeight(30);
        tabela.getTableHeader().setFont(FONTE_LABEL);
        tabela.getTableHeader().setBackground(AZUL_ESCURO);
        tabela.getTableHeader().setForeground(BRANCO);
        tabela.setBackground(CINZA_BOTAO);
        tabela.setGridColor(FUNDO_CLARO);
        tabela.setSelectionBackground(new Color(195, 208, 245));
        tabela.setSelectionForeground(Color.BLACK);
    }

    public static JPanel criarRodape(Runnable acaoInicio) {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(AZUL_ESCURO);
        rodape.setPreferredSize(new Dimension(0, 42));
        rodape.setBorder(new EmptyBorder(2, 18, 2, 18));

        LogoSAR logoRodape = new LogoSAR(false, 36);
        logoRodape.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                acaoInicio.run();
            }
        });

        rodape.add(logoRodape, BorderLayout.EAST);
        return rodape;
    }

    public static String validarTextoSemNumeros(String texto, String nomeCampo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("O campo '" + nomeCampo + "' não pode ficar vazio.");
        }
        if (valor.matches(".*\\d.*")) {
            throw new IllegalArgumentException("O campo '" + nomeCampo + "' não pode conter números.");
        }
        return valor;
    }

    public static int validarPositivo(int valor, String nomeCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O campo '" + nomeCampo + "' deve ser maior que zero.");
        }
        return valor;
    }
}
