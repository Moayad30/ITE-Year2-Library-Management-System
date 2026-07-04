

public class Author {
    private String name;
    private int totalReads;

    public Author(String name) {
        this.name = name;
        this.totalReads = 0;
    }

    public String getName() { return name; }
    public int getTotalReads() { return totalReads; }
    public void increaseReads() { totalReads++; }


    public void restoreReads(int reads) {
        this.totalReads = reads;
    }
}
