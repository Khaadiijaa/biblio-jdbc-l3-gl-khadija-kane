package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LoanService {

    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int PENALTY_PER_DAY = 100;

    private final LoanDao loanDao = new LoanDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();
    private final StudentDao studentDao = new StudentDaoImpl();

    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                checkBusinessRules(cnx, studentId, bookId);
                Loan loan = loanDao.save(cnx, new Loan(studentId, bookId));
                if (!bookDao.decrementAvailableCopies(cnx, bookId)) {
                    throw new BusinessRuleException("Aucun exemplaire disponible pour ce livre.");
                }
                cnx.commit();
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible", ex);
        }
    }

    public Loan returnBook(int loanId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(cnx, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Emprunt introuvable."));
                if (loan.getReturnDate() != null) {
                    throw new BusinessRuleException("Ce livre a deja ete rendu.");
                }
                LocalDate today = LocalDate.now();
                long lateDays = ChronoUnit.DAYS.between(loan.getDueDate(), today);
                int penalty = lateDays > 0 ? (int) lateDays * PENALTY_PER_DAY : 0;
                if (!loanDao.markReturned(cnx, loanId, today, penalty)) {
                    throw new BusinessRuleException("Retour impossible : emprunt deja cloture.");
                }
                if (!bookDao.incrementAvailableCopies(cnx, loan.getBookId())) {
                    throw new BusinessRuleException("Incoherence du stock pour ce livre.");
                }
                cnx.commit();
                loan.setReturnDate(today);
                loan.setPenalty(penalty);
                return loan;
            } catch (Exception ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible", ex);
        }
    }

    public List<Loan> listActive() {
        return loanDao.findActive();
    }

    public List<Loan> listOverdue() {
        return loanDao.findOverdue();
    }

    public List<Loan> historyOfStudent(int studentId) {
        studentDao.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("Etudiant introuvable."));
        return loanDao.findByStudent(studentId);
    }

    public long lateDays(Loan loan) {
        if (loan.getReturnDate() != null) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now()));
    }

    private void checkBusinessRules(Connection cnx, int studentId, int bookId) {
        studentDao.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("Etudiant introuvable."));
        Book book = bookDao.findById(cnx, bookId)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable."));
        if (book.getAvailableCopies() < 1) {
            throw new BusinessRuleException("Aucun exemplaire disponible pour ce livre.");
        }
        if (loanDao.countActiveByStudent(cnx, studentId) >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException("Cet etudiant a deja " + MAX_ACTIVE_LOANS + " emprunts en cours.");
        }
        if (loanDao.countOverdueByStudent(cnx, studentId) > 0) {
            throw new BusinessRuleException("Cet etudiant a un emprunt en retard.");
        }
    }
}