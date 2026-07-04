package ordemservico.ui.componentes;

import ordemservico.ui.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Igual ao CampoTexto, mas pra texto de várias linhas (o defeito relatado
 * pode ser uma frase mais longa). É um painel que desenha o fundo/borda
 * arredondados e contém um JTextArea transparente por dentro.
 */
public class AreaTextoArredondada extends JPanel {

    private final JTextArea area;
    private boolean focado = false;

    public AreaTextoArredondada(int linhas) {
        setOpaque(false);
        setLayout(new BorderLayout());

        area = new JTextArea(linhas, 10);
        area.setOpaque(false);
        area.setForeground(Tema.TEXT_PRIMARY);
        area.setCaretColor(Tema.TEXT_PRIMARY);
        area.setFont(Tema.fonte(Font.PLAIN, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(9, 12, 9, 12));

        area.addFocusListener(new FocusAdapter() {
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

        add(area, BorderLayout.CENTER);
    }

    public String getText() {
        return area.getText();
    }

    public void setText(String texto) {
        area.setText(texto);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.BG_INPUT);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.setColor(focado ? Tema.ACCENT : new Color(255, 255, 255, 20));
        g2.setStroke(new BasicStroke(focado ? 1.6f : 1f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}
