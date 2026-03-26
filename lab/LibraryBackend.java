import java.util.*;

public class LibraryBackend {

    static {
        DatabaseManager.initializeDatabase();
    }

    public static String registerMember(String memberId, String name, String email,
                                        String password, String phone, String address, String dob) {
        try {
            if (memberId == null || memberId.trim().isEmpty())
                return "Member ID required!";
            if (!memberId.matches("M\\d{3}"))
                return "Invalid Member ID format! Use format: M001, M002, etc.";

            if (name == null || name.trim().isEmpty())
                return "Name required!";

            if (email == null || email.trim().isEmpty())
                return "Email required!";

            if (!email.contains("@") || !email.contains("."))
                return "Invalid email format!";

            if (password == null || password.trim().isEmpty())
                return "Password required!";

            if (password.length() < 6)
                return "Password must be at least 6 characters!";

            if (phone == null || phone.trim().isEmpty())
                return "Phone required!";

            if (DatabaseManager.memberExists(memberId))
                return "Member ID already exists!";

            DatabaseManager.addMember(memberId, name, email, password, phone, address, dob);
            return "SUCCESS";

        } catch (Exception e) {
            return "Registration error: " + e.getMessage();
        }
    }

    public static String registerMember(String memberId, String name, String email,
                                        String password, String phone) {
        return registerMember(memberId, name, email, password, phone, "", "");
    }

    public static boolean authenticateMember(String memberId, String password) {
        return DatabaseManager.authenticateMember(memberId, password);
    }

    public static HashMap<String, String> getMemberDetails(String memberId) {
        return DatabaseManager.getMember(memberId);
    }

    public static double getMemberTotalFees(String memberId) {
        HashMap<String, String> member = DatabaseManager.getMember(memberId);
        return Double.parseDouble(member.getOrDefault("total_fees", "0"));
    }

    public static ArrayList<HashMap<String, String>> getAllBooks() {
        return DatabaseManager.getAllBooks();
    }

    public static int getAvailableCopies(String bookId) {
        return DatabaseManager.getAvailableCopies(bookId);
    }

    public static String addBook(String bookId, String title, String author, String category,
                                 int copies, String description, String isbn, String publisher, int year) {
        try {
            if (bookId == null || bookId.trim().isEmpty())
                return "Book ID required!";
            if (!bookId.matches("B\\d{3}"))
                return "Invalid Book ID format! Use format: B001, B002, etc.";

            if (title == null || title.trim().isEmpty())
                return "Title required!";

            if (author == null || author.trim().isEmpty())
                return "Author required!";

            if (category == null || category.trim().isEmpty())
                return "Category required!";

            if (copies <= 0)
                return "Copies must be at least 1!";

            if (DatabaseManager.bookExists(bookId))
                return "Book ID already exists!";

            DatabaseManager.addBook(bookId, title, author, category, copies, description, isbn, publisher, year);
            return "SUCCESS";

        } catch (Exception e) {
            return "Error adding book: " + e.getMessage();
        }
    }

    public static String borrowBook(String bookId, String memberId, int loanDays) {
        try {
            if (!DatabaseManager.bookExists(bookId))
                return "Book not found!";
            if (!DatabaseManager.memberExists(memberId))
                return "Member not found!";
            if (DatabaseManager.getAvailableCopies(bookId) <= 0)
                return "No copies available!";
            return DatabaseManager.borrowBook(bookId, memberId, loanDays);
        } catch (Exception e) {
            return "Error borrowing book: " + e.getMessage();
        }
    }

    public static String returnBook(String bookId, String memberId) {
        try {
            if (!DatabaseManager.bookExists(bookId))
                return "Book not found!";
            if (!DatabaseManager.memberExists(memberId))
                return "Member not found!";
            return DatabaseManager.returnBook(bookId, memberId);
        } catch (Exception e) {
            return "Error returning book: " + e.getMessage();
        }
    }

    public static String returnBookByTitle(String bookTitle, String memberId) {
        try {
            for (HashMap<String, String> book : DatabaseManager.getAllBooks()) {
                if (book.get("title").equalsIgnoreCase(bookTitle)) {
                    return DatabaseManager.returnBook(book.get("book_id"), memberId);
                }
            }
            return "Book not found!";
        } catch (Exception e) {
            return "Error returning book: " + e.getMessage();
        }
    }

    public static ArrayList<HashMap<String, String>> getMemberBorrowedBooks(String memberId) {
        return DatabaseManager.getMemberBorrowedBooks(memberId);
    }

    public static ArrayList<HashMap<String, String>> getMemberTransactionHistory(String memberId) {
        return DatabaseManager.getMemberTransactionHistory(memberId);
    }

    public static ArrayList<HashMap<String, String>> getAllActiveTransactions() {
        return DatabaseManager.getAllActiveTransactions();
    }

    public static ArrayList<HashMap<String, String>> getOverdueBooks() {
        return DatabaseManager.getOverdueBooks();
    }

    public static boolean reserveBook(String bookId, String memberId) {
        return DatabaseManager.reserveBook(bookId, memberId);
    }

    public static ArrayList<HashMap<String, String>> getPopularBooks() {
        return DatabaseManager.getPopularBooks();
    }

    public static double getTotalLateFeesCollected() {
        return DatabaseManager.getTotalLateFeesCollected();
    }

    public static boolean authenticateLibrarian(String username, String password) {
        return DatabaseManager.authenticateLibrarian(username, password);
    }

    public static ArrayList<HashMap<String, String>> getAllMembers() {
        return DatabaseManager.getAllMembers();
    }

    public static void shutdown() {
        DatabaseManager.close();
        System.out.println("Library Management System shutdown complete!");
    }

    public static String generateNextMemberId() {
        int maxId = 0;
        for (HashMap<String, String> member : DatabaseManager.getAllMembers()) {
            String memberId = member.get("member_id");
            if (memberId.matches("M\\d{3}")) {
                try {
                    int idNum = Integer.parseInt(memberId.substring(1));
                    if (idNum > maxId) maxId = idNum;
                } catch (NumberFormatException e) {}
            }
        }
        return String.format("M%03d", maxId + 1);
    }

    public static String generateNextBookId() {
        int maxId = 0;
        for (HashMap<String, String> book : DatabaseManager.getAllBooks()) {
            String bookId = book.get("book_id");
            if (bookId.matches("B\\d{3}")) {
                try {
                    int idNum = Integer.parseInt(bookId.substring(1));
                    if (idNum > maxId) maxId = idNum;
                } catch (NumberFormatException e) {}
            }
        }
        return String.format("B%03d", maxId + 1);
    }
}