package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("label"));
    }

    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category (label) VALUES (?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getLabel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    category.setId(keys.getInt(1));
                }
            }
            return category;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter la categorie (libelle deja utilise ?)", e);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT id, label FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture de la categorie impossible", e);
        }
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, label FROM category ORDER BY label";
        List<Category> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Lecture des categories impossible", e);
        }
    }

    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, category.getLabel());
            ps.setInt(2, category.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification impossible (libelle deja utilise ?)", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression de la categorie impossible", e);
        }
    }

    @Override
    public Map<Category, Integer> findAllWithBookCount() {
        String sql = "SELECT c.id, c.label, COUNT(b.id) AS book_count "
                + "FROM category c LEFT JOIN book b ON b.category_id = c.id "
                + "GROUP BY c.id, c.label ORDER BY c.label";
        Map<Category, Integer> result = new LinkedHashMap<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(mapRow(rs), rs.getInt("book_count"));
            }
            return result;
        } catch (SQLException e) {
            throw new DaoException("Lecture des categories impossible", e);
        }
    }

    @Override
    public int countBooks(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage des livres impossible", e);
        }
    }
}