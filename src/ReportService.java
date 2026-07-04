






import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;


public class ReportService {


    public List<BorrowRecord> getOverdueRecords(List<BorrowRecord> allRecords) {
        List<BorrowRecord> overdue = new ArrayList<BorrowRecord>();
        java.time.LocalDate today = java.time.LocalDate.now();
        for (BorrowRecord record : allRecords) {
            if (BorrowRecord.ACTIVE.equals(record.getStatus())
                    && record.getExpectedReturnDate().isBefore(today)) {
                overdue.add(record);
            }
        }
        return overdue;
    }


    public List<Member> getTopReaders(List<Member> members) {
        List<Member> sorted = new ArrayList<Member>(members);
        Collections.sort(sorted, new Comparator<Member>() {
            public int compare(Member a, Member b) {
                return b.getCurrentBorrows() - a.getCurrentBorrows();
            }
        });
        return sorted;
    }


    public String getSummary(List<Book> books, Map<String, Author> authors, List<Member> members) {
        StringBuilder sb = new StringBuilder();
        sb.append("ملخص نظام المكتبة الرقمية\n");
        sb.append("================================\n\n");

        int totalCopies    = 0;
        int availableCopies = 0;
        for (Book book : books) {
            totalCopies    += book.getTotalCopies();
            availableCopies += book.getAvailableCopies();
        }
        sb.append("عدد العناوين: ").append(books.size()).append("\n");
        sb.append("إجمالي النسخ: ").append(totalCopies).append("\n");
        sb.append("النسخ المتوفرة: ").append(availableCopies).append("\n");
        sb.append("النسخ المستعارة: ").append(totalCopies - availableCopies).append("\n");
        sb.append("عدد المستعيرين: ").append(members.size()).append("\n\n");

        sb.append("أكثر 3 كتب استعارة:\n");
        List<Book> topBooks = sortBooksByBorrowCount(books);
        int limit = Math.min(3, topBooks.size());
        for (int i = 0; i < limit; i++) {
            Book b = topBooks.get(i);
            sb.append("  ").append(i + 1).append(". ").append(b.getTitle())
              .append(" (").append(b.getBorrowCount()).append(" مرة)\n");
        }

        sb.append("\nأكثر 3 مؤلفين قراءة:\n");
        List<Author> topAuthors = sortAuthorsByReads(authors);
        int aLimit = Math.min(3, topAuthors.size());
        for (int i = 0; i < aLimit; i++) {
            Author a = topAuthors.get(i);
            sb.append("  ").append(i + 1).append(". ").append(a.getName())
              .append(" (").append(a.getTotalReads()).append(" قراءة)\n");
        }
        return sb.toString();
    }


    public List<BorrowRecord> getActiveRecords(List<BorrowRecord> allRecords) {
        List<BorrowRecord> active = new ArrayList<BorrowRecord>();
        for (BorrowRecord record : allRecords) {
            if (BorrowRecord.ACTIVE.equals(record.getStatus())) {
                active.add(record);
            }
        }
        return active;
    }


    public List<Book> getMostAvailable(List<Book> books) {
        List<Book> sorted = new ArrayList<Book>(books);
        Collections.sort(sorted, new Comparator<Book>() {
            public int compare(Book a, Book b) {
                return b.getAvailableCopies() - a.getAvailableCopies();
            }
        });
        return sorted;
    }


    public String buildReport(List<Book> books, Map<String, Author> authors,
                              List<Member> members, List<BorrowRecord> allRecords) {
        StringBuilder report = new StringBuilder();

        report.append(getSummary(books, authors, members));
        report.append("\n");

        List<BorrowRecord> overdue = getOverdueRecords(allRecords);
        report.append("الكتب المتأخرة (").append(overdue.size()).append("):\n");
        if (overdue.isEmpty()) {
            report.append("  لا توجد كتب متأخرة.\n");
        } else {
            for (BorrowRecord rec : overdue) {
                report.append("  - سجل ").append(rec.getRecordId())
                      .append(" | ISBN: ").append(rec.getIsbn())
                      .append(" | المستعير: ").append(rec.getMemberName())
                      .append(" | كان يجب الإرجاع: ").append(rec.formatDate(rec.getExpectedReturnDate()))
                      .append("\n");
            }
        }

        report.append("\n");

        report.append("أكثر الكتب توفراً:\n");
        List<Book> available = getMostAvailable(books);
        int lim = Math.min(5, available.size());
        for (int i = 0; i < lim; i++) {
            Book b = available.get(i);
            report.append("  ").append(i + 1).append(". ").append(b.getTitle())
                  .append(" | متوفر: ").append(b.getAvailableCopies())
                  .append(" / ").append(b.getTotalCopies()).append("\n");
        }

        return report.toString();
    }

    private List<Book> sortBooksByBorrowCount(List<Book> books) {
        List<Book> copy = new ArrayList<Book>(books);
        Collections.sort(copy, new Comparator<Book>() {
            public int compare(Book a, Book b) {
                return b.getBorrowCount() - a.getBorrowCount();
            }
        });
        return copy;
    }

    private List<Author> sortAuthorsByReads(Map<String, Author> authors) {
        List<Author> copy = new ArrayList<Author>(authors.values());
        Collections.sort(copy, new Comparator<Author>() {
            public int compare(Author a, Author b) {
                return b.getTotalReads() - a.getTotalReads();
            }
        });
        return copy;
    }
}
