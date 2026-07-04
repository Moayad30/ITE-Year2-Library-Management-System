

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WaitingRequest implements Comparable<WaitingRequest> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String isbn;
    private String memberId;
    private String memberName;
    private String memberType;
    private int priority;
    private LocalDateTime requestDate;
    private long orderNumber;

    public WaitingRequest(String isbn, String memberId, String memberName, String memberType,
                          int priority, LocalDateTime requestDate, long orderNumber) {
        this.isbn = isbn;
        this.memberId = memberId;
        this.memberName = memberName;
        this.memberType = memberType;
        this.priority = priority;
        this.requestDate = requestDate;
        this.orderNumber = orderNumber;
    }

    public String getIsbn() { return isbn; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getMemberType() { return memberType; }
    public int getPriority() { return priority; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public long getOrderNumber() { return orderNumber; }

    public String getFormattedDate() {
        return requestDate.format(FORMATTER);
    }



    public int compareTo(WaitingRequest other) {
        if (priority != other.priority) {
            return other.priority - priority;
        }
        return (int) (orderNumber - other.orderNumber);
    }


    public String toStorageLine() {
        return isbn + ";" + memberId + ";" + memberName + ";" + memberType + ";"
                + priority + ";" + requestDate.format(FORMATTER) + ";" + orderNumber;
    }


    public static WaitingRequest fromStorageLine(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length < 7) return null;
        LocalDateTime date = LocalDateTime.parse(parts[5], FORMATTER);
        int priority = Integer.parseInt(parts[4]);
        long orderNumber = Long.parseLong(parts[6]);
        return new WaitingRequest(parts[0], parts[1], parts[2], parts[3],
                priority, date, orderNumber);
    }
}
