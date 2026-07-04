package ordemservico.dao;

import ordemservico.modelo.OrdemServico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Aqui ficam todas as operações que falam direto com o banco.
 * A tela (JanelaPrincipal) nunca escreve SQL, ela só chama esses métodos.
 */
public class OrdemServicoDAO {

    public void inserir(OrdemServico o) {
        String sql = "INSERT INTO ordens (cliente, telefone, aparelho, defeito, peca_usada, valor, status, data_entrada, data_saida) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, o.getCliente());
            stmt.setString(2, o.getTelefone());
            stmt.setString(3, o.getAparelho());
            stmt.setString(4, o.getDefeito());
            stmt.setString(5, o.getPecaUsada());
            stmt.setDouble(6, o.getValor());
            stmt.setString(7, o.getStatus());
            stmt.setString(8, o.getDataEntrada());
            stmt.setString(9, o.getDataSaida());

            stmt.executeUpdate();
            System.out.println("Ordem inserida: " + o.getCliente() + " - " + o.getAparelho());

        } catch (SQLException e) {
            System.out.println("Erro ao inserir ordem: " + e.getMessage());
        }
    }

    public void atualizar(OrdemServico o) {
        String sql = "UPDATE ordens SET cliente = ?, telefone = ?, aparelho = ?, defeito = ?, " +
                "peca_usada = ?, valor = ?, status = ?, data_entrada = ?, data_saida = ? WHERE id = ?";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, o.getCliente());
            stmt.setString(2, o.getTelefone());
            stmt.setString(3, o.getAparelho());
            stmt.setString(4, o.getDefeito());
            stmt.setString(5, o.getPecaUsada());
            stmt.setDouble(6, o.getValor());
            stmt.setString(7, o.getStatus());
            stmt.setString(8, o.getDataEntrada());
            stmt.setString(9, o.getDataSaida());
            stmt.setInt(10, o.getId());

            stmt.executeUpdate();
            System.out.println("Ordem #" + o.getId() + " atualizada");

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar ordem: " + e.getMessage());
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM ordens WHERE id = ?";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Ordem #" + id + " excluída");

        } catch (SQLException e) {
            System.out.println("Erro ao excluir ordem: " + e.getMessage());
        }
    }

    public List<OrdemServico> listarTodas() {
        List<OrdemServico> lista = new ArrayList<>();
        String sql = "SELECT * FROM ordens ORDER BY id DESC";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(montarOrdem(rs));
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar ordens: " + e.getMessage());
        }

        return lista;
    }

    // busca por nome do cliente, aparelho ou status - usado na barra de busca da tela
    public List<OrdemServico> buscar(String termo) {
        List<OrdemServico> lista = new ArrayList<>();
        String sql = "SELECT * FROM ordens WHERE cliente LIKE ? OR aparelho LIKE ? OR status LIKE ? ORDER BY id DESC";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            String like = "%" + termo + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            stmt.setString(3, like);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarOrdem(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar ordens: " + e.getMessage());
        }

        return lista;
    }

    // monta um objeto OrdemServico a partir de uma linha do ResultSet
    private OrdemServico montarOrdem(ResultSet rs) throws SQLException {
        OrdemServico o = new OrdemServico();
        o.setId(rs.getInt("id"));
        o.setCliente(rs.getString("cliente"));
        o.setTelefone(rs.getString("telefone"));
        o.setAparelho(rs.getString("aparelho"));
        o.setDefeito(rs.getString("defeito"));
        o.setPecaUsada(rs.getString("peca_usada"));
        o.setValor(rs.getDouble("valor"));
        o.setStatus(rs.getString("status"));
        o.setDataEntrada(rs.getString("data_entrada"));
        o.setDataSaida(rs.getString("data_saida"));
        return o;
    }
}
