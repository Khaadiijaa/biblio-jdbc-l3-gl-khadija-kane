package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String COLUMNS =
            "id, student_id, book_id, loan_date, due_date, return_date, penalty";

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setStudentId(rs.getInt("student_id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setLoanDate(rs.getObject("loan_date", LocalDate.class));
        loan.setDueDate(rs.getObject("due_date", LocalDate.class));
        loan.setReturnDate(rs.getObject("return_date", LocalDate.class));
        loan.setPenalty(rs.getInt("penalty"));
        return loan;
    }

    @Override
    public Loan save(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, loan);
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Loan save(Connection cnx, Loan loan) {
        String sql = "INSERT INTO loan (student_id, book_id, loan_date, due_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getStudentId());
            ps.setInt(2, loan.getBookId());
            ps.setObject(3, loan.getLoanDate());
            ps.setObject(4, loan.getDueDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    loan.setId(keys.getInt(1));
                }
            }
            return loan;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'emprunt impossible", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, int id) {
        String sql = "SELECT " + COLUMNS + " FROM loan WHERE id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'emprunt impossible", e);
        }
    }

    @Override
    public List<Loan> findAll() {
        return queryList("SELECT " + COLUMNS + " FROM loan ORDER BY loan_date DESC, id DESC", null);
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE loan SET due_date = ?, return_date = ?, penalty = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setObject(1, loan.getDueDate());
            ps.setObject(2, loan.getReturnDate(), Types.DATE);
            ps.setInt(3, loan.getPenalty());
            ps.setInt(4, loan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification de l'emprunt impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM loan WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de l'emprunt impossible", e);
        }
    }

    @Override
    public int countActiveByStudent(Connection cnx, int studentId) {
        return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL", studentId);
    }

    @Override
    public int countOverdueByStudent(Connection cnx, int studentId) {
        return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ? "
                + "AND return_date IS NULL AND due_date < CURRENT_DATE", studentId);
    }

    @Override
    public boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty) {
        String sql = "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setObject(1, returnDate);
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Enregistrement du retour impossible", e);
        }
    }

    @Override
    public List<Loan> findByStudent(int studentId) {
        return queryList("SELECT " + COLUMNS + " FROM loan WHERE student_id = ? "
                + "ORDER BY loan_date DESC, id DESC", studentId);
    }

    @Override
    public List<Loan> findActive() {
        return queryList("SELECT " + COLUMNS + " FROM loan WHERE return_date IS NULL ORDER BY due_date", null);
    }

    @Override
    public List<Loan> findOverdue() {
        return queryList("SELECT " + COLUMNS + " FROM loan WHERE return_date IS NULL "
                + "AND due_date < CURRENT_DATE ORDER BY due_date", null);
    }

    private int count(Connection cnx, String sql, int param) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage des emprunts impossible", e);
        }
    }

    private List<Loan> queryList(String sql, Integer param) {
        List<Loan> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Lecture des emprunts impossible", e);
        }
    }
}