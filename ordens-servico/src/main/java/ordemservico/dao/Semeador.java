package ordemservico.dao;

import ordemservico.modelo.OrdemServico;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * Preenche o banco com algumas ordens de exemplo na primeira vez que o
 * programa roda (banco vazio), só pra já mostrar a interface funcionando
 * com dados de verdade. Cliente e telefone ficam propositalmente em branco,
 * pra você preencher depois com nomes e números reais de clientes da loja.
 */
public class Semeador {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // aparelho, defeito relatado, peça usada, status
    private static final String[][] AMOSTRAS = {
            {"iPhone 12", "Tela quebrada", "Tela frontal", "Entregue"},
            {"Samsung Galaxy A54", "Não liga", "Placa de carga", "Pronto"},
            {"Notebook Dell Inspiron 15", "Lentidão extrema", "SSD 480GB", "Em conserto"},
            {"Notebook Lenovo Ideapad", "Não segura a carga da bateria", "Bateria", "Aguardando peça"},
            {"PC Gamer (montado)", "Não liga / sem vídeo", "Fonte ATX 500W", "Em análise"},
            {"iPhone SE", "Bateria viciada, desliga sozinho", "Bateria", "Entregue"},
            {"Samsung Galaxy S21", "Tela com listras coloridas", "Tela AMOLED", "Aguardando peça"},
            {"Notebook Acer Aspire 5", "Teclado com teclas travando", "Teclado ABNT2", "Pronto"},
            {"Tablet Samsung Tab A", "Não reconhece o carregador", "Conector de carga", "Em conserto"},
            {"PC de escritório", "Muito lento, cheio de vírus", "Formatação + SSD novo", "Entregue"},
            {"iPhone 13", "Câmera traseira não foca", "Módulo de câmera", "Em análise"},
            {"Notebook Positivo", "Tela com manchas escuras", "Tela LED 14 polegadas", "Aguardando peça"}
    };

    private static final double[] VALORES = {
            280, 190, 350, 220, 150, 210, 480, 90, 130, 200, 260, 300
    };

    private Semeador() {
    }

    public static void semearSeVazio(OrdemServicoDAO dao) {
        List<OrdemServico> existentes = dao.listarTodas();
        if (!existentes.isEmpty()) {
            return; // já tem ordens cadastradas, não mexe em nada
        }

        Random sorteio = new Random();

        for (int i = 0; i < AMOSTRAS.length; i++) {
            OrdemServico o = new OrdemServico();

            // propositalmente em branco: preencha com um cliente de verdade
            // clicando na linha e editando pela interface
            o.setCliente("");
            o.setTelefone("");

            o.setAparelho(AMOSTRAS[i][0]);
            o.setDefeito(AMOSTRAS[i][1]);
            o.setPecaUsada(AMOSTRAS[i][2]);
            o.setStatus(AMOSTRAS[i][3]);
            o.setValor(VALORES[i]);

            int diasAtras = 3 + sorteio.nextInt(28);
            LocalDate entrada = LocalDate.now().minusDays(diasAtras);
            o.setDataEntrada(entrada.format(FORMATO_DATA));

            if ("Entregue".equals(o.getStatus())) {
                LocalDate saida = entrada.plusDays(1 + sorteio.nextInt(5));
                o.setDataSaida(saida.format(FORMATO_DATA));
            } else {
                o.setDataSaida("");
            }

            dao.inserir(o);
        }

        System.out.println("Banco semeado com " + AMOSTRAS.length + " ordens de exemplo (cliente/telefone em branco).");
    }
}
