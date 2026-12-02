import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservaDAO {

    public String listarFuturas() throws SQLException {
        String sql = "SELECT r.id_reserva, h.nome AS hospede, q.numero AS quarto, c.nome AS categoria, "
                   + "r.data_entrada, r.data_saida "
                   + "FROM reserva r "
                   + "JOIN hospede h ON h.id_hospede = r.id_hospede "
                   + "JOIN quarto q ON q.id_quarto = r.id_quarto "
                   + "JOIN categoria_quarto c ON c.id_categoria = q.id_categoria "
                   + "WHERE r.situacao = 'ATIVA' AND r.data_entrada > CURRENT_DATE "
                   + "ORDER BY r.data_entrada";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return Util.paraJson(rs);
        }
    }

    // reservas ativas que ainda nao tiveram check-in
    public String listarAguardandoCheckin() throws SQLException {
        String sql = "SELECT r.id_reserva, h.nome AS hospede, q.numero AS quarto, "
                   + "r.data_entrada, r.data_saida "
                   + "FROM reserva r "
                   + "JOIN hospede h ON h.id_hospede = r.id_hospede "
                   + "JOIN quarto q ON q.id_quarto = r.id_quarto "
                   + "WHERE r.situacao = 'ATIVA' "
                   + "AND r.id_reserva NOT IN (SELECT id_reserva FROM hospedagem) "
                   + "ORDER BY r.data_entrada";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return Util.paraJson(rs);
        }
    }

    public void inserir(int idHospede, int idQuarto, int idRecepcionista, String entrada, String saida) throws SQLException {
        Date dataEntrada = Date.valueOf(entrada);
        Date dataSaida = Date.valueOf(saida);

        if (!dataSaida.after(dataEntrada)) {
            throw new SQLException("A data de saida deve ser depois da data de entrada.");
        }

        try (Connection con = Conexao.conectar()) {
            String sqlConflito = "SELECT COUNT(*) FROM reserva "
                               + "WHERE id_quarto = ? AND situacao = 'ATIVA' "
                               + "AND data_entrada < ? AND data_saida > ?";
            PreparedStatement psConflito = con.prepareStatement(sqlConflito);
            psConflito.setInt(1, idQuarto);
            psConflito.setDate(2, dataSaida);
            psConflito.setDate(3, dataEntrada);
            ResultSet rs = psConflito.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                throw new SQLException("O quarto ja possui reserva nesse periodo.");
            }

            String sql = "INSERT INTO reserva (id_hospede, id_quarto, id_recepcionista, data_entrada, data_saida) "
                       + "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idHospede);
            ps.setInt(2, idQuarto);
            ps.setInt(3, idRecepcionista);
            ps.setDate(4, dataEntrada);
            ps.setDate(5, dataSaida);
            ps.executeUpdate();
        }
    }

    public void cancelar(int idReserva) throws SQLException {
        String sql = "UPDATE reserva SET situacao = 'CANCELADA' "
                   + "WHERE id_reserva = ? AND situacao = 'ATIVA' "
                   + "AND id_reserva NOT IN (SELECT id_reserva FROM hospedagem)";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Reserva nao pode ser cancelada.");
            }
        }
    }
}
