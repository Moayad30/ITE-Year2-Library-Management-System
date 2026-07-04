

public class Member {
    public static final String STUDENT  = "STUDENT";
    public static final String GRADUATE = "GRADUATE";

    private String memberId;
    private String name;
    private String type;
    private int currentBorrows;

    public Member(String memberId, String name, String type) {
        this.memberId = memberId;
        this.name = name;
        this.type = type;
        this.currentBorrows = 0;
    }

    public String getMemberId() { return memberId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCurrentBorrows() { return currentBorrows; }

    public int getMaxBorrows() {
        return GRADUATE.equals(type) ? 5 : 3;
    }

    public int getPriority() {
        return GRADUATE.equals(type) ? 2 : 1;
    }

    public boolean canBorrowMore() {
        return currentBorrows < getMaxBorrows();
    }

    public void increaseBorrows() { currentBorrows++; }

    public void decreaseBorrows() {
        if (currentBorrows > 0) currentBorrows--;
    }



    public void restoreBorrows(int count) {
        this.currentBorrows = count;
    }
}
