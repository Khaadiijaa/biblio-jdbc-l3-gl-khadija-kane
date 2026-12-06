package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;
import sn.isi.biblio.model.StatRow;

import java.util.List;

public class StatsService {

    private final StatsDao dao = new StatsDaoImpl();

    public List<StatRow> topBorrowedBooks(int limit) {
        return dao.topBorrowedBooks(limit);
    }

    public List<StatRow> loansByCategory() {
        return dao.loansByCategory();
    }

    public List<StatRow> topStudents(int limit) {
        return dao.topStudents(limit);
    }

    public double occupancyRate() {
        return dao.occupancyRate();
    }
}