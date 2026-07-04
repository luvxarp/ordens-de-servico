package ordemservico.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import java.awt.*;

/**
 * Ponto único de estilo do app: cores, fontes e ajustes globais de componentes
 * padrão do Swing (JOptionPane, tooltip etc). A paleta é inspirada no Spotify:
 * fundo bem escuro, cinzas neutros e um verde de destaque.
 */
public class Tema {

    public static final Color BG_MAIN = new Color(18, 18, 18);
    public static final Color BG_SIDEBAR = new Color(7, 7, 7);
    public static final Color BG_ELEVATED = new Color(28, 28, 28);
    public static final Color BG_HOVER = new Color(42, 42, 42);
    public static final Color BG_INPUT = new Color(47, 47, 47);

    public static final Color ACCENT = new Color(30, 215, 96);
    public static final Color ACCENT_HOVER = new Color(58, 227, 118);

    public static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    public static final Color TEXT_SECONDARY = new Color(179, 179, 179);
    public static final Color TEXT_MUTED = new Color(114, 114, 114);

    public static final Color DANGER = new Color(240, 95, 95);

    private static final String FAMILIA = escolherFonte();

    private Tema() {
    }

    private static String escolherFonte() {
        String[] disponiveis = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String f : disponiveis) {
            if (f.equals("Segoe UI")) {
                return "Segoe UI";
            }
        }
        return "SansSerif";
    }

    public static Font fonte(int estilo, int tamanho) {
        return new Font(FAMILIA, estilo, tamanho);
    }

    // cor de destaque de cada status, usada nos "badges" da tabela e nas bolinhas do menu lateral
    public static Color corStatus(String status) {
        if (status == null) {
            return TEXT_MUTED;
        }
        switch (status) {
            case "Em análise":
                return new Color(150, 150, 150);
            case "Em conserto":
                return new Color(59, 130, 246);
            case "Aguardando peça":
                return new Color(230, 165, 45);
            case "Pronto":
                return new Color(30, 215, 96);
            case "Entregue":
                return new Color(130, 130, 130);
            default:
                return TEXT_MUTED;
        }
    }

    // aplica as cores do app em componentes padrao do Swing, pra que dialogos
    // nativos (JOptionPane, tooltip, combo popup) nao destoem do resto da tela escura
    public static void aplicarTemaEscuro() {
        UIManager.put("Panel.background", BG_MAIN);
        UIManager.put("OptionPane.background", BG_ELEVATED);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", fonte(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", fonte(Font.BOLD, 12));
        UIManager.put("Button.background", BG_HOVER);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Button.select", BG_HOVER);
        UIManager.put("ToolTip.background", BG_HOVER);
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_INPUT);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
        UIManager.put("TextArea.background", BG_INPUT);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background", BG_INPUT);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", BG_HOVER);
        UIManager.put("ComboBox.selectionForeground", TEXT_PRIMARY);
        UIManager.put("List.background", BG_ELEVATED);
        UIManager.put("List.foreground", TEXT_PRIMARY);
        UIManager.put("List.selectionBackground", BG_HOVER);
        UIManager.put("List.selectionForeground", TEXT_PRIMARY);
    }

    // deixa um JComboBox com a mesma cara escura dos outros campos
    public static void estilizarComboBox(JComboBox<?> combo) {
        combo.setBackground(BG_INPUT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(fonte(Font.PLAIN, 13));
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        combo.setRenderer(new BasicComboBoxRenderer() {
            @Override
            public Component getListCellRendererComponent(JList list, Object value, int index,
                                                            boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setOpaque(true);
                label.setBackground(isSelected ? BG_HOVER : BG_ELEVATED);
                label.setForeground(TEXT_PRIMARY);
                label.setFont(fonte(Font.PLAIN, 13));
                label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                return label;
            }
        });
    }
}
