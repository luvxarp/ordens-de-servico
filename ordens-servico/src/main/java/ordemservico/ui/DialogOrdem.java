package ordemservico.ui;

import ordemservico.dao.OrdemServicoDAO;
import ordemservico.modelo.OrdemServico;
import ordemservico.ui.componentes.AreaTextoArredondada;
import ordemservico.ui.componentes.BotaoArredondado;
import ordemservico.ui.componentes.CampoTexto;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Janela pop-up (modal) usada tanto pra cadastrar uma ordem nova quanto pra
 * editar uma já existente. Fica escondida até o usuário clicar em "+ Nova
 * ordem" ou numa linha da tabela — assim a tela principal fica limpa,
 * mostrando só a lista.
 */
public class DialogOrdem extends JDialog {

    private static final String[] STATUS_OPCOES = {
            "Em análise", "Em conserto", "Aguardando peça", "Pronto", "Entregue"
    };
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final OrdemServicoDAO dao;
    private final OrdemServico ordemExistente; // null quando é uma ordem nova
    private final Runnable aoSalvarOuExcluir;

    private CampoTexto campoCliente;
    private CampoTexto campoTelefone;
    private CampoTexto campoAparelho;
    private CampoTexto campoPeca;
    private CampoTexto campoValor;
    private AreaTextoArredondada areaDefeito;
    private JComboBox<String> comboStatus;

    public DialogOrdem(Frame dono, OrdemServicoDAO dao, OrdemServico ordemExistente, Runnable aoSalvarOuExcluir) {
        super(dono, ordemExistente == null ? "Nova ordem de serviço" : "Editar ordem #" + ordemExistente.getId(), true);
        this.dao = dao;
        this.ordemExistente = ordemExistente;
        this.aoSalvarOuExcluir = aoSalvarOuExcluir;

        montarTela();
        if (ordemExistente != null) {
            preencherCampos(ordemExistente);
        }

        setResizable(false);
        pack();
        // garante a largura mínima mesmo se o conteúdo naturalmente pedir menos espaço
        setSize(Math.max(getWidth(), 480), getHeight());
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        JPanel raiz = new JPanel();
        raiz.setLayout(new BoxLayout(raiz, BoxLayout.Y_AXIS));
        raiz.setBackground(Tema.BG_ELEVATED);
        raiz.setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));
        setContentPane(raiz);

        JLabel titulo = new JLabel(ordemExistente == null ? "Nova ordem de serviço" : "Editar ordem de serviço");
        titulo.setFont(Tema.fonte(Font.BOLD, 20));
        titulo.setForeground(Tema.TEXT_PRIMARY);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        raiz.add(titulo);
        raiz.add(Box.createVerticalStrut(22));

        campoCliente = new CampoTexto("Nome do cliente");
        campoTelefone = new CampoTexto("Telefone / WhatsApp");
        campoAparelho = new CampoTexto("Ex: iPhone 12, Notebook Dell...");
        campoPeca = new CampoTexto("Peça usada no reparo (se houver)");
        campoValor = new CampoTexto("Ex: 150.00");
        areaDefeito = new AreaTextoArredondada(3);

        // largura em "colunas" garante que o pack() não deixe o diálogo estreito demais
        for (CampoTexto campo : new CampoTexto[]{campoCliente, campoTelefone, campoAparelho, campoPeca, campoValor}) {
            campo.setColumns(16);
        }
        comboStatus = new JComboBox<>(STATUS_OPCOES);
        Tema.estilizarComboBox(comboStatus);

        raiz.add(linhaDupla("CLIENTE *", campoCliente, "TELEFONE", campoTelefone));
        raiz.add(Box.createVerticalStrut(14));
        raiz.add(linhaDupla("APARELHO *", campoAparelho, "PEÇA USADA", campoPeca));
        raiz.add(Box.createVerticalStrut(14));
        raiz.add(campoRotulado("DEFEITO RELATADO", areaDefeito, 70));
        raiz.add(Box.createVerticalStrut(14));
        raiz.add(linhaDupla("VALOR (R$)", campoValor, "STATUS", comboStatus));
        raiz.add(Box.createVerticalStrut(24));

        JLabel dica = new JLabel("* campos obrigatórios");
        dica.setFont(Tema.fonte(Font.PLAIN, 11));
        dica.setForeground(Tema.TEXT_MUTED);
        dica.setAlignmentX(Component.LEFT_ALIGNMENT);
        raiz.add(dica);
        raiz.add(Box.createVerticalStrut(14));

        raiz.add(criarRodape());
    }

    private JPanel linhaDupla(String rotulo1, JComponent campo1, String rotulo2, JComponent campo2) {
        JPanel linha = new JPanel(new GridLayout(1, 2, 16, 0));
        linha.setOpaque(false);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        linha.add(campoRotulado(rotulo1, campo1, 38));
        linha.add(campoRotulado(rotulo2, campo2, 38));
        return linha;
    }

    private JPanel campoRotulado(String rotulo, JComponent campo, int alturaCampo) {
        JPanel painel = new JPanel();
        painel.setOpaque(false);
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(rotulo);
        label.setFont(Tema.fonte(Font.BOLD, 11));
        label.setForeground(Tema.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 2, 5, 0));

        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, alturaCampo));

        painel.add(label);
        painel.add(campo);
        return painel;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setAlignmentX(Component.LEFT_ALIGNMENT);
        rodape.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        esquerda.setOpaque(false);
        if (ordemExistente != null) {
            BotaoArredondado botaoExcluir = new BotaoArredondado("Excluir", Tema.DANGER, Tema.DANGER, Tema.DANGER, true);
            botaoExcluir.addActionListener(e -> excluir());
            esquerda.add(botaoExcluir);
        }

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);

        BotaoArredondado botaoCancelar = new BotaoArredondado(
                "Cancelar", Tema.TEXT_SECONDARY, Tema.TEXT_SECONDARY, Tema.TEXT_SECONDARY, true);
        botaoCancelar.addActionListener(e -> dispose());

        BotaoArredondado botaoSalvar = new BotaoArredondado(
                ordemExistente == null ? "Adicionar" : "Salvar alterações",
                Tema.ACCENT, Tema.ACCENT_HOVER, Color.BLACK);
        botaoSalvar.addActionListener(e -> salvar());

        direita.add(botaoCancelar);
        direita.add(botaoSalvar);

        rodape.add(esquerda, BorderLayout.WEST);
        rodape.add(direita, BorderLayout.EAST);
        return rodape;
    }

    private void preencherCampos(OrdemServico o) {
        campoCliente.setText(o.getCliente());
        campoTelefone.setText(o.getTelefone());
        campoAparelho.setText(o.getAparelho());
        campoPeca.setText(o.getPecaUsada());
        campoValor.setText(formatarValorParaEdicao(o.getValor()));
        areaDefeito.setText(o.getDefeito());
        comboStatus.setSelectedItem(o.getStatus());
    }

    private String formatarValorParaEdicao(double valor) {
        if (valor == Math.floor(valor)) {
            return String.valueOf((long) valor);
        }
        return String.valueOf(valor);
    }

    private void salvar() {
        if (!validarCampos()) {
            return;
        }

        OrdemServico o = ordemExistente != null ? ordemExistente : new OrdemServico();
        boolean nova = ordemExistente == null;
        boolean jaTinhaSaida = !nova && o.getDataSaida() != null && !o.getDataSaida().isEmpty();

        o.setCliente(campoCliente.getText().trim());
        o.setTelefone(campoTelefone.getText().trim());
        o.setAparelho(campoAparelho.getText().trim());
        o.setPecaUsada(campoPeca.getText().trim());
        o.setDefeito(areaDefeito.getText().trim());
        o.setValor(parseValor(campoValor.getText().trim()));

        String novoStatus = (String) comboStatus.getSelectedItem();
        o.setStatus(novoStatus);

        if (nova) {
            o.setDataEntrada(LocalDate.now().format(FORMATO_DATA));
        }

        if ("Entregue".equals(novoStatus) && !jaTinhaSaida) {
            o.setDataSaida(LocalDate.now().format(FORMATO_DATA));
        } else if (!"Entregue".equals(novoStatus)) {
            o.setDataSaida("");
        }

        if (nova) {
            dao.inserir(o);
        } else {
            dao.atualizar(o);
        }

        aoSalvarOuExcluir.run();
        dispose();
    }

    private void excluir() {
        int resposta = JOptionPane.showConfirmDialog(this,
                "Tem certeza que quer excluir essa ordem? Essa ação não pode ser desfeita.",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (resposta == JOptionPane.YES_OPTION) {
            dao.excluir(ordemExistente.getId());
            aoSalvarOuExcluir.run();
            dispose();
        }
    }

    private boolean validarCampos() {
        if (campoCliente.getText().trim().isEmpty()) {
            avisar("Informe o nome do cliente.");
            return false;
        }
        if (campoAparelho.getText().trim().isEmpty()) {
            avisar("Informe o aparelho.");
            return false;
        }
        String valorTexto = campoValor.getText().trim();
        if (!valorTexto.isEmpty()) {
            try {
                parseValor(valorTexto);
            } catch (NumberFormatException e) {
                avisar("O valor precisa ser um número, ex: 150.00");
                return false;
            }
        }
        return true;
    }

    private void avisar(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Campo inválido", JOptionPane.WARNING_MESSAGE);
    }

    private double parseValor(String texto) {
        if (texto.isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(texto.replace(",", "."));
    }
}
