package library;

import java.time.LocalDate;
import java.util.Objects;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private int year;
    private boolean available = true;
    private String borrowedByMemberId; // null if not borrowed
    private LocalDate dueDate;         // null if not borrowed
    private boolean reserved;          // simple flag
    private String reservedByMemberId; // null if not reserved

    public Book(String isbn, String title, String author, int year) {
        this.isbn = isbn.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.year = year;
    }

    public Book(String isbn, String title, String author, int year,
                boolean available, String borrowedByMemberId, LocalDate dueDate,
                boolean reserved, String reservedByMemberId) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;
        this.available = available;
        this.borrowedByMemberId = emptyToNull(borrowedByMemberId);
        this.dueDate = dueDate;
        this.reserved = reserved;
        this.reservedByMemberId = emptyToNull(reservedByMemberId);
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }
    public boolean isAvailable() { return available; }
    public String getBorrowedByMemberId() { return borrowedByMemberId; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isReserved() { return reserved; }
    public String getReservedByMemberId() { return reservedByMemberId; }

    public void setAvailable(boolean available) { this.available = available; }
    public void setBorrowedByMemberId(String memberId) { this.borrowedByMemberId = memberId; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setReserved(boolean reserved) { this.reserved = reserved; }
    public void setReservedByMemberId(String reservedByMemberId) { this.reservedByMemberId = reservedByMemberId; }

    public boolean matchesQuery(String query) {
        String q = query.toLowerCase();
        return isbn.toLowerCase().contains(q)
            || title.toLowerCase().contains(q)
            || author.toLowerCase().contains(q);
    }

    @Override
    public String toString() {
        String status = available ? "Available" : ("Borrowed by: " + borrowedByMemberId);
        if (!available && dueDate != null) status += " | Due: " + dueDate;
        if (reserved) status += " | Reserved by: " + reservedByMemberId;
        return String.format("ISBN: %s | Title: %s | Author: %s | Year: %d | %s",
                isbn, title, author, year, status);
    }

    public String toFileString() {
        // CSV-like: isbn,title,author,year,available,borrowedBy,dueDate,reserved,reservedBy
        String dd = (dueDate == null) ? "" : dueDate.toString();
        String borrowed = (borrowedByMemberId == null) ? "" : borrowedByMemberId;
        String reservedBy = (reservedByMemberId == null) ? "" : reservedByMemberId;
        return String.join(",",
                escape(isbn), escape(title), escape(author),
                String.valueOf(year),
                String.valueOf(available),
                escape(borrowed),
                escape(dd),
                String.valueOf(reserved),
                escape(reservedBy));
    }

    public static Book fromFileString(String line) {
        String[] p = splitCsv(line, 9);
        String isbn = unescape(p[0]);
        String title = unescape(p[1]);
        String author = unescape(p[2]);
        int year = Integer.parseInt(p[3]);
        boolean available = Boolean.parseBoolean(p[4]);
        String borrowed = p[5].isBlank() ? null : unescape(p[5]);
        String dd = p[6].isBlank() ? null : unescape(p[6]);
        LocalDate due = dd == null ? null : LocalDate.parse(dd);
        boolean reserved = Boolean.parseBoolean(p[7]);
        String reservedBy = p[8].isBlank() ? null : unescape(p[8]);
        return new Book(isbn, title, author, year, available, borrowed, due, reserved, reservedBy);
    }

    private static String emptyToNull(String s) { return (s == null || s.isBlank()) ? null : s; }
    private static String escape(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace(",", "\\,"); }
    private static String unescape(String s) { return s.replace("\\,", ",").replace("\\\\", "\\"); }

    private static String[] splitCsv(String line, int expected) {
        StringBuilder cur = new StringBuilder();
        java.util.List<String> out = new java.util.ArrayList<>();
        boolean esc = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (esc) { cur.append(c); esc = false; }
            else if (c == '\\') esc = true;
            else if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(cur.toString());
        while (out.size() < expected) out.add("");
        return out.toArray(new String[0]);
    }

    @Override
    public boolean equals(Object o) { return (o instanceof Book) && Objects.equals(isbn, ((Book)o).isbn); }
    @Override
    public int hashCode() { return Objects.hashCode(isbn); }
}
