package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {
    Loan save(Connection cnx, Loan loan);

    Optional<Loan> findById(Connection cnx, int id);

    int countActiveByStudent(Connection cnx, int studentId);

    int countOverdueByStudent(Connection cnx, int studentId);

    boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty);

    List<Loan> findByStudent(int studentId);

    List<Loan> findActive();

    List<Loan> findOverdue();
}