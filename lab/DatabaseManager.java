import java.util.*;
import java.text.SimpleDateFormat;

public class DatabaseManager {
    private static HashMap<String, HashMap<String, String>> members = new HashMap<>();
    private static HashMap<String, HashMap<String, String>> books = new HashMap<>();
    private static HashMap<String, HashMap<String, String>> transactions = new HashMap<>();
    private static HashMap<String, String> librarians = new HashMap<>();
    private static HashMap<String, ArrayList<String>> reservations = new HashMap<>();

    public static final double LATE_FEE_PER_DAY = 2.0;
    public static final int DEFAULT_LOAN_DAYS = 14;

    public static void initializeDatabase() {
        System.out.println("Initializing Database...");

        librarians.put("admin", "admin123");

        addMember("M001", "John Doe", "john@email.com", "password123", "123-456-7890", "123 Main St", "01/15/1990");
        addMember("M002", "Jane Smith", "jane@email.com", "password456", "987-654-3210", "456 Oak Ave", "03/22/1995");
        addMember("M003", "Bob Wilson", "bob@email.com", "password789", "555-123-4567", "789 Pine St", "07/08/1988");

        addBook("B001", "Harry Potter and the Sorcerer's Stone", "J.K. Rowling", "Fantasy", 5,
                "The first novel in the Harry Potter series.", "978-0439708180", "Scholastic", 1997);
        addBook("B002", "The Great Gatsby", "F. Scott Fitzgerald", "Fiction", 3,
                "A story of wealth and love in the Jazz Age.", "978-0743273565", "Scribner", 1925);
        addBook("B003", "To Kill a Mockingbird", "Harper Lee", "Classic", 4,
                "A story of racial injustice.", "978-0061120084", "HarperCollins", 1960);
        addBook("B004", "1984", "George Orwell", "Dystopian", 6,
                "A dystopian social science fiction novel.", "978-0451524935", "Signet Classics", 1949);
        addBook("B005", "The Hobbit", "J.R.R. Tolkien", "Fantasy", 4,
                "A fantasy novel about Bilbo Baggins.", "978-0547928227", "Houghton Mifflin", 1937);

        createSampleOverdueTransactions();

        System.out.println("Database initialized successfully!");
    }

    private static void createSampleOverdueTransactions() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -10);

        String transactionId = "T" + System.currentTimeMillis();
        HashMap<String, String> transaction = new HashMap<>();
        transaction.put("transaction_id", transactionId);
        transaction.put("book_id", "B002");
        transaction.put("member_id", "M001");
        transaction.put("borrow_date", cal.getTime().toString());
        transaction.put("due_date", cal.getTime().toString());
        transaction.put("loan_days", "14");
        transaction.put("status", "BORROWED");
        transaction.put("fee_assessed", "0.00");

        transactions.put(transactionId, transaction);

        if (books.containsKey("B002")) {
            int available = Integer.parseInt(books.get("B002").get("available_copies"));
            books.get("B002").put("available_copies", String.valueOf(available - 1));
        }
    }

    public static void addMember(String id, String name, String email, String password,
                                 String phone, String address, String dob) {
        HashMap<String, String> member = new HashMap<>();
        member.put("member_id", id);
        member.put("name", name);
        member.put("email", email);
        member.put("password", password);
        member.put("phone", phone);
        member.put("address", address);
        member.put("date_of_birth", dob);
        member.put("created_date", new Date().toString());
        member.put("total_fees", "0.00");
        member.put("membership_status", "Active");
        members.put(id, member);
    }

    public static ArrayList<HashMap<String, String>> getAllMembers() {
        return new ArrayList<>(members.values());
    }

    public static HashMap<String, String> getMember(String memberId) {
        return members.get(memberId);
    }

    public static boolean memberExists(String memberId) {
        return members.containsKey(memberId);
    }

    public static boolean authenticateMember(String memberId, String password) {
        if (!members.containsKey(memberId)) return false;
        return members.get(memberId).get("password").equals(password);
    }

    public static void updateMemberFees(String memberId, double additionalFee) {
        if (members.containsKey(memberId)) {
            double currentFees = Double.parseDouble(members.get(memberId).get("total_fees"));
            currentFees += additionalFee;
            members.get(memberId).put("total_fees", String.format("%.2f", currentFees));
        }
    }

    public static void addBook(String id, String title, String author, String category,
                               int copies, String description, String isbn, String publisher, int year) {
        HashMap<String, String> book = new HashMap<>();
        book.put("book_id", id);
        book.put("title", title);
        book.put("author", author);
        book.put("category", category);
        book.put("total_copies", String.valueOf(copies));
        book.put("available_copies", String.valueOf(copies));
        book.put("description", description);
        book.put("isbn", isbn);
        book.put("publisher", publisher);
        book.put("year", String.valueOf(year));
        books.put(id, book);
    }

    public static ArrayList<HashMap<String, String>> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public static HashMap<String, String> getBook(String bookId) {
        return books.get(bookId);
    }

    public static boolean bookExists(String bookId) {
        return books.containsKey(bookId);
    }

    public static int getAvailableCopies(String bookId) {
        if (!books.containsKey(bookId)) return 0;
        return Integer.parseInt(books.get(bookId).get("available_copies"));
    }

    public static String borrowBook(String bookId, String memberId, int loanDays) {
        if (!bookExists(bookId)) return "Book not found!";
        if (getAvailableCopies(bookId) <= 0) return "No copies available!";

        int available = getAvailableCopies(bookId);
        books.get(bookId).put("available_copies", String.valueOf(available - 1));

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, loanDays);
        Date dueDate = cal.getTime();

        String transactionId = "T" + System.currentTimeMillis();
        HashMap<String, String> transaction = new HashMap<>();
        transaction.put("transaction_id", transactionId);
        transaction.put("book_id", bookId);
        transaction.put("member_id", memberId);
        transaction.put("borrow_date", new Date().toString());
        transaction.put("due_date", dueDate.toString());
        transaction.put("loan_days", String.valueOf(loanDays));
        transaction.put("status", "BORROWED");
        transaction.put("fee_assessed", "0.00");

        transactions.put(transactionId, transaction);
        return "SUCCESS";
    }

    public static String returnBook(String bookId, String memberId) {
        String activeTransactionId = null;
        HashMap<String, String> activeTransaction = null;

        for (HashMap<String, String> trans : transactions.values()) {
            if (trans.get("book_id").equals(bookId) &&
                    trans.get("member_id").equals(memberId) &&
                    trans.get("status").equals("BORROWED")) {
                activeTransactionId = trans.get("transaction_id");
                activeTransaction = trans;
                break;
            }
        }

        if (activeTransactionId == null) {
            return "Book was not borrowed by this member!";
        }

        double lateFee = calculateLateFee(activeTransaction);
        if (lateFee > 0) {
            updateMemberFees(memberId, lateFee);
            activeTransaction.put("fee_assessed", String.format("%.2f", lateFee));
        }

        int available = getAvailableCopies(bookId);
        books.get(bookId).put("available_copies", String.valueOf(available + 1));

        activeTransaction.put("return_date", new Date().toString());
        activeTransaction.put("status", "RETURNED");

        return "SUCCESS" + (lateFee > 0 ? "|LATE_FEE:" + lateFee : "");
    }

    public static double calculateLateFee(HashMap<String, String> transaction) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
            Date dueDate = sdf.parse(transaction.get("due_date"));
            Date currentDate = new Date();

            if (currentDate.after(dueDate)) {
                long diffInMillies = currentDate.getTime() - dueDate.getTime();
                long diffInDays = diffInMillies / (1000 * 60 * 60 * 24);
                return diffInDays * LATE_FEE_PER_DAY;
            }
        } catch (Exception e) {
            System.err.println("Error calculating late fee: " + e.getMessage());
        }
        return 0;
    }

    public static ArrayList<HashMap<String, String>> getMemberBorrowedBooks(String memberId) {
        ArrayList<HashMap<String, String>> borrowed = new ArrayList<>();
        for (HashMap<String, String> trans : transactions.values()) {
            if (trans.get("member_id").equals(memberId) && trans.get("status").equals("BORROWED")) {
                String bookId = trans.get("book_id");
                if (books.containsKey(bookId)) {
                    HashMap<String, String> bookInfo = new HashMap<>(books.get(bookId));
                    bookInfo.put("due_date", trans.get("due_date"));
                    bookInfo.put("borrow_date", trans.get("borrow_date"));
                    borrowed.add(bookInfo);
                }
            }
        }
        return borrowed;
    }

    public static ArrayList<HashMap<String, String>> getMemberTransactionHistory(String memberId) {
        ArrayList<HashMap<String, String>> history = new ArrayList<>();
        for (HashMap<String, String> trans : transactions.values()) {
            if (trans.get("member_id").equals(memberId)) {
                String bookId = trans.get("book_id");
                if (books.containsKey(bookId)) {
                    HashMap<String, String> record = new HashMap<>(trans);
                    record.put("book_title", books.get(bookId).get("title"));
                    record.put("book_author", books.get(bookId).get("author"));
                    history.add(record);
                }
            }
        }
        return history;
    }

    public static ArrayList<HashMap<String, String>> getAllActiveTransactions() {
        ArrayList<HashMap<String, String>> active = new ArrayList<>();
        for (HashMap<String, String> trans : transactions.values()) {
            if (trans.get("status").equals("BORROWED")) {
                HashMap<String, String> fullInfo = new HashMap<>(trans);
                String bookId = trans.get("book_id");
                if (books.containsKey(bookId)) {
                    fullInfo.put("book_title", books.get(bookId).get("title"));
                    fullInfo.put("book_author", books.get(bookId).get("author"));
                }
                active.add(fullInfo);
            }
        }
        return active;
    }

    public static ArrayList<HashMap<String, String>> getOverdueBooks() {
        ArrayList<HashMap<String, String>> overdue = new ArrayList<>();
        for (HashMap<String, String> trans : transactions.values()) {
            if (trans.get("status").equals("BORROWED")) {
                double fee = calculateLateFee(trans);
                if (fee > 0) {
                    HashMap<String, String> overdueInfo = new HashMap<>(trans);
                    String bookId = trans.get("book_id");
                    if (books.containsKey(bookId)) {
                        overdueInfo.put("book_title", books.get(bookId).get("title"));
                        overdueInfo.put("late_fee", String.format("%.2f", fee));
                    }
                    overdue.add(overdueInfo);
                }
            }
        }
        return overdue;
    }

    public static boolean reserveBook(String bookId, String memberId) {
        if (!bookExists(bookId)) return false;

        ArrayList<String> reservationsList = reservations.getOrDefault(bookId, new ArrayList<>());
        if (!reservationsList.contains(memberId)) {
            reservationsList.add(memberId);
            reservations.put(bookId, reservationsList);
            return true;
        }
        return false;
    }

    public static ArrayList<HashMap<String, String>> getPopularBooks() {
        HashMap<String, Integer> borrowCount = new HashMap<>();
        for (HashMap<String, String> trans : transactions.values()) {
            String bookId = trans.get("book_id");
            borrowCount.put(bookId, borrowCount.getOrDefault(bookId, 0) + 1);
        }

        ArrayList<HashMap<String, String>> popular = new ArrayList<>();
        for (String bookId : borrowCount.keySet()) {
            if (books.containsKey(bookId)) {
                HashMap<String, String> bookInfo = new HashMap<>(books.get(bookId));
                bookInfo.put("borrow_count", String.valueOf(borrowCount.get(bookId)));
                popular.add(bookInfo);
            }
        }
        return popular;
    }

    public static double getTotalLateFeesCollected() {
        double total = 0;
        for (HashMap<String, String> trans : transactions.values()) {
            total += Double.parseDouble(trans.getOrDefault("fee_assessed", "0"));
        }
        return total;
    }

    public static boolean authenticateLibrarian(String username, String password) {
        return librarians.containsKey(username) && librarians.get(username).equals(password);
    }

    public static void close() {
        System.out.println("Database connection closed.");
    }
}