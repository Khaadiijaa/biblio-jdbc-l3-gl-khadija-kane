package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.BookDetail;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {
    List<Book> search(String keyword);

    List<Book> findByAuthor(int authorId);

    Optional<BookDetail> findDetailById(int id);

    int countActiveLoans(int bookId);

    Optional<Book> findById(Connection cnx, int id);

    boolean decrementAvailableCopies(Connection cnx, int bookId);

    boolean incrementAvailableCopies(Connection cnx, int bookId);
}