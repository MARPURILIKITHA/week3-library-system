package library;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private final Path booksPath;
    private final Path membersPath;

    public FileHandler(String booksFile, String membersFile) {
        this.booksPath = Paths.get(booksFile);
        this.membersPath = Paths.get(membersFile);
        ensureFiles();
    }

    private void ensureFiles() {
        try {
            if (booksPath.getParent() != null) Files.createDirectories(booksPath.getParent());
            if (membersPath.getParent() != null) Files.createDirectories(membersPath.getParent());
            if (!Files.exists(booksPath)) Files.createFile(booksPath);
            if (!Files.exists(membersPath)) Files.createFile(membersPath);
        } catch (IOException e) {
            System.err.println("Failed to ensure data files: " + e.getMessage());
        }
    }

    public List<Book> loadBooks() {
        List<Book> list = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(booksPath)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isBlank()) continue;
                try { list.add(Book.fromFileString(line)); }
                catch (Exception ex) { System.err.println("Skipping corrupt book line: " + line); }
            }
        } catch (IOException e) {
            System.err.println("Error reading books file: " + e.getMessage());
        }
        return list;
    }

    public List<Member> loadMembers() {
        List<Member> list = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(membersPath)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isBlank()) continue;
                try { list.add(Member.fromFileString(line)); }
                catch (Exception ex) { System.err.println("Skipping corrupt member line: " + line); }
            }
        } catch (IOException e) {
            System.err.println("Error reading members file: " + e.getMessage());
        }
        return list;
    }

    public void saveBooks(List<Book> books) {
        try (BufferedWriter bw = Files.newBufferedWriter(booksPath)) {
            for (Book b : books) {
                bw.write(b.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing books file: " + e.getMessage());
        }
    }

    public void saveMembers(List<Member> members) {
        try (BufferedWriter bw = Files.newBufferedWriter(membersPath)) {
            for (Member m : members) {
                bw.write(m.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing members file: " + e.getMessage());
        }
    }

    public void exportBooksCsv(String exportPath) {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(exportPath))) {
            bw.write("ISBN,Title,Author,Year,Available,BorrowedBy,DueDate,Reserved,ReservedBy");
            bw.newLine();
            for (Book b : loadBooks()) {
                bw.write(b.toFileString());
                bw.newLine();
            }
            System.out.println("Books exported to: " + exportPath);
        } catch (IOException e) {
            System.err.println("Error exporting books: " + e.getMessage());
        }
    }

    public void exportMembersCsv(String exportPath) {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(exportPath))) {
            bw.write("ID,Name,BorrowedIsbns");
            bw.newLine();
            for (Member m : loadMembers()) {
                bw.write(m.toFileString());
                bw.newLine();
            }
            System.out.println("Members exported to: " + exportPath);
        } catch (IOException e) {
            System.err.println("Error exporting members: " + e.getMessage());
        }
    }
}
