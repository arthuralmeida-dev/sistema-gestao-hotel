import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ListaDAO {

    private String consultar(String sql) throws SQLException {
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return Util.paraJson(rs);
        }
    }

    public String listarRecepcionistas() throws SQLException {
        return consultar("SELECT id_recepcionista, nome, cpf, telefone, turno "
                       + "FROM recepcionista ORDER BY nome");
    }

    public String listarCategorias() throws SQLException {
        return consultar("SELECT c.id_categoria, c.nome, c.descricao, c.capacidade, c.valor_diaria, "
                       + "COUNT(q.id_quarto) AS qtd_quartos "
                       + "FROM categoria_quarto c "
                       + "LEFT JOIN quarto q ON q.id_categoria = c.id_categoria "
                       + "GROUP BY c.id_categoria, c.nome, c.descricao, c.capacidade, c.valor_diaria "
                       + "ORDER BY c.valor_diaria");
    }

    public String listarQuartos() throws SQLException {
        return consultar("SELECT q.id_quarto, q.numero, q.andar, c.nome AS categoria, c.valor_diaria "
                       + "FROM quarto q "
                       + "JOIN categoria_quarto c ON c.id_categoria = q.id_categoria "
                       + "ORDER BY q.numero");
    }

    public String listarProdutos() throws SQLException {
        return consultar("SELECT id_produto, nome, preco FROM produto ORDER BY nome");
    }
}
