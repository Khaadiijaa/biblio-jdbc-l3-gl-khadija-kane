package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {

    private static final String COLUMNS = "id, last_name, first_name, nationality";

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(rs.getInt("id"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("nationality"));
    }

    @Override
    public Author save(Author author) {
        String sql = "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    author.setId(keys.getInt(1));
                }
            }
            return author;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'auteur", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        String sql = "SELECT " + COLUMNS + " FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de l'auteur impossible", e);
        }
    }

    @Override
    public List<Author> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM author ORDER BY last_name, first_name";
        List<Author> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Lecture des auteurs impossible", e);
        }
    }

    @Override
    public boolean update(Author author) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.setInt(4, author.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification de l'auteur impossible", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de l'auteur impossible", e);
        }
    }

    @Override
    public List<Author> findByName(String keyword) {
        String sql = "SELECT " + COLUMNS + " FROM author "
                + "WHERE LOWER(last_name) LIKE ? OR LOWER(first_name) LIKE ? "
                + "ORDER BY last_name, first_name";
        String pattern = "%" + keyword.toLowerCase() + "%";
        List<Author> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Recherche d'auteur impossible", e);
        }
    }

    @Override
    public int countBooks(int authorId) {
        String sql = "SELECT COUNT(*) FROM book WHERE author_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage des livres impossible", e);
        }
    }
}