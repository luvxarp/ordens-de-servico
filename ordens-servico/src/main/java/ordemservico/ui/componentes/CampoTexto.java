package ordemservico.ui.componentes;

import ordemservico.ui.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Campo de texto com cantos arredondados e destaque verde quando focado,
 * pra combinar com o resto da interface escura.
 */
public class CampoTexto extends JTextField {

    private boolean focado = false;

    public CampoTexto(String dicaFerramenta) {
        setOpaque(false);
        setForeground(Tema.TEXT_PRIMARY);
        setCaretColor(Tema.TEXT_PRIMARY);
        setFont(Tema.fonte(Font.PLAIN, 14));
        setBorder(new EmptyBorder(9, 13, 9, 13));
        if (dicaFerramenta != null && !dicaFerramenta.isEmpty()) {
            setToolTipText(dicaFerramenta);
        }

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focado = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focado = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.BG_INPUT);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(focado ? Tema.ACCENT : new Color(255, 255, 255, 20));
        g2.setStroke(new BasicStroke(focado ? 1.6f : 1f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        g2.dispose();
    }
}
