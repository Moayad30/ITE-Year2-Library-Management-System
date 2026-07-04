

public class Book {
    private String isbn;
    private String title;
    private String authorName;
    private int totalCopies;
    private int availableCopies;
    private int borrowCount;

    public Book(String isbn, String title, String authorName, int totalCopies) {
        this.isbn = isbn;
        this.title = title;
        this.authorName = authorName;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.borrowCount = 0;
    }

    public String getIsbn() { return isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getBorrowedCopies() { return totalCopies - availableCopies; }
    public int getBorrowCount() { return borrowCount; }

    public void increaseBorrowCount() { borrowCount++; }

    public boolean borrowOneCopy() {
        if (availableCopies <= 0) return false;
        availableCopies--;
        increaseBorrowCount();
        return true;
    }

    public void returnOneCopy() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }


    public boolean setTotalCopies(int newTotalCopies) {
        int borrowed = getBorrowedCopies();
        if (newTotalCopies < borrowed) return false;
        totalCopies = newTotalCopies;
        availableCopies = newTotalCopies - borrowed;
        return true;
    }



    public void restoreState(int availableCopies, int borrowCount) {
        this.availableCopies = availableCopies;
        this.borrowCount = borrowCount;
    }
}
