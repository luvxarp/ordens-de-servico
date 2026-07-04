package ordemservico.ui.componentes;

import ordemservico.ui.Tema;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * Um item clicável do menu lateral: bolinha colorida + texto + contador à
 * direita. Usado pra filtrar a lista de ordens por status.
 */
public class ItemNavegacao extends JPanel {

    private final JLabel labelTexto;
    private final JLabel labelContagem;
    private boolean selecionado = false;
    private boolean hover = false;

    public ItemNavegacao(String texto, Color corIndicador, String chave, Consumer<String> aoClicar) {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.setOpaque(false);

        JLabel bolinha = new JLabel("●");
        bolinha.setForeground(corIndicador);
        bolinha.setFont(Tema.fonte(Font.PLAIN, 9));

        labelTexto = new JLabel(texto);
        labelTexto.setForeground(Tema.TEXT_SECONDARY);
        labelTexto.setFont(Tema.fonte(Font.PLAIN, 13));

        esquerda.add(bolinha);
        esquerda.add(labelTexto);

        labelContagem = new JLabel("0");
        labelContagem.setForeground(Tema.TEXT_MUTED);
        labelContagem.setFont(Tema.fonte(Font.PLAIN, 12));
        labelContagem.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        add(esquerda, BorderLayout.WEST);
        add(labelContagem, BorderLayout.EAST);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                aoClicar.accept(chave);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
        labelTexto.setForeground(selecionado ? Tema.TEXT_PRIMARY : Tema.TEXT_SECONDARY);
        labelTexto.setFont(Tema.fonte(selecionado ? Font.BOLD : Font.PLAIN, 13));
        repaint();
    }

    public void setContagem(int contagem) {
        labelContagem.setText(String.valueOf(contagem));
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (selecionado || hover) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(selecionado ? Tema.BG_HOVER : new Color(255, 255, 255, 10));
            g2.fillRoundRect(4, 0, getWidth() - 8, getHeight(), 8, 8);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
