package sn.isi.biblio.model;

public class StatRow {
    private final String label;
    private final int total;

    public StatRow(String label, int total) {
        this.label = label;
        this.total = total;
    }

    public String getLabel() { return label; }
    public int getTotal() { return total; }

    @Override
    public String toString() {
        return label + " : " + total;
    }
}