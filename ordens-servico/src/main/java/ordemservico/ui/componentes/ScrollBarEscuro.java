package ordemservico.ui.componentes;

import ordemservico.ui.Tema;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/**
 * Barra de rolagem fina e escura, sem as setinhas quadradas padrão do Swing.
 * Sem isso, a barra de rolagem ficaria com a cor clara padrão do sistema
 * operacional, destoando do resto da tela escura.
 */
public class ScrollBarEscuro extends BasicScrollBarUI {

    @Override
    protected void configureScrollBarColors() {
        this.thumbColor = Tema.BG_HOVER;
        this.trackColor = Tema.BG_MAIN;
    }

    @Override
    protected JButton createDecreaseButton(int orientacao) {
        return botaoInvisivel();
    }

    @Override
    protected JButton createIncreaseButton(int orientacao) {
        return botaoInvisivel();
    }

    private JButton botaoInvisivel() {
        JButton botao = new JButton();
        botao.setPreferredSize(new Dimension(0, 0));
        botao.setMinimumSize(new Dimension(0, 0));
        botao.setMaximumSize(new Dimension(0, 0));
        return botao;
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle limites) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.BG_HOVER);
        g2.fillRoundRect(limites.x + 3, limites.y + 2, limites.width - 6, limites.height - 4, 8, 8);
        g2.dispose();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle limites) {
        g.setColor(Tema.BG_MAIN);
        g.fillRect(limites.x, limites.y, limites.width, limites.height);
    }
}
