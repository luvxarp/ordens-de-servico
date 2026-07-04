package ordemservico.ui.componentes;

import ordemservico.ui.Tema;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Botão com cantos arredondados, no estilo dos botões do Spotify/apps modernos.
 * Pode ser "preenchido" (fundo colorido, usado nas ações principais) ou
 * "contorno" (só a borda colorida, usado em ações secundárias/destrutivas).
 */
public class BotaoArredondado extends JButton {

    private final Color corPrincipal;
    private final Color corHover;
    private final boolean contorno;
    private boolean hover = false;
    private final int raio = 20;

    public BotaoArredondado(String texto, Color corPrincipal, Color corHover, Color corTexto) {
        this(texto, corPrincipal, corHover, corTexto, false);
    }

    public BotaoArredondado(String texto, Color corPrincipal, Color corHover, Color corTexto, boolean contorno) {
        super(texto);
        this.corPrincipal = corPrincipal;
        this.corHover = corHover;
        this.contorno = contorno;

        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(corTexto);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(Tema.fonte(Font.BOLD, 13));
        setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));

        addMouseListener(new MouseAdapter() {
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

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (contorno) {
            if (hover) {
                g2.setColor(new Color(corPrincipal.getRed(), corPrincipal.getGreen(), corPrincipal.getBlue(), 25));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);
            }
            g2.setColor(corPrincipal);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, raio, raio);
        } else {
            g2.setColor(hover ? corHover : corPrincipal);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
