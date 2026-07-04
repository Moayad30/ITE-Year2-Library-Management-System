







import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class DataStorage {

    private static final String STORAGE_DIR = "storage";

    private final String booksPath;
    private final String membersPath;
    private final String recordsPath;
    private final String waitingPath;
    private final String authorsPath;

    public DataStorage() {
        File dir = new File(STORAGE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        booksPath   = STORAGE_DIR + File.separator + "books.txt";
        membersPath = STORAGE_DIR + File.separator + "members.txt";
        recordsPath = STORAGE_DIR + File.separator + "records.txt";
        waitingPath = STORAGE_DIR + File.separator + "waiting.txt";
        authorsPath = STORAGE_DIR + File.separator + "authors.txt";
    }


    public void saveBooks(List<Book> books) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(booksPath))) {
            for (Book book : books) {
                writer.write(book.getIsbn() + ";" + book.getTitle() + ";" + book.getAuthorName()
                        + ";" + book.getTotalCopies() + ";" + book.getAvailableCopies()
                        + ";" + book.getBorrowCount());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ الكتب: " + e.getMessage());
        }
    }

    public void saveMembers(List<Member> members) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(membersPath))) {
            for (Member member : members) {
                writer.write(member.getMemberId() + ";" + member.getName() + ";"
                        + member.getType() + ";" + member.getCurrentBorrows());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ المستعيرين: " + e.getMessage());
        }
    }

    public void saveRecords(List<BorrowRecord> records) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(recordsPath))) {
            for (BorrowRecord record : records) {
                writer.write(record.toStorageLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ سجلات الاستعارة: " + e.getMessage());
        }
    }

    public void saveWaiting(List<WaitingRequest> requests) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(waitingPath))) {
            for (WaitingRequest req : requests) {
                writer.write(req.toStorageLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ قائمة الانتظار: " + e.getMessage());
        }
    }


    public void saveAuthors(Map<String, Author> authors) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(authorsPath))) {
            for (Author author : authors.values()) {
                writer.write(author.getName() + ";" + author.getTotalReads());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("خطأ في حفظ المؤلفين: " + e.getMessage());
        }
    }


    public List<Book> loadBooks() {
        List<Book> books = new ArrayList<Book>();
        File file = new File(booksPath);
        if (!file.exists()) return books;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(";", -1);
                if (parts.length < 6) continue;
                Book book = new Book(parts[0], parts[1], parts[2],
                        Integer.parseInt(parts[3]));
                book.restoreState(Integer.parseInt(parts[4]), Integer.parseInt(parts[5]));
                books.add(book);
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل الكتب: " + e.getMessage());
        }
        return books;
    }



    public List<Member> loadMembers() {
        List<Member> members = new ArrayList<Member>();
        File file = new File(membersPath);
        if (!file.exists()) return members;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(";", -1);
                if (parts.length < 4) continue;
                Member member = new Member(parts[0], parts[1], parts[2]);
                member.restoreBorrows(Integer.parseInt(parts[3]));
                members.add(member);
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل المستعيرين: " + e.getMessage());
        }
        return members;
    }


    public List<BorrowRecord> loadRecords() {
        List<BorrowRecord> records = new ArrayList<BorrowRecord>();
        File file = new File(recordsPath);
        if (!file.exists()) return records;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                BorrowRecord record = BorrowRecord.fromStorageLine(line);
                if (record != null) records.add(record);
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل سجلات الاستعارة: " + e.getMessage());
        }
        return records;
    }

    public List<WaitingRequest> loadWaiting() {
        List<WaitingRequest> requests = new ArrayList<WaitingRequest>();
        File file = new File(waitingPath);
        if (!file.exists()) return requests;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                WaitingRequest req = WaitingRequest.fromStorageLine(line);
                if (req != null) requests.add(req);
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل قائمة الانتظار: " + e.getMessage());
        }
        return requests;
    }



    public Map<String, Author> loadAuthors() {
        Map<String, Author> authors = new LinkedHashMap<String, Author>();
        File file = new File(authorsPath);
        if (!file.exists()) return authors;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(";", -1);
                if (parts.length < 2) continue;
                Author author = new Author(parts[0]);
                int reads = Integer.parseInt(parts[1]);

                author.restoreReads(reads);
                authors.put(parts[0], author);
            }
        } catch (IOException e) {
            System.err.println("خطأ في تحميل المؤلفين: " + e.getMessage());
        }
        return authors;
    }
}
