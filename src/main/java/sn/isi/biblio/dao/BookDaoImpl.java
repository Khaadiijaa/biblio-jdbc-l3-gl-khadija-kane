package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.BookDetail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    private static final String COLUMNS = "b.id, b.isbn, b.title, b.publication_year, b.publisher, "
            + "b.page_count, b.total_copies, b.available_copies, b.category_id, b.author_id";

    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setPublicationYear(rs.getObject("publication_year", Integer.class));
        book.setPublisher(rs.getString("publisher"));
        book.setPageCount(rs.getObject("page_count", Integer.class));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setCategoryId(rs.getInt("category_id"));
        book.setAuthorId(rs.getInt("author_id"));
        return book;
    }

    @Override
    public Book save(Book book) {
        String sql = "INSERT INTO book (isbn, title, publication_year, publisher, page_count, "
                + "total_copies, available_copies, category_id, author_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setObject(3, book.getPublicationYear(), Types.INTEGER);
            ps.setString(4, book.getPublisher());
            ps.setObject(5, book.getPageCount(), Types.INTEGER);
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getTotalCopies());
            ps.setInt(8, book.getCategoryId());
            ps.setInt(9, book.getAuthorId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setId(keys.getInt(1));
                    book.setAvailableCopies(book.getTotalCopies());
                }
            }
            return book;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter le livre (ISBN deja utilise ?)", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException e) {
            throw new DaoException("Lecture du livre impossible", e);
        }
    }

    @Override
    public Optional<Book> findById(Connection cnx, int id) {
        String sql = "SELECT " + COLUMNS + " FROM book b WHERE b.id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture du livre impossible", e);
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM book b ORDER BY b.title";
        List<Book> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Lecture des livres impossible", e);
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE book SET isbn = ?, title = ?, publication_year = ?, publisher = ?, "
                + "page_count = ?, available_copies = available_copies + (? - total_copies), "
                + "total_copies = ?, category_id = ?, author_id = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setObject(3, book.getPublicationYear(), Types.INTEGER);
            ps.setString(4, book.getPublisher());
            ps.setObject(5, book.getPageCount(), Types.INTEGER);
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getTotalCopies());
            ps.setInt(8, book.getCategoryId());
            ps.setInt(9, book.getAuthorId());
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Modification impossible (ISBN deja utilise ou stock incoherent ?)", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Suppression impossible (des emprunts concernent ce livre ?)", e);
        }
    }

    @Override
    public List<Book> search(String keyword) {
        String sql = "SELECT " + COLUMNS + " FROM book b "
                + "JOIN author a ON a.id = b.author_id "
                + "JOIN category c ON c.id = b.category_id "
                + "WHERE LOWER(b.title) LIKE ? OR LOWER(b.isbn) LIKE ? "
                + "OR LOWER(a.last_name) LIKE ? OR LOWER(a.first_name) LIKE ? "
                + "OR LOWER(c.label) LIKE ? ORDER BY b.title";
        String pattern = "%" + keyword.toLowerCase() + "%";
        List<Book> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Recherche de livres impossible", e);
        }
    }

    @Override
    public List<Book> findByAuthor(int authorId) {
        String sql = "SELECT " + COLUMNS + " FROM book b WHERE b.author_id = ? ORDER BY b.title";
        List<Book> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Lecture des livres de l'auteur impossible", e);
        }
    }

    @Override
    public Optional<BookDetail> findDetailById(int id) {
        String sql = "SELECT " + COLUMNS + ", a.first_name AS author_first_name, "
                + "a.last_name AS author_last_name, c.label AS category_label "
                + "FROM book b JOIN author a ON a.id = b.author_id "
                + "JOIN category c ON c.id = b.category_id WHERE b.id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                String first = rs.getString("author_first_name");
                String authorName = (first == null ? "" : first + " ") + rs.getString("author_last_name");
                return Optional.of(new BookDetail(mapRow(rs), authorName, rs.getString("category_label")));
            }
        } catch (SQLException e) {
            throw new DaoException("Lecture du detail du livre impossible", e);
        }
    }

    @Override
    public int countActiveLoans(int bookId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DaoException("Comptage des emprunts impossible", e);
        }
    }

    @Override
    public boolean decrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies - 1 "
                + "WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Mise a jour du stock impossible", e);
        }
    }

    @Override
    public boolean incrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies + 1 "
                + "WHERE id = ? AND available_copies < total_copies";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Mise a jour du stock impossible", e);
        }
    }
}