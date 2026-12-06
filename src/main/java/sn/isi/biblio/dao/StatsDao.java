package sn.isi.biblio.dao;

import sn.isi.biblio.model.StatRow;

import java.util.List;

public interface StatsDao {
    List<StatRow> topBorrowedBooks(int limit);

    List<StatRow> loansByCategory();

    List<StatRow> topStudents(int limit);

    double occupancyRate();
}