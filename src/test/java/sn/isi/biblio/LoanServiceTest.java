package sn.isi.biblio;

import org.junit.jupiter.api.Test;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.service.LoanService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class LoanServiceTest {

    private static final int OVERDUE_STUDENT_ID = 10;
    private static final int BOOK_ID = 1;

    private final LoanService loanService = new LoanService();
    private final LoanDao loanDao = new LoanDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();

    @Test
    void refusedLoanLeavesDatabaseUnchanged() {
        assumeTrue(loanService.listOverdue().stream()
                        .anyMatch(l -> l.getStudentId() == OVERDUE_STUDENT_ID),
                "Jeu de donnees data.sql requis : l'etudiant 10 doit avoir un emprunt en retard");

        int loansBefore = loanDao.findAll().size();
        int stockBefore = bookDao.findById(BOOK_ID).orElseThrow().getAvailableCopies();

        assertThrows(BusinessRuleException.class,
                () -> loanService.borrowBook(OVERDUE_STUDENT_ID, BOOK_ID));

        assertEquals(loansBefore, loanDao.findAll().size(), "Aucun emprunt ne doit etre cree");
        assertEquals(stockBefore, bookDao.findById(BOOK_ID).orElseThrow().getAvailableCopies(),
                "Le stock ne doit pas changer");
    }

    @Test
    void loanForUnknownStudentIsRefusedAndRolledBack() {
        int loansBefore = loanDao.findAll().size();
        int stockBefore = bookDao.findById(BOOK_ID).orElseThrow().getAvailableCopies();

        assertThrows(BusinessRuleException.class,
                () -> loanService.borrowBook(999999, BOOK_ID));

        assertEquals(loansBefore, loanDao.findAll().size());
        assertEquals(stockBefore, bookDao.findById(BOOK_ID).orElseThrow().getAvailableCopies());
    }
}