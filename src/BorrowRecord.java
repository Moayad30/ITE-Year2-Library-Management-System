

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BorrowRecord {
    public static final String ACTIVE = "ACTIVE";
    public static final String DONE = "DONE";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private String recordId;
    private String isbn;
    private String memberId;
    private String memberName;
    private LocalDate borrowDate;
    private LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;
    private String status;

    public BorrowRecord(String recordId, String isbn, String memberId, String memberName,
                        LocalDate borrowDate, LocalDate expectedReturnDate) {
        this.recordId = recordId;
        this.isbn = isbn;
        this.memberId = memberId;
        this.memberName = memberName;
        this.borrowDate = borrowDate;
        this.expectedReturnDate = expectedReturnDate;
        this.status = ACTIVE;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public String getStatus() {
        return status;
    }


    public void markReturned(LocalDate returnDate) {
        this.actualReturnDate = returnDate;
        this.status = DONE;
    }


    public String formatDate(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.format(FORMATTER);
    }




    public String toStorageLine() {
        String actual = (actualReturnDate == null) ? "-" : actualReturnDate.format(FORMATTER);

        return recordId + ";" + isbn + ";" + memberId + ";" + memberName + ";"
                + borrowDate.format(FORMATTER) + ";" + expectedReturnDate.format(FORMATTER)
                + ";" + actual + ";" + status;
    }



    public static BorrowRecord fromStorageLine(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length < 8) return null;
        LocalDate borrowDate = LocalDate.parse(parts[4], FORMATTER);
        LocalDate expectedDate = LocalDate.parse(parts[5], FORMATTER);
        BorrowRecord record = new BorrowRecord(parts[0], parts[1], parts[2], parts[3],
                borrowDate, expectedDate);
        if (!"-".equals(parts[6])) {
            record.markReturned(LocalDate.parse(parts[6], FORMATTER));
        }

        if (DONE.equals(parts[7]) && record.actualReturnDate == null) {
            record.status = DONE;
        }
        return record;
    }
}
