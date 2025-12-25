package library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Library {
    private final List<Book> books;
    private final List<Member> members;
    private final FileHandler fileHandler;

    private static final int BORROW_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0; // INR per day overdue

    public Library(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.books = new ArrayList<>(fileHandler.loadBooks());
        this.members = new ArrayList<>(fileHandler.loadMembers());
    }

    // Books
    public boolean addBook(Book book) {
        if (findBookByIsbn(book.getIsbn()).isPresent()) return false;
        books.add(book);
        persist();
        return true;
    }

    public boolean removeBook(String isbn) {
        Optional<Book> ob = findBookByIsbn(isbn);
        if (ob.isEmpty()) return false;
        Book b = ob.get();
        if (!b.isAvailable()) return false;
        books.remove(b);
        persist();
        return true;
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return books.stream().filter(b -> b.getIsbn().equalsIgnoreCase(isbn)).findFirst();
    }

    public List<Book> searchBooks(String query) {
        String q = query.trim();
        if (q.isEmpty()) return Collections.emptyList();
        List<Book> result = new ArrayList<>();
        for (Book b : books) if (b.matchesQuery(q)) result.add(b);
        return result;
    }

    // Members
    public boolean registerMember(Member member) {
        if (findMemberById(member.getId()).isPresent()) return false;
        members.add(member);
        persist();
        return true;
    }

    public Optional<Member> findMemberById(String id) {
        return members.stream().filter(m -> m.getId().equalsIgnoreCase(id)).findFirst();
    }

    // Borrow / Return
    public String borrowBook(String isbn, String memberId) {
        Optional<Book> ob = findBookByIsbn(isbn);
        if (ob.isEmpty()) return "Error: Book not found.";
        Optional<Member> om = findMemberById(memberId);
        if (om.isEmpty()) return "Error: Member not found.";

        Book b = ob.get();
        Member m = om.get();

        if (!b.isAvailable()) {
            if (!b.isReserved()) return "Error: Book already borrowed.";
            if (!memberId.equalsIgnoreCase(b.getReservedByMemberId()))
                return "Error: Book reserved by another member.";
        }

        b.setAvailable(false);
        b.setBorrowedByMemberId(memberId);
        b.setDueDate(LocalDate.now().plusDays(BORROW_DAYS));
        b.setReserved(false);
        b.setReservedByMemberId(null);
        m.borrow(isbn);
        persist();
        return "Success: Book borrowed. Due date: " + b.getDueDate();
    }

    public String returnBook(String isbn, String memberId) {
        Optional<Book> ob = findBookByIsbn(isbn);
        Optional<Member> om = findMemberById(memberId);
        if (ob.isEmpty()) return "Error: Book not found.";
        if (om.isEmpty()) return "Error: Member not found.";
        Book b = ob.get();
        Member m = om.get();

        if (b.isAvailable() || b.getBorrowedByMemberId() == null) {
            return "Error: Book is not currently borrowed.";
        }
        if (!memberId.equalsIgnoreCase(b.getBorrowedByMemberId())) {
            return "Error: Book is borrowed by another member.";
        }

        double fine = calculateFine(b.getDueDate(), LocalDate.now());
        b.setAvailable(true);
        b.setBorrowedByMemberId(null);
        b.setDueDate(null);
        m.returnBook(isbn);
        persist();

        if (fine > 0) return String.format("Returned with overdue fine: ₹%.2f", fine);
        return "Success: Book returned on time.";
    }

    public double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null || !returnDate.isAfter(dueDate)) return 0.0;
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
        return daysLate * FINE_PER_DAY;
    }

    // Reservation
    public String reserveBook(String isbn, String memberId) {
        Optional<Book> ob = findBookByIsbn(isbn);
        Optional<Member> om = findMemberById(memberId);
        if (ob.isEmpty()) return "Error: Book not found.";
        if (om.isEmpty()) return "Error: Member not found.";
        Book b = ob.get();
        if (!b.isAvailable()) {
            if (b.isReserved()) return "Error: Already reserved.";
            b.setReserved(true);
            b.setReservedByMemberId(memberId);
            persist();
            return "Success: Reservation placed.";
        } else {
            return "Info: Book is available. You can borrow it directly.";
        }
    }

    // Statistics
    public Map<String, Integer> getStatistics() {
        int totalBooks = books.size();
        int availableBooks = (int) books.stream().filter(Book::isAvailable).count();
        int borrowedBooks = totalBooks - availableBooks;
        int registeredMembers = members.size();
        int overdueBooks = (int) books.stream()
                .filter(b -> !b.isAvailable() && b.getDueDate() != null && b.getDueDate().isBefore(LocalDate.now()))
                .count();

        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Total Books", totalBooks);
        stats.put("Available Books", availableBooks);
        stats.put("Borrowed Books", borrowedBooks);
        stats.put("Registered Members", registeredMembers);
        stats.put("Overdue Books", overdueBooks);
        return stats;
    }

    public List<Book> getAllBooks() { return new ArrayList<>(books); }
    public List<Member> getAllMembers() { return new ArrayList<>(members); }

    private void persist() {
        fileHandler.saveBooks(books);
        fileHandler.saveMembers(members);
    }
}
