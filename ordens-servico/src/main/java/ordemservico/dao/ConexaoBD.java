package ordemservico.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Cuida da conexão com o banco. Usamos SQLite porque ele não precisa de
 * servidor nenhum instalado, fica tudo num arquivo "ordens.db" do lado do
 * programa. É só copiar a pasta pra outro PC que o histórico de ordens vai junto.
 */
public class ConexaoBD {

    private static final String URL = "jdbc:sqlite:ordens.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // roda na inicialização do programa, cria a tabela se ainda não existir
    public static void iniciarBanco() {
        String sql = "CREATE TABLE IF NOT EXISTS ordens (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cliente TEXT NOT NULL, " +
                "telefone TEXT, " +
                "aparelho TEXT NOT NULL, " +
                "defeito TEXT, " +
                "peca_usada TEXT, " +
                "valor REAL, " +
                "status TEXT, " +
                "data_entrada TEXT, " +
                "data_saida TEXT" +
                ")";

        try (Connection conexao = conectar();
             Statement stmt = conexao.createStatement()) {
            stmt.execute(sql);
            System.out.println("Banco pronto -> ordens.db");
        } catch (SQLException e) {
            System.out.println("Deu erro ao preparar o banco: " + e.getMessage());
        }
    }
}
