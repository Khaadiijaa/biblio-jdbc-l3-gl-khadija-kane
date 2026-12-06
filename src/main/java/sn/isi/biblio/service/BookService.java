package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.BookDetail;

import java.util.List;

public class BookService {

    private final BookDao bookDao = new BookDaoImpl();
    private final CategoryDao categoryDao = new CategoryDaoImpl();
    private final AuthorDao authorDao = new AuthorDaoImpl();

    public Book add(String isbn, String title, Integer year, String publisher, Integer pages,
                    int totalCopies, int categoryId, int authorId) {
        checkFields(isbn, title, totalCopies);
        checkReferences(categoryId, authorId);
        return bookDao.save(new Book(isbn.trim(), title.trim(), year, blankToNull(publisher),
                pages, totalCopies, categoryId, authorId));
    }

    public void update(int id, String isbn, String title, Integer year, String publisher, Integer pages,
                       int totalCopies, int categoryId, int authorId) {
        checkFields(isbn, title, totalCopies);
        checkReferences(categoryId, authorId);
        Book book = bookDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable."));
        book.setIsbn(isbn.trim());
        book.setTitle(title.trim());
        book.setPublicationYear(year);
        book.setPublisher(blankToNull(publisher));
        book.setPageCount(pages);
        book.setTotalCopies(totalCopies);
        book.setCategoryId(categoryId);
        book.setAuthorId(authorId);
        bookDao.update(book);
    }

    public void assignAuthor(int bookId, int authorId) {
        Book book = bookDao.findById(bookId)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable."));
        authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable."));
        book.setAuthorId(authorId);
        bookDao.update(book);
    }

    public void delete(int id) {
        bookDao.findById(id).orElseThrow(() -> new BusinessRuleException("Livre introuvable."));
        if (bookDao.countActiveLoans(id) > 0) {
            throw new BusinessRuleException("Suppression refusee : un emprunt est en cours pour ce livre.");
        }
        bookDao.deleteById(id);
    }

    public List<Book> listAll() {
        return bookDao.findAll();
    }

    public List<Book> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessRuleException("Saisissez un mot-cle.");
        }
        return bookDao.search(keyword.trim());
    }

    public List<Book> booksOfAuthor(int authorId) {
        authorDao.findById(authorId).orElseThrow(() -> new BusinessRuleException("Auteur introuvable."));
        return bookDao.findByAuthor(authorId);
    }

    public BookDetail detail(int id) {
        return bookDao.findDetailById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable."));
    }

    private void checkFields(String isbn, String title, int totalCopies) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new BusinessRuleException("L'ISBN est obligatoire.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessRuleException("Le titre est obligatoire.");
        }
        if (totalCopies < 0) {
            throw new BusinessRuleException("Le nombre d'exemplaires ne peut pas etre negatif.");
        }
    }

    private void checkReferences(int categoryId, int authorId) {
        categoryDao.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleException("Categorie introuvable."));
        authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable."));
    }

    private String blankToNull(String text) {
        return (text == null || text.trim().isEmpty()) ? null : text.trim();
    }
}