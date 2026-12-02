import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HospedeDAO {

    public String listar() throws SQLException {
        String sql = "SELECT id_hospede, nome, cpf, telefone, email, data_nascimento "
                   + "FROM hospede ORDER BY nome";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return Util.paraJson(rs);
        }
    }

    public void inserir(String nome, String cpf, String telefone, String email, String dataNascimento) throws SQLException {
        String sql = "INSERT INTO hospede (nome, cpf, telefone, email, data_nascimento) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, cpf);
            ps.setString(3, telefone);
            ps.setString(4, email);
            if (dataNascimento == null || dataNascimento.isEmpty()) {
                ps.setNull(5, java.sql.Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(dataNascimento));
            }
            ps.executeUpdate();
        }
    }
}
