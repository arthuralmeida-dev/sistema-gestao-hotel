import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HospedagemDAO {

    private static final String DIARIAS =
        "GREATEST(1, COALESCE(hp.data_checkout, CURRENT_TIMESTAMP)::date - hp.data_checkin::date)";

    public String listarOcupados() throws SQLException {
        String sql = "SELECT hp.id_hospedagem, q.numero AS quarto, c.nome AS categoria, h.nome AS hospede, "
                   + "TO_CHAR(hp.data_checkin, 'YYYY-MM-DD HH24:MI') AS data_checkin, r.data_saida AS saida_prevista "
                   + "FROM hospedagem hp "
                   + "JOIN reserva r ON r.id_reserva = hp.id_reserva "
                   + "JOIN hospede h ON h.id_hospede = r.id_hospede "
                   + "JOIN quarto q ON q.id_quarto = r.id_quarto "
                   + "JOIN categoria_quarto c ON c.id_categoria = q.id_categoria "
                   + "WHERE hp.data_checkout IS NULL "
                   + "ORDER BY q.numero";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return Util.paraJson(rs);
        }
    }

    public String listarTodas() throws SQLException {
        String sql = "SELECT hp.id_hospedagem, h.nome AS hospede, q.numero AS quarto, "
                   + "CASE WHEN hp.data_checkout IS NULL THEN 'EM ANDAMENTO' ELSE 'FINALIZADA' END AS situacao "
                   + "FROM hospedagem hp "
                   + "JOIN reserva r ON r.id_reserva = hp.id_reserva "
                   + "JOIN hospede h ON h.id_hospede = r.id_hospede "
                   + "JOIN quarto q ON q.id_quarto = r.id_quarto "
                   + "ORDER BY hp.data_checkout DESC NULLS FIRST, hp.data_checkin DESC";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return Util.paraJson(rs);
        }
    }

    public String listarPorMes(int mes, int ano) throws SQLException {
        String sql = "SELECT hp.id_hospedagem, h.nome AS hospede, q.numero AS quarto, "
                   + "TO_CHAR(hp.data_checkin, 'YYYY-MM-DD HH24:MI') AS data_checkin, "
                   + "TO_CHAR(hp.data_checkout, 'YYYY-MM-DD HH24:MI') AS data_checkout, "
                   + "rc.nome AS recepcionista "
                   + "FROM hospedagem hp "
                   + "JOIN reserva r ON r.id_reserva = hp.id_reserva "
                   + "JOIN hospede h ON h.id_hospede = r.id_hospede "
                   + "JOIN quarto q ON q.id_quarto = r.id_quarto "
                   + "JOIN recepcionista rc ON rc.id_recepcionista = hp.id_recepcionista_checkin "
                   + "WHERE EXTRACT(MONTH FROM hp.data_checkin) = ? AND EXTRACT(YEAR FROM hp.data_checkin) = ? "
                   + "ORDER BY hp.data_checkin";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mes);
            ps.setInt(2, ano);
            ResultSet rs = ps.executeQuery();
            return Util.paraJson(rs);
        }
    }

    public String buscarConta(int idHospedagem) throws SQLException {
        String sql = "SELECT hp.id_hospedagem, h.nome AS hospede, h.cpf, q.numero AS quarto, c.nome AS categoria, "
                   + "TO_CHAR(hp.data_checkin, 'YYYY-MM-DD HH24:MI') AS data_checkin, "
                   + "TO_CHAR(hp.data_checkout, 'YYYY-MM-DD HH24:MI') AS data_checkout, "
                   + DIARIAS + " AS qtd_diarias, "
                   + "hp.valor_diaria, "
                   + DIARIAS + " * hp.valor_diaria AS total_diarias, "
                   + "COALESCE((SELECT SUM(co.quantidade * co.valor_unitario) FROM consumo co "
                   + "WHERE co.id_hospedagem = hp.id_hospedagem), 0) AS total_consumos "
                   + "FROM hospedagem hp "
                   + "JOIN reserva r ON r.id_reserva = hp.id_reserva "
                   + "JOIN hospede h ON h.id_hospede = r.id_hospede "
                   + "JOIN quarto q ON q.id_quarto = r.id_quarto "
                   + "JOIN categoria_quarto c ON c.id_categoria = q.id_categoria "
                   + "WHERE hp.id_hospedagem = ?";
        try (Connection con = Conexao.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idHospedagem);
            ResultSet rs = ps.executeQuery();
            return Util.paraJson(rs);
        }
    }

    public void fazerCheckin(int idReserva, int idRecepcionista) throws SQLException {
        try (Connection con = Conexao.conectar()) {
            String sqlOcupado = "SELECT COUNT(*) FROM hospedagem hp "
                              + "JOIN reserva r ON r.id_reserva = hp.id_reserva "
                              + "WHERE hp.data_checkout IS NULL "
                              + "AND r.id_quarto = (SELECT id_quarto FROM reserva WHERE id_reserva = ?)";
            PreparedStatement psOcupado = con.prepareStatement(sqlOcupado);
            psOcupado.setInt(1, idReserva);
            ResultSet rs = psOcupado.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                throw new SQLException("O quarto desta reserva ainda esta ocupado.");
            }

            String sql = "INSERT INTO hospedagem (id_reserva, id_recepcionista_checkin, valor_diaria) "
                       + "SELECT r.id_reserva, ?, c.valor_diaria "
                       + "FROM reserva r "
                       + "JOIN quarto q ON q.id_quarto = r.id_quarto "
                       + "JOIN categoria_quarto c ON c.id_categoria = q.id_categoria "
                       + "WHERE r.id_reserva = ? AND r.situacao = 'ATIVA' AND r.data_entrada <= CURRENT_DATE";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idRecepcionista);
            ps.setInt(2, idReserva);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Reserva nao esta ativa ou a data de entrada ainda nao chegou.");
            }
        }
    }

    public void fazerCheckout(int idHospedagem, int idRecepcionista) throws SQLException {
        try (Connection con = Conexao.conectar()) {
            String sql = "UPDATE hospedagem SET data_checkout = CURRENT_TIMESTAMP, id_recepcionista_checkout = ? "
                       + "WHERE id_hospedagem = ? AND data_checkout IS NULL";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idRecepcionista);
            ps.setInt(2, idHospedagem);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Hospedagem nao encontrada ou check-out ja realizado.");
            }

            String sqlReserva = "UPDATE reserva SET situacao = 'CONCLUIDA' "
                              + "WHERE id_reserva = (SELECT id_reserva FROM hospedagem WHERE id_hospedagem = ?)";
            PreparedStatement psReserva = con.prepareStatement(sqlReserva);
            psReserva.setInt(1, idHospedagem);
            psReserva.executeUpdate();
        }
    }
}
