import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConsumoDAO {

    public String listarPorHospedagem(int idHospedagem) throws SQLException {
        String sql = "SELECT p.nome AS produto, co.quantidade, co.valor_unitario, "
                   + "co.quantidade * co.valor_unitario AS subtotal, "
                   + "TO_CHAR(co.data_consumo, 'YYYY-MM-DD HH24:MI') AS data_consumo "
                   + "FROM consumo co "
                   + "JOIN produto p ON p.id_produto = co.id_produto "
                   + "WHERE co.id_hospedagem = ? "
                   + "ORDER BY co.data_consumo";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHospedagem);
            ResultSet rs = ps.executeQuery();
            return Util.paraJson(rs);
        }
    }

    public void lancar(int idHospedagem, int idProduto, int quantidade) throws SQLException {
        if (quantidade <= 0) {
            throw new SQLException("A quantidade deve ser maior que zero.");
        }
        String sql = "INSERT INTO consumo (id_hospedagem, id_produto, quantidade, valor_unitario) "
                   + "SELECT hp.id_hospedagem, p.id_produto, ?, p.preco "
                   + "FROM hospedagem hp, produto p "
                   + "WHERE hp.id_hospedagem = ? AND p.id_produto = ? AND hp.data_checkout IS NULL";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantidade);
            ps.setInt(2, idHospedagem);
            ps.setInt(3, idProduto);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("So e possivel lancar consumo em hospedagem em andamento.");
            }
        }
    }
}
