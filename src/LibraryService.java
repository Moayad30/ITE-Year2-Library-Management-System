










import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LibraryService {

    private BookAVL bookAVL = new BookAVL();

    private BorrowRecordList recordList = new BorrowRecordList();
    private WaitingQueue     waitingQueue = new WaitingQueue();
    private Map<String, Member> members  = new LinkedHashMap<String, Member>();
    private Map<String, Author> authors  = new LinkedHashMap<String, Author>();

    private ReportService reportService = new ReportService();
    private DataStorage   dataStorage   = new DataStorage();

    private int recordCounter = 1;

    public LibraryService() {
        loadAllData();
    }


    public String addBook(String isbn, String title, String authorName, int totalCopies) {
        String isbnErr = Validator.validateIsbn(isbn);
        if (isbnErr != null) return isbnErr;

        String titleErr = Validator.validateTitle(title);
        if (titleErr != null) return titleErr;

        String authorErr = Validator.validateAuthorName(authorName);
        if (authorErr != null) return authorErr;

        String copiesErr = Validator.validateCopies(totalCopies);
        if (copiesErr != null) return copiesErr;

        if (bookAVL.search(isbn.trim()) != null) {
            return "ISBN موجود مسبقاً. استخدم التعديل لتحديث بيانات الكتاب.";
        }

        Book book = new Book(isbn.trim(), title.trim(), authorName.trim(), totalCopies);
        bookAVL.insert(book);
        getOrCreateAuthor(authorName.trim());
        saveAllData();
        return "تمت إضافة الكتاب بنجاح.";
    }


    public String updateBook(String isbn, String title, String authorName, int totalCopies) {
        String isbnErr = Validator.validateIsbn(isbn);
        if (isbnErr != null) return isbnErr;

        Book book = bookAVL.search(isbn.trim());
        if (book == null) return "الكتاب غير موجود. تحقق من رقم ISBN.";

        String titleErr = Validator.validateTitle(title);
        if (titleErr != null) return titleErr;

        String authorErr = Validator.validateAuthorName(authorName);
        if (authorErr != null) return authorErr;

        String copiesErr = Validator.validateCopies(totalCopies);
        if (copiesErr != null) return copiesErr;

        if (!book.setTotalCopies(totalCopies)) {
            return "لا يمكن جعل عدد النسخ (" + totalCopies + ") أقل من النسخ المستعارة حالياً ("
                    + book.getBorrowedCopies() + " نسخة).";
        }

        book.setTitle(title.trim());
        book.setAuthorName(authorName.trim());
        getOrCreateAuthor(authorName.trim());
        processWaitingList(book);
        saveAllData();
        return "تم تعديل الكتاب بنجاح.";
    }

    public String deleteBook(String isbn) {
        String isbnErr = Validator.validateIsbn(isbn);
        if (isbnErr != null) return isbnErr;

        Book book = bookAVL.search(isbn.trim());
        if (book == null) return "الكتاب غير موجود. تحقق من رقم ISBN.";

        if (recordList.hasActiveBook(isbn.trim())) {
            return "لا يمكن حذف كتاب له استعارات فعالة. أرجع النسخ أولاً.";
        }

        bookAVL.delete(isbn.trim());
        saveAllData();
        return "تم حذف الكتاب بنجاح.";
    }

    public String searchBook(String isbn) {
        String isbnErr = Validator.validateSearchIsbn(isbn);
        if (isbnErr != null) return isbnErr;
        Book book = bookAVL.search(isbn.trim());
        if (book == null) return null;
        return "FOUND";
    }

    public Book getBookByIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) return null;
        return bookAVL.search(isbn.trim());
    }

    public List<Book> getBooks() {
        return bookAVL.inOrder();
    }

    public String addMember(String memberId, String name, String type) {
        String idErr = Validator.validateMemberId(memberId);
        if (idErr != null) return idErr;

        String nameErr = Validator.validateMemberName(name);
        if (nameErr != null) return nameErr;

        String typeErr = Validator.validateMemberType(type);
        if (typeErr != null) return typeErr;

        if (members.containsKey(memberId.trim())) {
            return "رقم المستعير موجود مسبقاً. اختر رقماً مختلفاً.";
        }

        members.put(memberId.trim(), new Member(memberId.trim(), name.trim(), type));
        saveAllData();
        return "تمت إضافة المستعير بنجاح.";
    }

    public String updateMember(String memberId, String name, String type) {
        String idErr = Validator.validateMemberId(memberId);
        if (idErr != null) return idErr;

        Member member = members.get(memberId.trim());
        if (member == null) return "المستعير غير موجود. تحقق من رقم المستعير.";

        String nameErr = Validator.validateMemberName(name);
        if (nameErr != null) return nameErr;

        String typeErr = Validator.validateMemberType(type);
        if (typeErr != null) return typeErr;

        member.setName(name.trim());
        member.setType(type);
        saveAllData();
        return "تم تعديل بيانات المستعير بنجاح.";
    }

    public String deleteMember(String memberId) {
        String idErr = Validator.validateMemberId(memberId);
        if (idErr != null) return idErr;

        Member member = members.get(memberId.trim());
        if (member == null) return "المستعير غير موجود. تحقق من رقم المستعير.";

        if (member.getCurrentBorrows() > 0) {
            return "لا يمكن حذف مستعير لديه " + member.getCurrentBorrows()
                    + " استعارة فعالة. أرجع الكتب أولاً.";
        }

        members.remove(memberId.trim());
        saveAllData();
        return "تم حذف المستعير بنجاح.";
    }

    public List<Member> getMembers() {
        return new ArrayList<Member>(members.values());
    }


    public String borrowBook(String isbn, String memberId, int days) {

        String isbnErr = Validator.validateIsbn(isbn);
        if (isbnErr != null) return isbnErr;

        String idErr = Validator.validateMemberId(memberId);
        if (idErr != null) return idErr;

        String daysErr = Validator.validateBorrowDays(days);
        if (daysErr != null) return daysErr;

        Book book = bookAVL.search(isbn.trim());
        Member member = members.get(memberId.trim());
        if (book == null) return "الكتاب غير موجود. تحقق من رقم ISBN.";
        if (member == null) return "المستعير غير موجود. تحقق من رقم المستعير.";

        if (recordList.findActive(isbn.trim(), memberId.trim()) != null) {
            return "المستعير \"" + member.getName() + "\" لديه هذا الكتاب حالياً ولم يُرجعه بعد.";
        }

        if (!member.canBorrowMore()) {
            return "المستعير \"" + member.getName() + "\" وصل إلى الحد الأقصى للاستعارات ("
                    + member.getMaxBorrows() + " كتب).";
        }

        if (book.getAvailableCopies() <= 0) {
            if (!waitingQueue.exists(isbn.trim(), memberId.trim())) {
                waitingQueue.add(waitingQueue.createRequest(isbn.trim(), memberId.trim(),
                        member.getName(), member.getType(), member.getPriority()));
                saveAllData();
                return "الكتاب غير متوفر حالياً. تمت إضافة المستعير إلى قائمة الانتظار.";
            }
            return "الكتاب غير متوفر، والمستعير موجود أصلاً في قائمة الانتظار.";
        }

        createBorrowRecord(book, member, days);
        saveAllData();
        return "تمت الاستعارة بنجاح. تاريخ الإرجاع المتوقع: "
                + LocalDate.now().plusDays(days).toString();
    }


    public String returnBook(String recordId) {
        String recErr = Validator.validateRecordId(recordId);
        if (recErr != null) return recErr;

        BorrowRecord record = recordList.findById(recordId.trim());
        if (record == null) return "سجل الاستعارة \"" + recordId + "\" غير موجود.";

        if (!BorrowRecord.ACTIVE.equals(record.getStatus())) {
            return "هذا السجل مُعاد مسبقاً بتاريخ "
                    + record.formatDate(record.getActualReturnDate()) + ".";
        }

        Book book = bookAVL.search(record.getIsbn());
        Member member = members.get(record.getMemberId());

        record.markReturned(LocalDate.now());
        if (book != null) book.returnOneCopy();
        if (member != null) member.decreaseBorrows();

        String details = processWaitingList(book);
        saveAllData();
        return details.isEmpty()
                ? "تمت إعادة الكتاب بنجاح."
                : "تمت الإعادة. " + details;
    }


    public List<BorrowRecord> getAllRecords()        { return recordList.allRecords(); }
    public List<BorrowRecord> getActiveRecords()     { return recordList.activeRecords(); }
    public List<WaitingRequest> getWaitingRequests() { return waitingQueue.allRequests(); }

    public String buildReport() {
        return reportService.buildReport(getBooks(), authors, getMembers(), getAllRecords());
    }
    public List<BorrowRecord> getOverdueRecords()    { return reportService.getOverdueRecords(getAllRecords()); }
    public List<Member>       getTopReaders()        { return reportService.getTopReaders(getMembers()); }
    public String             getSummary()           { return reportService.getSummary(getBooks(), authors, getMembers()); }
    public List<BorrowRecord> getActiveRecordsReport() { return reportService.getActiveRecords(getAllRecords()); }
    public List<Book>         getMostAvailable()     { return reportService.getMostAvailable(getBooks()); }


    private void createBorrowRecord(Book book, Member member, int days) {
        if (days <= 0) days = 14;
        book.borrowOneCopy();
        member.increaseBorrows();
        getOrCreateAuthor(book.getAuthorName()).increaseReads();
        LocalDate today      = LocalDate.now();
        LocalDate returnDate = today.plusDays(days);
        BorrowRecord record  = new BorrowRecord("R" + recordCounter++, book.getIsbn(),
                member.getMemberId(), member.getName(), today, returnDate);
        recordList.add(record);
    }

    private String processWaitingList(Book book) {
        if (book == null) return "";
        StringBuilder result = new StringBuilder();
        List<WaitingRequest> delayed = new ArrayList<WaitingRequest>();
        while (book.getAvailableCopies() > 0) {
            WaitingRequest req = waitingQueue.pollForBook(book.getIsbn());
            if (req == null) break;
            Member member = members.get(req.getMemberId());
            if (member != null && member.canBorrowMore()
                    && recordList.findActive(book.getIsbn(), member.getMemberId()) == null) {
                createBorrowRecord(book, member, 14);
                result.append("تمت استعارة النسخة تلقائياً لـ ").append(member.getName()).append(". ");
            } else if (member != null && !member.canBorrowMore()) {
                delayed.add(req);
            }
        }
        for (WaitingRequest req : delayed) waitingQueue.add(req);
        return result.toString();
    }

    private Author getOrCreateAuthor(String authorName) {
        Author a = authors.get(authorName);
        if (a == null) { a = new Author(authorName); authors.put(authorName, a); }
        return a;
    }

    private void saveAllData() {
        dataStorage.saveBooks(getBooks());
        dataStorage.saveMembers(getMembers());
        dataStorage.saveRecords(getAllRecords());
        dataStorage.saveWaiting(getWaitingRequests());
        dataStorage.saveAuthors(authors);
    }

    private void loadAllData() {
        List<Book> loadedBooks = dataStorage.loadBooks();
        for (Book b : loadedBooks) bookAVL.insert(b);

        List<Member> loadedMembers = dataStorage.loadMembers();
        for (Member m : loadedMembers) members.put(m.getMemberId(), m);

        List<BorrowRecord> loadedRecords = dataStorage.loadRecords();
        int maxRec = 0;
        for (BorrowRecord r : loadedRecords) {
            recordList.add(r);
            try {
                int n = Integer.parseInt(r.getRecordId().substring(1));
                if (n > maxRec) maxRec = n;
            } catch (Exception ignored) {}
        }
        if (maxRec > 0) recordCounter = maxRec + 1;

        authors = dataStorage.loadAuthors();
        if (authors.isEmpty() && !loadedBooks.isEmpty()) {
            for (Book b : loadedBooks) getOrCreateAuthor(b.getAuthorName());
        }

        List<WaitingRequest> loadedWaiting = dataStorage.loadWaiting();
        long maxOrder = 0;
        for (WaitingRequest w : loadedWaiting) {
            waitingQueue.add(w);
            if (w.getOrderNumber() > maxOrder) maxOrder = w.getOrderNumber();
        }
        if (maxOrder > 0) waitingQueue.syncOrderCounter(maxOrder);
    }
}
