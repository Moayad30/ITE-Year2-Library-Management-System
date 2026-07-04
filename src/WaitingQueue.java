



import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

public class WaitingQueue {
    private PriorityQueue<WaitingRequest> queue = new PriorityQueue<WaitingRequest>();
    private long orderCounter = 1;

    public WaitingRequest createRequest(String isbn, String memberId, String memberName,
                                        String memberType, int priority) {
        return new WaitingRequest(isbn, memberId, memberName, memberType, priority,
                LocalDateTime.now(), orderCounter++);
    }

    public void add(WaitingRequest request) {
        queue.add(request);
    }


    public void syncOrderCounter(long maxOrderNumber) {
        if (maxOrderNumber >= orderCounter) {
            orderCounter = maxOrderNumber + 1;
        }
    }

    public boolean exists(String isbn, String memberId) {
        for (WaitingRequest request : queue) {
            if (request.getIsbn().equalsIgnoreCase(isbn)
                    && request.getMemberId().equalsIgnoreCase(memberId)) {
                return true;
            }
        }
        return false;
    }


    public WaitingRequest pollForBook(String isbn) {
        List<WaitingRequest> temp = new ArrayList<WaitingRequest>();
        WaitingRequest selected = null;
        while (!queue.isEmpty()) {
            WaitingRequest request = queue.poll();
            if (selected == null && request.getIsbn().equalsIgnoreCase(isbn)) {
                selected = request;
                break;
            }
            temp.add(request);
        }
        queue.addAll(temp);
        return selected;
    }

    public List<WaitingRequest> allRequests() {
        List<WaitingRequest> requests = new ArrayList<WaitingRequest>(queue);
        Collections.sort(requests);
        return requests;
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
