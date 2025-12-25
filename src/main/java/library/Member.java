package library;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Member {
    private String id;
    private String name;
    private List<String> borrowedIsbns = new ArrayList<>();

    public Member(String id, String name) {
        this.id = id.trim();
        this.name = name.trim();
    }

    public Member(String id, String name, List<String> borrowedIsbns) {
        this.id = id;
        this.name = name;
        this.borrowedIsbns = new ArrayList<>(borrowedIsbns);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<String> getBorrowedIsbns() { return borrowedIsbns; }

    public void borrow(String isbn) { if (!borrowedIsbns.contains(isbn)) borrowedIsbns.add(isbn); }
    public void returnBook(String isbn) { borrowedIsbns.remove(isbn); }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Borrowed: %s",
                id, name, borrowedIsbns.isEmpty() ? "None" : String.join("; ", borrowedIsbns));
    }

    public String toFileString() {
        String joined = String.join(";", borrowedIsbns);
        return String.join(",", escape(id), escape(name), escape(joined));
    }

    public static Member fromFileString(String line) {
        String[] p = splitCsv(line, 3);
        String id = unescape(p[0]);
        String name = unescape(p[1]);
        String borrowedRaw = unescape(p[2]);
        List<String> list = new ArrayList<>();
        if (!borrowedRaw.isBlank()) {
            for (String s : borrowedRaw.split(";")) {
                String t = s.trim();
                if (!t.isBlank()) list.add(t);
            }
        }
        return new Member(id, name, list);
    }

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
    public boolean equals(Object o) { return (o instanceof Member) && Objects.equals(id, ((Member)o).id); }
    @Override
    public int hashCode() { return Objects.hashCode(id); }
}
