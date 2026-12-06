package sn.isi.biblio;

import org.junit.jupiter.api.Test;
import sn.isi.biblio.model.StatRow;
import sn.isi.biblio.service.StatsService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StatsServiceTest {

    private final StatsService statsService = new StatsService();

    @Test
    void occupancyRateIsBetweenZeroAndHundred() {
        double rate = statsService.occupancyRate();
        assertTrue(rate >= 0 && rate <= 100);
    }

    @Test
    void topBooksRespectsLimitAndOrder() {
        List<StatRow> rows = statsService.topBorrowedBooks(5);
        assertTrue(rows.size() <= 5);
        for (int i = 1; i < rows.size(); i++) {
            assertTrue(rows.get(i - 1).getTotal() >= rows.get(i).getTotal());
        }
    }
}