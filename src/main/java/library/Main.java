package library;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String BOOKS_FILE = "data/books.txt";
    private static final String MEMBERS_FILE = "data/members.txt";

    public static void main(String[] args) {
        FileHandler fileHandler = new FileHandler(BOOKS_FILE, MEMBERS_FILE);
        Library library = new Library(fileHandler);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== LIBRARY MANAGEMENT SYSTEM ===");
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("\nEnter your choice: ");
            String choiceRaw = scanner.nextLine().trim();
            int choice = parseInt(choiceRaw, -1);
            switch (choice) {
                case 1: addNewBook(scanner, library); break;
                case 2: viewAllBooks(library); break;
                case 3: searchBooks(scanner, library); break;
                case 4: registerMember(scanner, library); break;
                case 5: borrowBook(scanner, library); break;
                case 6: returnBook(scanner, library); break;
                case 7: viewStats(library); break;
                case 8: exportCsv(scanner, fileHandler); break;
                case 9: reserveBook(scanner, library); break;
                case 0: running = false; System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add New Book");
        System.out.println("2. View All Books");
        System.out.println("3. Search Books");
        System.out.println("4. Register Member");
        System.out.println("5. Borrow Book");
        System.out.println("6. Return Book");
        System.out.println("7. View Library Statistics");
        System.out.println("8. Export Data to CSV");
        System.out.println("9. Reserve Book");
        System.out.println("0. Exit");
    }

    private static void addNewBook(Scanner sc, Library lib) {
        System.out.println("\n=== ADD NEW BOOK ===");
        String isbn = promptNonEmpty(sc, "ISBN: ");
        String title = promptNonEmpty(sc, "Title: ");
        String author = promptNonEmpty(sc, "Author: ");
        int year = promptYear(sc, "Year (e.g., 2021): ");
        Book b = new Book(isbn, title, author, year);
        boolean ok = lib.addBook(b);
        System.out.println(ok ? "Book added." : "Error: A book with this ISBN already exists.");
    }

    private static void viewAllBooks(Library lib) {
        System.out.println("\n=== ALL BOOKS ===");
        List<Book> books = lib.getAllBooks();
        System.out.println("Total books: " + books.size());
        System.out.println("--------------------------------------------------------------------------------");
        int i = 1;
        for (Book b : books) {
            System.out.println(i + ". " + b.toString());
            i++;
        }
    }

    private static void searchBooks(Scanner sc, Library lib) {
        System.out.println("\n=== SEARCH BOOKS ===");
        String query = promptNonEmpty(sc, "Enter query (ISBN/Title/Author): ");
        List<Book> results = lib.searchBooks(query);
        if (results.isEmpty()) {
            System.out.println("No books found matching: " + query);
        } else {
            System.out.println("Found: " + results.size());
            int i = 1;
            for (Book b : results) {
                System.out.println(i + ". " + b.toString());
                i++;
            }
        }
    }

    private static void registerMember(Scanner sc, Library lib) {
        System.out.println("\n=== REGISTER MEMBER ===");
        String id = promptNonEmpty(sc, "Member ID (e.g., MEM001): ");
        String name = promptNonEmpty(sc, "Name: ");
        Member m = new Member(id, name);
        boolean ok = lib.registerMember(m);
        System.out.println(ok ? "Member registered." : "Error: Member ID already exists.");
    }

    private static void borrowBook(Scanner sc, Library lib) {
        System.out.println("\n=== BORROW BOOK ===");
        String isbn = promptNonEmpty(sc, "ISBN: ");
        String memberId = promptNonEmpty(sc, "Member ID: ");
        System.out.println(lib.borrowBook(isbn, memberId));
    }

    private static void returnBook(Scanner sc, Library lib) {
        System.out.println("\n=== RETURN BOOK ===");
        String isbn = promptNonEmpty(sc, "ISBN: ");
        String memberId = promptNonEmpty(sc, "Member ID: ");
        System.out.println(lib.returnBook(isbn, memberId));
    }

    private static void reserveBook(Scanner sc, Library lib) {
        System.out.println("\n=== RESERVE BOOK ===");
        String isbn = promptNonEmpty(sc, "ISBN: ");
        String memberId = promptNonEmpty(sc, "Member ID: ");
        System.out.println(lib.reserveBook(isbn, memberId));
    }

    private static void viewStats(Library lib) {
        System.out.println("\n=== LIBRARY STATISTICS ===");
        Map<String, Integer> stats = lib.getStatistics();
        for (Map.Entry<String, Integer> e : stats.entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }
    }

    private static void exportCsv(Scanner sc, FileHandler fh) {
        System.out.println("\n=== EXPORT DATA TO CSV ===");
        String booksExport = promptNonEmpty(sc, "Books export file path (e.g., data/books_export.csv): ");
        String membersExport = promptNonEmpty(sc, "Members export file path (e.g., data/members_export.csv): ");
        fh.exportBooksCsv(booksExport);
        fh.exportMembersCsv(membersExport);
    }

    private static String promptNonEmpty(Scanner sc, String label) {
        while (true) {
            System.out.print(label);
            String s = sc.nextLine().trim();
            if (!s.isBlank()) return s;
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static int promptYear(Scanner sc, String label) {
        while (true) {
            System.out.print(label);
            String s = sc.nextLine().trim();
            int year = parseInt(s, -1);
            if (year >= 1000 && year <= 9999) return year;
            System.out.println("Invalid year. Enter a 4-digit year.");
        }
    }

    private static int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return fallback; }
    }
}
