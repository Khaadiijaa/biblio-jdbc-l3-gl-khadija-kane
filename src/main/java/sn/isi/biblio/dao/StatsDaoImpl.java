package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.StatRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    private StatRow mapRow(ResultSet rs) throws SQLException {
        return new StatRow(rs.getString("label"), rs.getInt("total"));
    }

    @Override
    public List<StatRow> topBorrowedBooks(int limit) {
        String sql = "SELECT b.title AS label, COUNT(l.id) AS total "
                + "FROM book b JOIN loan l ON l.book_id = b.id "
                + "GROUP BY b.id, b.title "
                + "ORDER BY total DESC, b.title "
                + "LIMIT ?";
        return query(sql, limit);
    }

    @Override
    public List<StatRow> loansByCategory() {
        String sql = "SELECT c.label AS label, COUNT(l.id) AS total "
                + "FROM category c "
                + "LEFT JOIN book b ON b.category_id = c.id "
                + "LEFT JOIN loan l ON l.book_id = b.id "
                + "GROUP BY c.id, c.label "
                + "ORDER BY total DESC, c.label";
        return query(sql, null);
    }

    @Override
    public List<StatRow> topStudents(int limit) {
        String sql = "SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(l.id) AS total "
                + "FROM student s JOIN loan l ON l.student_id = s.id "
                + "GROUP BY s.id, s.first_name, s.last_name "
                + "ORDER BY total DESC, s.last_name "
                + "LIMIT ?";
        return query(sql, limit);
    }

    @Override
    public double occupancyRate() {
        String sql = "SELECT COALESCE(ROUND(100.0 * (SUM(total_copies) - SUM(available_copies)) "
                + "/ NULLIF(SUM(total_copies), 0), 2), 0) AS rate FROM book";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("rate") : 0;
        } catch (SQLException e) {
            throw new DaoException("Calcul du taux d'occupation impossible", e);
        }
    }

    private List<StatRow> query(String sql, Integer limit) {
        List<StatRow> rows = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (limit != null) {
                ps.setInt(1, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new DaoException("Calcul des statistiques impossible", e);
        }
    }
}