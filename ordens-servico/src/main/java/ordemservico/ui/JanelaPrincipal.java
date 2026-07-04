package ordemservico.ui;

import ordemservico.dao.OrdemServicoDAO;
import ordemservico.modelo.OrdemServico;
import ordemservico.ui.componentes.BotaoArredondado;
import ordemservico.ui.componentes.CampoTexto;
import ordemservico.ui.componentes.ItemNavegacao;
import ordemservico.ui.componentes.ScrollBarEscuro;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tela única do sistema. Um menu lateral filtra por status (igual à barra
 * lateral de playlists do Spotify), o topo tem busca + botão de nova ordem,
 * e o centro mostra a lista de ordens. Clicar numa linha abre o formulário
 * de edição num pop-up, então a tela principal fica sempre limpa.
 */
public class JanelaPrincipal extends JFrame {

    private static final String[] STATUS_LISTA = {
            "Em análise", "Em conserto", "Aguardando peça", "Pronto", "Entregue"
    };

    private final OrdemServicoDAO dao = new OrdemServicoDAO();
    private final NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final Map<String, ItemNavegacao> itensNavegacao = new LinkedHashMap<>();

    private List<OrdemServico> ordensExibidas = new ArrayList<>();
    private String filtroStatus = "Todas";
    private String termoBusca = "";
    private int linhaComHover = -1;

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JLabel labelTituloLista;
    private JPanel containerListaOuVazio;

    public JanelaPrincipal() {
        super("Ordens de Serviço");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 700);
        setMinimumSize(new Dimension(940, 560));
        setLocationRelativeTo(null);

        getContentPane().setBackground(Tema.BG_MAIN);
        setLayout(new BorderLayout());

        add(criarSidebar(), BorderLayout.WEST);
        add(criarConteudoPrincipal(), BorderLayout.CENTER);

        atualizarTabela();
    }

    // ---------- menu lateral ----------

    private JPanel criarSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Tema.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 0, 18, 0));

        sidebar.add(criarLogo());
        sidebar.add(Box.createVerticalStrut(26));

        adicionarItemNavegacao(sidebar, "Todas as ordens", Tema.TEXT_SECONDARY, "Todas");

        JLabel rotuloSecao = new JLabel("STATUS");
        rotuloSecao.setForeground(Tema.TEXT_MUTED);
        rotuloSecao.setFont(Tema.fonte(Font.BOLD, 11));
        rotuloSecao.setBorder(BorderFactory.createEmptyBorder(16, 18, 8, 0));
        rotuloSecao.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(rotuloSecao);

        for (String status : STATUS_LISTA) {
            adicionarItemNavegacao(sidebar, status, Tema.corStatus(status), status);
        }

        sidebar.add(Box.createVerticalGlue());

        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(255, 255, 255, 20));
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separador.setBorder(BorderFactory.createEmptyBorder(6, 20, 10, 20));
        sidebar.add(separador);

        ItemNavegacao itemAjuda = new ItemNavegacao("Ajuda", Tema.TEXT_MUTED, "ajuda", chave -> mostrarAjuda());
        sidebar.add(itemAjuda);

        return sidebar;
    }

    private JPanel criarLogo() {
        JPanel painel = new JPanel();
        painel.setOpaque(false);
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel linhaLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        linhaLogo.setOpaque(false);
        linhaLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        linhaLogo.setBorder(null);

        JLabel icone = new JLabel("OS") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icone.setPreferredSize(new Dimension(36, 36));
        icone.setHorizontalAlignment(SwingConstants.CENTER);
        icone.setForeground(Color.BLACK);
        icone.setFont(Tema.fonte(Font.BOLD, 13));

        JLabel titulo = new JLabel("Ordens");
        titulo.setForeground(Tema.TEXT_PRIMARY);
        titulo.setFont(Tema.fonte(Font.BOLD, 17));

        linhaLogo.add(icone);
        linhaLogo.add(titulo);

        JLabel subtitulo = new JLabel("Painel de controle da loja");
        subtitulo.setForeground(Tema.TEXT_MUTED);
        subtitulo.setFont(Tema.fonte(Font.PLAIN, 11));
        subtitulo.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 0));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        painel.add(linhaLogo);
        painel.add(subtitulo);
        return painel;
    }

    private void adicionarItemNavegacao(JPanel sidebar, String texto, Color cor, String chave) {
        ItemNavegacao item = new ItemNavegacao(texto, cor, chave, this::selecionarFiltro);
        itensNavegacao.put(chave, item);
        item.setSelecionado(chave.equals(filtroStatus));
        sidebar.add(item);
    }

    private void selecionarFiltro(String chave) {
        filtroStatus = chave;
        for (Map.Entry<String, ItemNavegacao> entrada : itensNavegacao.entrySet()) {
            entrada.getValue().setSelecionado(entrada.getKey().equals(chave));
        }
        labelTituloLista.setText(chave.equals("Todas") ? "Todas as ordens" : chave);
        atualizarTabela();
    }

    // ---------- área principal ----------

    private JPanel criarConteudoPrincipal() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Tema.BG_MAIN);
        painel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        painel.add(criarBarraTopo(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        centro.add(criarAreaTabela(), BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarBarraTopo() {
        JPanel barra = new JPanel(new BorderLayout(16, 0));
        barra.setOpaque(false);

        labelTituloLista = new JLabel("Todas as ordens");
        labelTituloLista.setForeground(Tema.TEXT_PRIMARY);
        labelTituloLista.setFont(Tema.fonte(Font.BOLD, 24));

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        direita.setOpaque(false);

        CampoTexto campoBusca = new CampoTexto(null);
        campoBusca.setColumns(20);
        adicionarPlaceholder(campoBusca, "Buscar por cliente, aparelho ou status...");
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                buscar(campoBusca.getText());
            }

            public void removeUpdate(DocumentEvent e) {
                buscar(campoBusca.getText());
            }

            public void changedUpdate(DocumentEvent e) {
                buscar(campoBusca.getText());
            }
        });

        BotaoArredondado botaoNovaOrdem = new BotaoArredondado("+  Nova ordem", Tema.ACCENT, Tema.ACCENT_HOVER, Color.BLACK);
        botaoNovaOrdem.addActionListener(e -> abrirDialogo(null));

        direita.add(campoBusca);
        direita.add(botaoNovaOrdem);

        barra.add(labelTituloLista, BorderLayout.WEST);
        barra.add(direita, BorderLayout.EAST);
        return barra;
    }

    // JTextField não tem placeholder nativo; simulamos com um texto cinza
    // que aparece/some conforme o campo ganha ou perde o foco vazio.
    private void adicionarPlaceholder(CampoTexto campo, String texto) {
        campo.setForeground(Tema.TEXT_MUTED);
        campo.setText(texto);
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (campo.getText().equals(texto)) {
                    campo.setText("");
                    campo.setForeground(Tema.TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (campo.getText().isEmpty()) {
                    campo.setForeground(Tema.TEXT_MUTED);
                    campo.setText(texto);
                }
            }
        });
    }

    private void buscar(String texto) {
        termoBusca = texto.equals("Buscar por cliente, aparelho ou status...") ? "" : texto.trim();
        atualizarTabela();
    }

    private JComponent criarAreaTabela() {
        String[] colunas = {"Cliente", "Aparelho", "Status", "Valor", "Entrada"};

        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        tabela.setBackground(Tema.BG_MAIN);
        tabela.setForeground(Tema.TEXT_PRIMARY);
        tabela.setSelectionBackground(Tema.BG_HOVER);
        tabela.setSelectionForeground(Tema.TEXT_PRIMARY);
        tabela.setShowGrid(false);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setRowHeight(58);
        tabela.setFont(Tema.fonte(Font.PLAIN, 13));
        tabela.setFillsViewportHeight(true);
        tabela.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getTableHeader().setResizingAllowed(false);

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setBackground(Tema.BG_MAIN);
        cabecalho.setForeground(Tema.TEXT_MUTED);
        cabecalho.setFont(Tema.fonte(Font.BOLD, 11));
        cabecalho.setPreferredSize(new Dimension(0, 34));
        cabecalho.setDefaultRenderer(new CabecalhoRenderer());

        tabela.getColumnModel().getColumn(0).setPreferredWidth(240);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(110);

        tabela.getColumnModel().getColumn(0).setCellRenderer(new ClienteRenderer());
        tabela.getColumnModel().getColumn(1).setCellRenderer(new TextoSecundarioRenderer());
        tabela.getColumnModel().getColumn(2).setCellRenderer(new StatusRenderer());
        tabela.getColumnModel().getColumn(3).setCellRenderer(new ValorRenderer());
        tabela.getColumnModel().getColumn(4).setCellRenderer(new TextoSecundarioRenderer());

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = tabela.rowAtPoint(e.getPoint());
                if (linha >= 0 && linha < ordensExibidas.size()) {
                    abrirDialogo(ordensExibidas.get(linha));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                linhaComHover = -1;
                tabela.repaint();
            }
        });

        tabela.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int linha = tabela.rowAtPoint(e.getPoint());
                if (linha != linhaComHover) {
                    linhaComHover = linha;
                    tabela.repaint();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.BG_MAIN);
        scroll.setBackground(Tema.BG_MAIN);
        scroll.getVerticalScrollBar().setUI(new ScrollBarEscuro());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        containerListaOuVazio = new JPanel(new CardLayout());
        containerListaOuVazio.setOpaque(false);
        containerListaOuVazio.add(scroll, "tabela");
        containerListaOuVazio.add(criarPainelVazio(), "vazio");

        return containerListaOuVazio;
    }

    private JPanel criarPainelVazio() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setOpaque(false);

        JPanel conteudo = new JPanel();
        conteudo.setOpaque(false);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));

        JLabel icone = new JLabel("🛠");
        icone.setFont(Tema.fonte(Font.PLAIN, 40));
        icone.setAlignmentX(Component.CENTER_ALIGNMENT);
        icone.setForeground(Tema.TEXT_MUTED);

        JLabel texto = new JLabel("Nenhuma ordem encontrada");
        texto.setFont(Tema.fonte(Font.BOLD, 15));
        texto.setForeground(Tema.TEXT_SECONDARY);
        texto.setAlignmentX(Component.CENTER_ALIGNMENT);
        texto.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));

        JLabel dica = new JLabel("Tente outro filtro ou cadastre uma nova ordem");
        dica.setFont(Tema.fonte(Font.PLAIN, 12));
        dica.setForeground(Tema.TEXT_MUTED);
        dica.setAlignmentX(Component.CENTER_ALIGNMENT);

        conteudo.add(icone);
        conteudo.add(texto);
        conteudo.add(dica);
        painel.add(conteudo);
        return painel;
    }

    // ---------- lógica ----------

    private void abrirDialogo(OrdemServico ordem) {
        DialogOrdem dialogo = new DialogOrdem(this, dao, ordem, this::atualizarTabela);
        dialogo.setVisible(true);
    }

    private void mostrarAjuda() {
        String texto = "Como usar o sistema:\n\n"
                + "- Clique em \"+ Nova ordem\" pra cadastrar um novo conserto.\n"
                + "- Clique em qualquer linha da lista pra ver ou editar os detalhes.\n"
                + "- Use o menu lateral pra filtrar as ordens por status.\n"
                + "- Use a busca pra encontrar por cliente, aparelho ou status.\n"
                + "- A data de saída é preenchida sozinha quando o status vira \"Entregue\".";
        JOptionPane.showMessageDialog(this, texto, "Ajuda", JOptionPane.INFORMATION_MESSAGE);
    }

    private void atualizarTabela() {
        List<OrdemServico> todas = dao.listarTodas();
        atualizarContadores(todas);

        List<OrdemServico> filtradas = todas.stream()
                .filter(o -> filtroStatus.equals("Todas") || filtroStatus.equals(o.getStatus()))
                .filter(o -> termoBusca.isEmpty() || contemTermo(o, termoBusca))
                .collect(Collectors.toList());

        ordensExibidas = filtradas;
        modeloTabela.setRowCount(0);

        for (OrdemServico o : filtradas) {
            String nomeExibido = (o.getCliente() == null || o.getCliente().isEmpty()) ? "(sem nome)" : o.getCliente();
            modeloTabela.addRow(new Object[]{
                    nomeExibido,
                    o.getAparelho(),
                    o.getStatus(),
                    formatoMoeda.format(o.getValor()),
                    o.getDataEntrada()
            });
        }

        CardLayout layout = (CardLayout) containerListaOuVazio.getLayout();
        layout.show(containerListaOuVazio, filtradas.isEmpty() ? "vazio" : "tabela");
    }

    private boolean contemTermo(OrdemServico o, String termo) {
        String t = termo.toLowerCase();
        return (o.getCliente() != null && o.getCliente().toLowerCase().contains(t))
                || (o.getAparelho() != null && o.getAparelho().toLowerCase().contains(t))
                || (o.getStatus() != null && o.getStatus().toLowerCase().contains(t));
    }

    private void atualizarContadores(List<OrdemServico> todas) {
        itensNavegacao.get("Todas").setContagem(todas.size());
        for (String status : STATUS_LISTA) {
            long qtd = todas.stream().filter(o -> status.equals(o.getStatus())).count();
            itensNavegacao.get(status).setContagem((int) qtd);
        }
    }

    // ---------- renderizadores da tabela ----------

    private static class CabecalhoRenderer extends DefaultTableCellRenderer {
        CabecalhoRenderer() {
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                         boolean foco, int linha, int coluna) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(tabela, valor, selecionada, foco, linha, coluna);
            label.setText(String.valueOf(valor).toUpperCase());
            label.setBackground(Tema.BG_MAIN);
            label.setForeground(Tema.TEXT_MUTED);
            label.setFont(Tema.fonte(Font.BOLD, 11));
            label.setOpaque(true);
            label.setHorizontalAlignment(coluna == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 20)),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return label;
        }
    }

    private Color corDeFundoLinha(int linha, boolean selecionada) {
        if (selecionada) {
            return Tema.BG_HOVER;
        }
        if (linha == linhaComHover) {
            return new Color(255, 255, 255, 8);
        }
        return Tema.BG_MAIN;
    }

    private class ClienteRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                         boolean foco, int linha, int coluna) {
            JPanel painel = new JPanel(new BorderLayout(10, 0));
            painel.setBackground(corDeFundoLinha(linha, selecionada));
            painel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 4));

            String nome = String.valueOf(valor);
            boolean semNome = nome.equals("(sem nome)");
            String inicial = semNome ? "?" : nome.substring(0, 1).toUpperCase();

            JLabel avatar = new JLabel(inicial) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(72, 72, 72));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            avatar.setPreferredSize(new Dimension(34, 34));
            avatar.setHorizontalAlignment(SwingConstants.CENTER);
            avatar.setForeground(Tema.TEXT_PRIMARY);
            avatar.setFont(Tema.fonte(Font.BOLD, 13));
            avatar.setOpaque(false);

            JLabel nomeLabel = new JLabel(nome);
            nomeLabel.setForeground(semNome ? Tema.TEXT_MUTED : Tema.TEXT_PRIMARY);
            nomeLabel.setFont(Tema.fonte(semNome ? Font.ITALIC : Font.BOLD, 13));

            JPanel wrapAvatar = new JPanel(new BorderLayout());
            wrapAvatar.setOpaque(false);
            wrapAvatar.add(avatar, BorderLayout.CENTER);

            painel.add(wrapAvatar, BorderLayout.WEST);
            painel.add(nomeLabel, BorderLayout.CENTER);
            return painel;
        }
    }

    private class TextoSecundarioRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                         boolean foco, int linha, int coluna) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(tabela, valor, selecionada, foco, linha, coluna);
            label.setText(valor == null || valor.toString().isEmpty() ? "—" : valor.toString());
            label.setForeground(Tema.TEXT_SECONDARY);
            label.setFont(Tema.fonte(Font.PLAIN, 13));
            label.setBackground(corDeFundoLinha(linha, selecionada));
            label.setOpaque(true);
            label.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
            return label;
        }
    }

    private class ValorRenderer extends DefaultTableCellRenderer {
        ValorRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                         boolean foco, int linha, int coluna) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(tabela, valor, selecionada, foco, linha, coluna);
            label.setForeground(Tema.TEXT_PRIMARY);
            label.setFont(Tema.fonte(Font.BOLD, 13));
            label.setBackground(corDeFundoLinha(linha, selecionada));
            label.setOpaque(true);
            label.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 18));
            return label;
        }
    }

    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                         boolean foco, int linha, int coluna) {
            JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            painel.setBackground(corDeFundoLinha(linha, selecionada));
            painel.setOpaque(true);

            String status = String.valueOf(valor);
            Color cor = Tema.corStatus(status);

            JLabel pilula = new JLabel(status) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 40));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pilula.setForeground(cor);
            pilula.setFont(Tema.fonte(Font.BOLD, 11));
            pilula.setHorizontalAlignment(SwingConstants.CENTER);
            pilula.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
            pilula.setOpaque(false);

            painel.add(pilula);
            return painel;
        }
    }
}
