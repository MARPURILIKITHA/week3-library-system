# Library Management System (Console-based Java Project)

## 📌 Overview
This is a console-based **Library Management System** built in Java.  
It allows users to manage books and members, perform borrowing and returning operations, calculate fines, reserve books, and export data to CSV files.  
The project demonstrates **object-oriented programming**, **file handling**, and **basic data persistence**.

---

## 🗂️ Project Structure


week3-library-system/
│── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── library/
│   │   │       ├── Main.java
│   │   │       ├── Book.java
│   │   │       ├── Member.java
│   │   │       ├── Library.java
│   │   │       └── FileHandler.java
│   ├── resources/
│── data/
│   ├── books.txt
│   └── members.txt
│── README.md
│── .gitignore
└── pom.xml


---

## ⚙️ Features
- Add, view, and search books
- Register members
- Borrow and return books with due dates
- Fine calculation for overdue books
- Reserve books
- View library statistics
- Export books and members data to CSV

---
## 🛠️ Requirements
- **JDK 11 or higher**  
- ✅ Tested successfully on:
  - Java 21 (LTS)  
  - Java 25 (latest release)  
- **Maven** (optional, for easier build/run)

---
## ▶️ How to Run

### Option 1: With Maven
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="library.Main"

### option 2: Without Maven
```bash
javac -d bin src/main/java/library/*.java

### Run
java -cp bin library.Main

📊 Sample Menu


=== LIBRARY MANAGEMENT SYSTEM ===
1. Add New Book
2. View All Books
3. Search Books
4. Register Member
5. Borrow Book
6. Return Book
7. View Library Statistics
8. Export Data to CSV
9. Reserve Book
0. Exit


📂 Data Files
data/books.txt → Stores book records

data/members.txt → Stores member records
If these files are missing, the program will auto-create them.


🧪 Testing
Add sample books and members in data/books.txt and data/members.txt.

Run the program and test borrowing, returning, and exporting features.

Check exported CSV files in the data/ folder.

👩‍💻 Author
Developed by Likitha as part of Week 3 Java Project.

Code

---

✅ This README now clearly states:  
- Minimum requirement: **JDK 11**  
- Tested on **Java 21** and **Java 25**  
