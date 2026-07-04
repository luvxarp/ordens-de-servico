package ordemservico;

import ordemservico.dao.ConexaoBD;
import ordemservico.dao.OrdemServicoDAO;
import ordemservico.dao.Semeador;
import ordemservico.ui.JanelaPrincipal;
import ordemservico.ui.Tema;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        ConexaoBD.iniciarBanco();
        Semeador.semearSeVazio(new OrdemServicoDAO());

        SwingUtilities.invokeLater(() -> {
            Tema.aplicarTemaEscuro();
            JanelaPrincipal janela = new JanelaPrincipal();
            janela.setVisible(true);
        });
    }
}
