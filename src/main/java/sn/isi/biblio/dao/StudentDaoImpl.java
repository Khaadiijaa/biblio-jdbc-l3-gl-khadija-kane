package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String COLUMNS = "id, student_number, last_name, first_name, email, program, level";

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student(rs.getString("student_number"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("email"),
                rs.getString("program"), rs.getString("level"));
        s.setId(rs.getInt("id"));
        return s;
    }

    @Override
    public Student save(Student student) {
        String sql = "INSERT INTO student (student_number, last_name, first_name, email, program, level) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getStudentNumber());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getFirstName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getProgram());
            ps.setString(6, student.getLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'etudiant (matricule ou email deja utilise ?)", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        String sql = "SELECT " + COLUMNS + " FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'etudiant impossible", e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM student ORDER BY last_name, first_name";
        List<Student> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Lecture des etudiants impossible", e);
        }
    }

    @Override
    public boolean update(Student student) {
        String sql = "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, "
                + "email = ?, program = ?, level = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, student.getStudentNumber());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getFirstName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getProgram());
            ps.setString(6, student.getLevel());
            ps.setInt(7, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification impossible (matricule ou email deja utilise ?)", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression impossible (cet etudiant a des emprunts ?)", e);
        }
    }

    @Override
    public List<Student> search(String keyword) {
        String sql = "SELECT " + COLUMNS + " FROM student "
                + "WHERE LOWER(student_number) LIKE ? OR LOWER(last_name) LIKE ? OR LOWER(first_name) LIKE ? "
                + "ORDER BY last_name, first_name";
        String pattern = "%" + keyword.toLowerCase() + "%";
        List<Student> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Recherche d'etudiant impossible", e);
        }
    }
}