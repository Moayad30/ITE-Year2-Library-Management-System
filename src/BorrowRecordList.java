



import java.util.ArrayList;
import java.util.List;

public class BorrowRecordList {
    private class Node {
        BorrowRecord record;
        Node next;

        Node(BorrowRecord record) {
            this.record = record;
        }
    }

    private Node head;

    public void add(BorrowRecord record) {
        Node node = new Node(record);
        node.next = head;
        head = node;
    }

    public BorrowRecord findById(String recordId) {
        Node current = head;
        while (current != null) {
            if (current.record.getRecordId().equalsIgnoreCase(recordId)) {
                return current.record;
            }
            current = current.next;
        }
        return null;
    }



    public BorrowRecord findActive(String isbn, String memberId) {
        Node current = head;
        while (current != null) {
            BorrowRecord record = current.record;
            if (record.getIsbn().equalsIgnoreCase(isbn)
                    && record.getMemberId().equalsIgnoreCase(memberId)
                    && BorrowRecord.ACTIVE.equals(record.getStatus())) {
                return record;
            }
            current = current.next;
        }
        return null;
    }


    public boolean hasActiveBook(String isbn) {
        Node current = head;
        while (current != null) {
            BorrowRecord record = current.record;
            if (record.getIsbn().equalsIgnoreCase(isbn)
                    && BorrowRecord.ACTIVE.equals(record.getStatus())) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public List<BorrowRecord> allRecords() {
        List<BorrowRecord> records = new ArrayList<BorrowRecord>();
        Node current = head;
        while (current != null) {
            records.add(current.record);
            current = current.next;
        }
        return records;
    }

    public List<BorrowRecord> activeRecords() {
        List<BorrowRecord> records = new ArrayList<BorrowRecord>();
        Node current = head;
        while (current != null) {
            if (BorrowRecord.ACTIVE.equals(current.record.getStatus())) {
                records.add(current.record);
            }
            current = current.next;
        }
        return records;
    }
}
