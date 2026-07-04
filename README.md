# Digital Library System

A desktop-based Digital Library Management System developed in Java for a second-year Information Technology Engineering (ITE) academic project.

The application provides a graphical interface for managing books, borrowers, borrowing records, waiting lists, and library reports. It also demonstrates the use of core data structures such as AVL trees, linked lists, hash maps, and priority queues.

## Features

### Book Management

- Add new books using ISBN, title, author name, and number of copies.
- Update book information.
- Delete books when they do not have active borrowing records.
- Search for books by ISBN.
- Display books in sorted order using an AVL tree.

### Member Management

- Add library members.
- Update member information.
- Delete members when they do not have active borrowed books.
- Support two member types: student and graduate.
- Apply different borrowing limits based on member type.

### Borrowing and Returning

- Borrow available books.
- Return borrowed books using the borrowing record ID.
- Track borrowing date, expected return date, actual return date, and record status.
- Prevent duplicate active borrowing of the same book by the same member.
- Prevent borrowing when a member reaches the allowed borrowing limit.

### Waiting List

- Automatically add members to a waiting list when a book has no available copies.
- Use priority rules for waiting requests.
- Automatically assign returned or newly available copies to eligible waiting members.

### Reports

- Show a general library summary.
- Show overdue borrowing records.
- Show active borrowing records.
- Show top readers.
- Show books with the highest availability.
- Show the most borrowed books and most read authors.

### Data Persistence

The project stores its data in text files inside the `storage` folder:

- `books.txt`
- `members.txt`
- `records.txt`
- `waiting.txt`
- `authors.txt`

This allows the application data to remain available after closing and reopening the program.

## Technologies Used

- Java
- Java Swing
- File handling using text files
- Object-oriented programming
- Custom data structures

## Data Structures Used

| Data Structure | Usage |
| --- | --- |
| AVL Tree | Stores books and keeps them sorted by ISBN. |
| Linked List | Stores borrowing records. |
| Priority Queue | Manages waiting requests for unavailable books. |
| Hash Map | Stores members and authors for fast access. |
| ArrayList | Used for lists, reports, and table data. |

## Project Structure

```text
Final_Livrary/
├── src/
│   ├── Main.java
│   ├── LibraryFrame.java
│   ├── LibraryService.java
│   ├── DataStorage.java
│   ├── Validator.java
│   ├── ReportService.java
│   ├── Book.java
│   ├── Author.java
│   ├── Member.java
│   ├── BorrowRecord.java
│   ├── WaitingRequest.java
│   ├── BookAVL.java
│   ├── BorrowRecordList.java
│   └── WaitingQueue.java
├── storage/
│   ├── books.txt
│   ├── members.txt
│   ├── records.txt
│   ├── waiting.txt
│   └── authors.txt
├── README.md
└── .gitignore
```

## How to Run

### Run with IntelliJ IDEA

1. Open the project folder in IntelliJ IDEA.
2. Make sure a Java JDK is installed and selected.
3. Open `src/Main.java`.
4. Run the `Main` class.

### Run from the Terminal

From the project root folder, run:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

The application will open as a Java Swing desktop window.

## Main Classes

| Class | Description |
| --- | --- |
| `Main` | Starts the application. |
| `LibraryFrame` | Builds and controls the Swing graphical user interface. |
| `LibraryService` | Contains the main business logic for books, members, borrowing, returning, waiting lists, and reports. |
| `DataStorage` | Saves and loads project data from text files. |
| `Validator` | Validates user input before processing operations. |
| `ReportService` | Generates summary and report data. |
| `BookAVL` | Implements the AVL tree used to store books. |
| `BorrowRecordList` | Implements a linked list for borrowing records. |
| `WaitingQueue` | Manages waiting requests using a priority queue. |

## Notes

- The graphical user interface uses Arabic labels and messages.
- The project uses plain text files instead of a database.
- The `storage` folder should stay in the project root so the program can read and write data correctly.

## Academic Context

This project was created as a second-year Information Technology Engineering academic project. It focuses on applying object-oriented programming concepts, file handling, Java Swing, and practical data structure usage in a complete desktop application.
