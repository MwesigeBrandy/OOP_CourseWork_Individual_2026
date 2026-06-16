import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Book {

    // Fields - all private (encapsulation)
    private String isbn;
    private String title;
    private String author;
    private boolean available;
    
    // Constructor 1 - ISBN and title only (author defaults to "Unknown")
    public Book(String isbn, String title) {
        this.isbn      = isbn;
        this.title     = title;
        this.author    = "Unknown";
        this.available = true;
    }

    // Constructor 2 - ISBN, title, and author (overloaded)
    public Book(String isbn, String title, String author) {
        this.isbn      = isbn;
        this.title     = title;
        this.author    = author;
        this.available = true;
    }

    // Getters
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isAvailable() { return available; }

    // Setters
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setAvailable(boolean available) { this.available = available; }

    // toString
    @Override
    public String toString() {
        String status = available ? "Available" : "On Loan";
        return String.format("Book[ISBN=%-18s | %-36s | %-24s | %s]", isbn, "\"" + title + "\"", author, status);
    }
}

class Loan {

    // Constants
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    // Fields
    private Book borrowedBook;
    private Member borrowingMember;
    private LocalDate borrowDate;
    private LocalDate dueDate;

    // Constructor
    public Loan(Member borrowingMember, Book borrowedBook) {
        this.borrowingMember = borrowingMember;
        this.borrowedBook    = borrowedBook;
        this.borrowDate      = LocalDate.now();
        this.dueDate         = borrowDate.plusDays(LOAN_PERIOD_DAYS);
    }

    // Getters
    public Book getBorrowedBook() { return borrowedBook; }
    public Member getBorrowingMember() { return borrowingMember; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }

    // Setters
    public void setBorrowedBook(Book borrowedBook) { this.borrowedBook = borrowedBook; }
    public void setBorrowingMember(Member borrowingMember) { this.borrowingMember = borrowingMember; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    // toString
    @Override
    public String toString() {
        return String.format("Loan[Member='%s' | Book='%s' | Borrowed=%s | Due=%s]",
                borrowingMember.getName(),
                borrowedBook.getTitle(),
                borrowDate.format(DATE_FMT),
                dueDate.format(DATE_FMT));
    }
}

class Member {

    // Fields
    /** Unique identifier assigned by the library (e.g. "M001"). */
    private String memberId;
    private String name;
    final private List<Loan> activeLoans;

    // Constructor
    public Member(String memberId, String name) {
        this.memberId    = memberId;
        this.name        = name;
        this.activeLoans = new ArrayList<>();
    }

    // Getters
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public List<Loan> getActiveLoans() {
        return Collections.unmodifiableList(activeLoans);
    }

    // Setters
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public void setName(String name) { this.name = name; }

    // Loan management helpers
    public void addLoan(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan must not be null.");
        }
        activeLoans.add(loan);
    }

    public boolean removeLoan(Loan loan) {
        return activeLoans.remove(loan);
    }
    public int getLoanCount() { return activeLoans.size(); }

    // toString
    @Override
    public String toString() {
        return String.format("Member[ID=%s | Name='%s' | ActiveLoans=%d]", memberId, name, activeLoans.size());
    }
}

class Library {

    // Fields
    final private String libraryName;
    final private List<Book> books;
    final private List<Member> members;

    // Constructor
    public Library(String libraryName) {
        this.libraryName = libraryName;
        this.books       = new ArrayList<>();
        this.members     = new ArrayList<>();
    }

    // Getters
    public String getLibraryName() { return libraryName; }
    public List<Book> getBooks() { return books; }
    public List<Member> getMembers() { return members; }

    // Catalogue and member management
    public void addBook(Book book) {
        if (book == null) {
            System.out.println("[ERROR]  Cannot add a null book.");
            return;
        }
        books.add(book);
        System.out.println("[ADDED]  " + book);
    }

    public void registerMember(Member member) {
        if (member == null) {
            System.out.println("[ERROR]  Cannot register a null member.");
            return;
        }
        members.add(member);
        System.out.println("[REG]    " + member);
    }

    // Core lending operations
    public void lendBook(String isbn, String memberId) {

        // Locate the requested book
        Book targetBook = findBookByIsbn(isbn);
        if (targetBook == null) {
            System.out.println("[REJECTED] No book found with ISBN: " + isbn);
            return;
        }

        // Locate the requesting member
        Member requestingMember = findMemberById(memberId);
        if (requestingMember == null) {
            System.out.println("[REJECTED] No member found with ID: " + memberId);
            return;
        }

        // Enforce one-active-loan-per-book rule
        if (!targetBook.isAvailable()) {
            System.out.println("[REJECTED] \"" + targetBook.getTitle() + "\" is already on loan and cannot be borrowed right now.");
            return;
        }

        // All checks passed - create the loan
        Loan newLoan = new Loan(requestingMember, targetBook);
        targetBook.setAvailable(false);       // mark book as unavailable
        requestingMember.addLoan(newLoan);    // record loan on member account

        System.out.println("[LENT]   " + newLoan);
    }

    public void returnBook(String isbn) {

        for (Member member : members) {
            for (Loan loan : member.getActiveLoans()) {
                if (loan.getBorrowedBook().getIsbn().equals(isbn)) {

                    loan.getBorrowedBook().setAvailable(true);  // book back on shelf
                    member.removeLoan(loan);                     // close the loan

                    System.out.println("[RETURNED] \"" + loan.getBorrowedBook().getTitle()
                            + "\" returned by " + member.getName() + ".");
                    return; // loan handled - stop searching
                }
            }
        }

        // No matching active loan was found
        System.out.println("[ERROR]  No active loan found for ISBN: " + isbn
                + ". The book may already be on the shelf.");
    }

    // Search
    public List<Book> searchByTitle(String titleKeyword) {
        List<Book> results = new ArrayList<>();
        String keyword = titleKeyword.toLowerCase();

        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(keyword)) {
                results.add(book);
            }
        }
        return results;
    }

    // Private helpers
    private Book findBookByIsbn(String isbn) {
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                return book;
            }
        }
        return null;
    }

    private Member findMemberById(String memberId) {
        for (Member member : members) {
            if (member.getMemberId().equals(memberId)) {
                return member;
            }
        }
        return null;
    }

    // Display helpers
    public void printLibraryState() {
        String border = "=".repeat(70);
        System.out.println("\n" + border);
        System.out.println("  LIBRARY STATE: " + libraryName);
        System.out.println(border);

        System.out.println("\n  CATALOGUE (" + books.size() + " book(s)):");
        for (Book book : books) {
            System.out.println("    " + book);
        }

        System.out.println("\n  MEMBERS (" + members.size() + " registered):");
        for (Member member : members) {
            System.out.println("    " + member);
            if (member.getLoanCount() == 0) {
                System.out.println("      -> (no active loans)");
            } else {
                for (Loan loan : member.getActiveLoans()) {
                    System.out.println("      -> " + loan);
                }
            }
        }
        System.out.println(border + "\n");
    }

    // toString
    @Override
    public String toString() {
        return String.format("Library[Name='%s' | Books=%d | Members=%d]",
                libraryName, books.size(), members.size());
    }
}

public class LibraryDemo {
    public static void main(String[] args) {

        // 1. Create the library
        Library library = new Library("Kampala Community Library");

        // 2. Add three books (demonstrating both constructors)
        System.out.println("==== Setting up catalogue and members...\n");

        // Constructor 1: ISBN + title only (author unknown)
        Book bookThingsFA = new Book("978-0-7432-7356-5", "Things Fall Apart");

        // Constructor 2: ISBN + title + author (overloaded)
        Book bookMockingbird = new Book("978-0-06-112008-4", "To Kill a Mockingbird", "Harper Lee");
        Book bookWeepNot     = new Book("978-0-14-028329-7", "Weep Not, Child", "Ngugi wa Thiong'o");

        library.addBook(bookThingsFA);
        library.addBook(bookMockingbird);
        library.addBook(bookWeepNot);

        // 3. Register two members
        Member memberAisha = new Member("M001", "Aisha Nakato");
        Member memberDavid = new Member("M002", "David Ssemwanga");

        library.registerMember(memberAisha);
        library.registerMember(memberDavid);

        // 4. Print initial state (all available, no loans)
        System.out.println("\n==== BEFORE any loans:");
        library.printLibraryState();

        // 5. Lending operations
        System.out.println("==== Lending books...\n");

        // Aisha borrows "Things Fall Apart"
        library.lendBook("978-0-7432-7356-5", "M001");

        // David borrows "Weep Not, Child"
        library.lendBook("978-0-14-028329-7", "M002");

        // Aisha also borrows "To Kill a Mockingbird" (members may hold many loans)
        library.lendBook("978-0-06-112008-4", "M001");

        // 6. Rejected loan - David tries to borrow a book already on loan
        System.out.println();
        System.out.println("==== David attempts to borrow 'Things Fall Apart'"
                + " (already on loan to Aisha)...\n");
        library.lendBook("978-0-7432-7356-5", "M002");  // must be rejected gracefully

        // 7. State after lending
        System.out.println("\n==== AFTER lending (before any returns):");
        library.printLibraryState();

        // 8. Aisha returns "Things Fall Apart"
        System.out.println("==== Aisha returns 'Things Fall Apart'...\n");
        library.returnBook("978-0-7432-7356-5");

        // 9. David successfully borrows the newly returned book
        System.out.println();
        System.out.println("==== David now borrows 'Things Fall Apart' (just returned)...\n");
        library.lendBook("978-0-7432-7356-5", "M002");

        // 10. Final state
        System.out.println("\n==== FINAL state:");
        library.printLibraryState();

        // 11. Search demonstration
        String keyword = "child";
        System.out.println("==== Searching catalogue for keyword: \"" + keyword + "\"\n");
        List<Book> results = library.searchByTitle(keyword);

        if (results.isEmpty()) {
            System.out.println("  No books found matching \"" + keyword + "\".");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            for (Book result : results) {
                System.out.println("  -> " + result);
            }
        }

        System.out.println("\n==== Demo complete.");
    }
}
