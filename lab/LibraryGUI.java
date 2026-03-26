import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class LibraryGUI {

    // Modern Color Scheme
    private static final Color PRIMARY_DARK = new Color(26, 35, 48);
    private static final Color PRIMARY_MEDIUM = new Color(44, 62, 80);
    private static final Color ACCENT_BLUE = new Color(52, 152, 219);
    private static final Color ACCENT_GREEN = new Color(46, 204, 113);
    private static final Color ACCENT_ORANGE = new Color(243, 156, 18);
    private static final Color ACCENT_RED = new Color(231, 76, 60);
    private static final Color ACCENT_PURPLE = new Color(155, 89, 182);
    private static final Color ACCENT_TEAL = new Color(26, 188, 156);
    private static final Color ACCENT_PINK = new Color(241, 128, 128);
    private static final Color BACKGROUND_GRAY = new Color(248, 249, 250);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(44, 62, 80);
    private static final Color TEXT_GRAY = new Color(127, 140, 141);
    private static final Color BORDER_LIGHT = new Color(236, 240, 241);

    // Current user
    private static String currentMemberId = "";
    private static boolean isLibrarian = false;
    private static JFrame currentMemberFrame = null;
    private static JFrame currentAdminFrame = null;
    private static JPanel booksCardPanel = null;
    private static CardLayout adminCardLayout;
    private static JPanel adminContentPanel;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LibraryBackend.shutdown();
        }));

        SwingUtilities.invokeLater(() -> showWelcomeScreen());
    }

    // ========== WELCOME SCREEN ==========
    static void showWelcomeScreen() {
        JFrame frame = new JFrame("Library Mate");
        frame.setSize(700, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_DARK);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PRIMARY_DARK);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(60, 0, 30, 0));

        JLabel title = new JLabel("📚 Library Mate", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Your Digital Library Companion", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        subtitle.setForeground(new Color(200, 200, 200));

        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        buttonPanel.setBackground(PRIMARY_DARK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 100, 60, 100));

        JButton memberLoginBtn = createStyledButton("🔐 Member Login", ACCENT_BLUE, 16);
        JButton adminLoginBtn = createStyledButton("👨‍💼 Librarian Login", ACCENT_GREEN, 16);
        JButton registerBtn = createStyledButton("📝 Register New Member", ACCENT_ORANGE, 16);
        JButton exitBtn = createStyledButton("❌ Exit System", ACCENT_RED, 16);

        memberLoginBtn.addActionListener(e -> { frame.dispose(); showLoginScreen("MEMBER"); });
        adminLoginBtn.addActionListener(e -> { frame.dispose(); showLoginScreen("LIBRARIAN"); });
        registerBtn.addActionListener(e -> { frame.dispose(); showRegistrationScreen(); });
        exitBtn.addActionListener(e -> System.exit(0));

        buttonPanel.add(memberLoginBtn);
        buttonPanel.add(adminLoginBtn);
        buttonPanel.add(registerBtn);
        buttonPanel.add(exitBtn);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);

        frame.add(panel);
        frame.setVisible(true);
    }

    // ========== LOGIN SCREEN ==========
    static void showLoginScreen(String userType) {
        JFrame frame = new JFrame(userType + " Login - Library Mate");
        frame.setSize(450, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(PRIMARY_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));

        JLabel title = new JLabel(userType + " Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        topPanel.add(title);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 20, 50));

        JLabel userLabel = new JLabel(userType.equals("LIBRARIAN") ? "Username:" : "Member ID:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(TEXT_DARK);
        JTextField userField = new JTextField();
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passLabel.setForeground(TEXT_DARK);
        JPasswordField passField = new JPasswordField();
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        if (userType.equals("MEMBER")) {
            userField.setText("M001");
            passField.setText("password123");
        } else {
            userField.setText("admin");
            passField.setText("admin123");
        }

        formPanel.add(userLabel);
        formPanel.add(userField);
        formPanel.add(passLabel);
        formPanel.add(passField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));

        JButton loginBtn = createStyledButton("Login", ACCENT_GREEN, 14);
        JButton backBtn = createStyledButton("Back", TEXT_GRAY, 14);

        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            boolean authenticated;
            if (userType.equals("LIBRARIAN")) {
                authenticated = LibraryBackend.authenticateLibrarian(username, password);
                if (authenticated) isLibrarian = true;
            } else {
                authenticated = LibraryBackend.authenticateMember(username, password);
                if (authenticated) {
                    isLibrarian = false;
                    currentMemberId = username;
                }
            }

            if (authenticated) {
                JOptionPane.showMessageDialog(frame, "✅ Welcome to Library Mate!", "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
                if (isLibrarian) showAdminDashboard();
                else showMemberDashboard();
            } else {
                JOptionPane.showMessageDialog(frame, "❌ Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        backBtn.addActionListener(e -> { frame.dispose(); showWelcomeScreen(); });

        buttonPanel.add(loginBtn);
        buttonPanel.add(backBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(panel);
        frame.setVisible(true);
    }

    // ========== REGISTRATION SCREEN ==========
    static void showRegistrationScreen() {
        JFrame frame = new JFrame("Register - Library Mate");
        frame.setSize(550, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(PRIMARY_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel title = new JLabel("📝 Join Library Mate", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        topPanel.add(title);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));

        JLabel idLabel = new JLabel("Member ID:");
        idLabel.setForeground(TEXT_DARK);
        JTextField idField = new JTextField(LibraryBackend.generateNextMemberId());
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));

        JLabel nameLabel = new JLabel("Full Name:*");
        nameLabel.setForeground(TEXT_DARK);
        JTextField nameField = new JTextField();

        JLabel emailLabel = new JLabel("Email:*");
        emailLabel.setForeground(TEXT_DARK);
        JTextField emailField = new JTextField();

        JLabel passLabel = new JLabel("Password:*");
        passLabel.setForeground(TEXT_DARK);
        JPasswordField passField = new JPasswordField();

        JLabel phoneLabel = new JLabel("Phone:*");
        phoneLabel.setForeground(TEXT_DARK);
        JTextField phoneField = new JTextField();

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setForeground(TEXT_DARK);
        JTextField addressField = new JTextField();

        JLabel dobLabel = new JLabel("Date of Birth:");
        dobLabel.setForeground(TEXT_DARK);
        JTextField dobField = new JTextField("MM/DD/YYYY");
        dobField.setForeground(Color.GRAY);

        dobField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (dobField.getText().equals("MM/DD/YYYY")) {
                    dobField.setText("");
                    dobField.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (dobField.getText().isEmpty()) {
                    dobField.setText("MM/DD/YYYY");
                    dobField.setForeground(Color.GRAY);
                }
            }
        });

        formPanel.add(idLabel);
        formPanel.add(idField);
        formPanel.add(nameLabel);
        formPanel.add(nameField);
        formPanel.add(emailLabel);
        formPanel.add(emailField);
        formPanel.add(passLabel);
        formPanel.add(passField);
        formPanel.add(phoneLabel);
        formPanel.add(phoneField);
        formPanel.add(addressLabel);
        formPanel.add(addressField);
        formPanel.add(dobLabel);
        formPanel.add(dobField);

        JLabel infoLabel = new JLabel("* Required fields | Password must be at least 6 characters", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        infoLabel.setForeground(TEXT_GRAY);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

        JButton registerBtn = createStyledButton("Register", ACCENT_GREEN, 14);
        JButton backBtn = createStyledButton("Back", TEXT_GRAY, 14);

        registerBtn.addActionListener(e -> {
            String memberId = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passField.getPassword());
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            String dob = dobField.getText().trim();

            String result = LibraryBackend.registerMember(memberId, name, email, password, phone, address, dob);

            if (result.equals("SUCCESS")) {
                JOptionPane.showMessageDialog(frame, "✅ Welcome to Library Mate!\nYour Member ID: " + memberId, "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
                showLoginScreen("MEMBER");
            } else {
                JOptionPane.showMessageDialog(frame, "❌ " + result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        backBtn.addActionListener(e -> { frame.dispose(); showWelcomeScreen(); });

        buttonPanel.add(registerBtn);
        buttonPanel.add(backBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(infoLabel, BorderLayout.SOUTH);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(panel);
        frame.setVisible(true);
    }

    // ========== MEMBER DASHBOARD ==========
    static void showMemberDashboard() {
        if (currentMemberFrame != null) currentMemberFrame.dispose();

        currentMemberFrame = new JFrame("Library Mate - " + currentMemberId);
        currentMemberFrame.setSize(1300, 800);
        currentMemberFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        currentMemberFrame.setLocationRelativeTo(null);

        HashMap<String, String> memberDetails = LibraryBackend.getMemberDetails(currentMemberId);
        String memberName = memberDetails.getOrDefault("name", "Member");
        double totalFees = LibraryBackend.getMemberTotalFees(currentMemberId);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_GRAY);

        JPanel header = createModernHeader(memberName, currentMemberId, totalFees);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel dashboardPanel = createMemberDashboardPanel();
        tabs.addTab("🏠 Dashboard", dashboardPanel);

        JPanel availableBooksPanel = new JPanel(new BorderLayout());
        availableBooksPanel.add(createAmazonBookCardsPanel(), BorderLayout.CENTER);
        tabs.addTab("📚 Available Books", availableBooksPanel);

        JPanel myBooksPanel = createMyBooksPanel();
        tabs.addTab("📖 My Books", myBooksPanel);

        JPanel historyPanel = createHistoryPanel();
        tabs.addTab("📜 History", historyPanel);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);

        currentMemberFrame.add(mainPanel);
        currentMemberFrame.setVisible(true);

        checkOverdueBooksAndNotify(currentMemberId);
    }

    static JPanel createModernHeader(String name, String memberId, double fees) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));

        JLabel logo = new JLabel("📚 Library Mate");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(ACCENT_BLUE);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setBackground(PRIMARY_DARK);

        JLabel welcomeLabel = new JLabel("Hello, " + name);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        welcomeLabel.setForeground(Color.WHITE);

        JLabel feeLabel = new JLabel("💰 $" + String.format("%.2f", fees));
        feeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        feeLabel.setForeground(fees > 0 ? ACCENT_ORANGE : Color.WHITE);

        JButton logoutBtn = createStyledButton("🚪 Logout", ACCENT_RED, 12);
        logoutBtn.addActionListener(e -> {
            currentMemberId = "";
            currentMemberFrame.dispose();
            currentMemberFrame = null;
            showWelcomeScreen();
        });

        userPanel.add(welcomeLabel);
        userPanel.add(feeLabel);
        userPanel.add(logoutBtn);

        header.add(logo, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    static JPanel createMemberDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_GRAY);

        HashMap<String, String> member = LibraryBackend.getMemberDetails(currentMemberId);
        ArrayList<HashMap<String, String>> borrowed = LibraryBackend.getMemberBorrowedBooks(currentMemberId);
        ArrayList<HashMap<String, String>> history = LibraryBackend.getMemberTransactionHistory(currentMemberId);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 20));
        statsPanel.setBackground(BACKGROUND_GRAY);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));

        statsPanel.add(createModernStatCard("📚 Books Borrowed", String.valueOf(borrowed.size()), ACCENT_BLUE));
        statsPanel.add(createModernStatCard("📜 Total Reads", String.valueOf(history.size()), ACCENT_GREEN));
        statsPanel.add(createModernStatCard("💰 Outstanding Fees", "$" + member.get("total_fees"), ACCENT_ORANGE));
        statsPanel.add(createModernStatCard("⭐ Membership", member.get("membership_status"), ACCENT_PURPLE));

        panel.add(statsPanel, BorderLayout.NORTH);

        return panel;
    }

    // ========== LIBRARIAN DASHBOARD WITH TILES ==========
    static void showAdminDashboard() {
        if (currentAdminFrame != null) currentAdminFrame.dispose();

        currentAdminFrame = new JFrame("Library Mate - Librarian Dashboard");
        currentAdminFrame.setSize(1300, 800);
        currentAdminFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        currentAdminFrame.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_GRAY);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("👨‍💼 Library Mate - Administration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JButton logoutBtn = createStyledButton("Sign Out", ACCENT_RED, 12);
        logoutBtn.addActionListener(e -> {
            isLibrarian = false;
            currentAdminFrame.dispose();
            currentAdminFrame = null;
            showWelcomeScreen();
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // Welcome Section
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(ACCENT_BLUE);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel welcomeLabel = new JLabel("Welcome back, Admin!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(Color.WHITE);

        JLabel dateLabel = new JLabel(new SimpleDateFormat("EEEE, MMMM d, yyyy").format(new Date()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(Color.WHITE);

        welcomePanel.add(welcomeLabel, BorderLayout.WEST);
        welcomePanel.add(dateLabel, BorderLayout.EAST);

        // Stats Cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 20, 20));
        statsPanel.setBackground(BACKGROUND_GRAY);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        int totalBooks = LibraryBackend.getAllBooks().size();
        int totalMembers = LibraryBackend.getAllMembers().size();
        int activeLoans = LibraryBackend.getAllActiveTransactions().size();
        int overdueCount = LibraryBackend.getOverdueBooks().size();
        double totalFees = LibraryBackend.getTotalLateFeesCollected();

        statsPanel.add(createModernStatCard("📚 Total Books", String.valueOf(totalBooks), ACCENT_BLUE));
        statsPanel.add(createModernStatCard("👥 Total Members", String.valueOf(totalMembers), ACCENT_GREEN));
        statsPanel.add(createModernStatCard("📖 Active Loans", String.valueOf(activeLoans), ACCENT_ORANGE));
        statsPanel.add(createModernStatCard("⚠️ Overdue", String.valueOf(overdueCount), ACCENT_RED));
        statsPanel.add(createModernStatCard("💰 Fees Collected", "$" + String.format("%.2f", totalFees), ACCENT_PURPLE));

        // Action Tiles Panel
        JPanel tilesPanel = new JPanel(new GridLayout(2, 4, 20, 20));
        tilesPanel.setBackground(BACKGROUND_GRAY);
        tilesPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 30));

        tilesPanel.add(createActionTile("👥 View Members", "Manage library members", ACCENT_BLUE, "members"));
        tilesPanel.add(createActionTile("📚 Add Book", "Add new books to library", ACCENT_GREEN, "addbook"));
        tilesPanel.add(createActionTile("📖 View Books", "Browse all books", ACCENT_ORANGE, "books"));
        tilesPanel.add(createActionTile("📤 Issue Book", "Lend books to members", ACCENT_PURPLE, "issue"));
        tilesPanel.add(createActionTile("📥 Return Book", "Process book returns", ACCENT_TEAL, "return"));
        tilesPanel.add(createActionTile("📜 Book History", "View transaction history", ACCENT_PINK, "history"));
        tilesPanel.add(createActionTile("📊 Reports", "Analytics and reports", new Color(52, 73, 94), "reports"));
        tilesPanel.add(createActionTile("⚙️ Admin Settings", "System configuration", TEXT_GRAY, "settings"));

        // Content Panel with Card Layout
        adminCardLayout = new CardLayout();
        adminContentPanel = new JPanel(adminCardLayout);
        adminContentPanel.setBackground(BACKGROUND_GRAY);

        adminContentPanel.add(createWelcomeContentPanel(), "welcome");
        adminContentPanel.add(createMembersPanel(), "members");
        adminContentPanel.add(createAddBookPanel(), "addbook");
        adminContentPanel.add(createAllBooksPanel(), "books");
        adminContentPanel.add(createIssueBookPanel(), "issue");
        adminContentPanel.add(createReturnBookPanel(), "return");
        adminContentPanel.add(createBookHistoryPanel(), "history");
        adminContentPanel.add(createReportsPanel(), "reports");
        adminContentPanel.add(createSettingsPanel(), "settings");

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(welcomePanel, BorderLayout.CENTER);
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        mainPanel.add(tilesPanel, BorderLayout.CENTER);
        mainPanel.add(adminContentPanel, BorderLayout.SOUTH);

        currentAdminFrame.add(mainPanel);
        currentAdminFrame.setVisible(true);
    }

    static JPanel createActionTile(String title, String description, Color color, String panelName) {
        JPanel tile = new JPanel(new BorderLayout());
        tile.setBackground(CARD_WHITE);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        tile.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel colorBar = new JPanel();
        colorBar.setBackground(color);
        colorBar.setPreferredSize(new Dimension(5, 60));

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CARD_WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_DARK);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(TEXT_GRAY);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setBackground(CARD_WHITE);
        textPanel.add(titleLabel);
        textPanel.add(descLabel);

        contentPanel.add(textPanel, BorderLayout.CENTER);

        tile.add(colorBar, BorderLayout.WEST);
        tile.add(contentPanel, BorderLayout.CENTER);

        tile.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                adminCardLayout.show(adminContentPanel, panelName);
                JOptionPane.showMessageDialog(tile, "Opening: " + title, "Navigation", JOptionPane.INFORMATION_MESSAGE);
            }
            public void mouseEntered(MouseEvent e) {
                tile.setBackground(new Color(250, 250, 250));
                tile.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color, 1),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
            public void mouseExited(MouseEvent e) {
                tile.setBackground(CARD_WHITE);
                tile.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        });

        return tile;
    }

    static JPanel createWelcomeContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_GRAY);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel welcomeMessage = new JLabel("<html><h2>Welcome to Library Mate Administration!</h2><br>" +
                "Use the tiles above to manage your library system.<br><br>" +
                "📊 Quick Stats:<br>" +
                "• Total Books: " + LibraryBackend.getAllBooks().size() + "<br>" +
                "• Active Members: " + LibraryBackend.getAllMembers().size() + "<br>" +
                "• Active Loans: " + LibraryBackend.getAllActiveTransactions().size() + "<br>" +
                "• Overdue Books: " + LibraryBackend.getOverdueBooks().size() + "<br><br>" +
                "Select any tile to get started!</html>");
        welcomeMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcomeMessage.setForeground(TEXT_DARK);

        panel.add(welcomeMessage, BorderLayout.CENTER);

        return panel;
    }

    static JPanel createMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"ID", "Name", "Email", "Phone", "Outstanding Fees", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        ArrayList<HashMap<String, String>> members = LibraryBackend.getAllMembers();
        for (HashMap<String, String> member : members) {
            model.addRow(new Object[]{
                    member.get("member_id"),
                    member.get("name"),
                    member.get("email"),
                    member.get("phone"),
                    "$" + member.get("total_fees"),
                    member.get("membership_status")
            });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    static JPanel createIssueBookPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));
        panel.setBackground(Color.WHITE);

        panel.add(new JLabel("Book ID:"));
        JTextField bookIdField = new JTextField();
        panel.add(bookIdField);

        panel.add(new JLabel("Member ID:"));
        JTextField memberIdField = new JTextField();
        panel.add(memberIdField);

        panel.add(new JLabel("Loan Period:"));
        String[] periods = {"7 days (1 week)", "14 days (2 weeks)", "21 days (3 weeks)"};
        JComboBox<String> periodBox = new JComboBox<>(periods);
        panel.add(periodBox);

        JButton issueBtn = createStyledButton("Issue Book", ACCENT_GREEN, 14);
        issueBtn.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            String memberId = memberIdField.getText().trim();
            int days = 14;
            if (periodBox.getSelectedIndex() == 0) days = 7;
            if (periodBox.getSelectedIndex() == 1) days = 14;
            if (periodBox.getSelectedIndex() == 2) days = 21;

            String result = LibraryBackend.borrowBook(bookId, memberId, days);
            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(panel, "✅ Book issued successfully!");
                bookIdField.setText("");
                memberIdField.setText("");
            } else {
                JOptionPane.showMessageDialog(panel, "❌ " + result);
            }
        });

        panel.add(issueBtn);

        return panel;
    }

    static JPanel createReturnBookPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));
        panel.setBackground(Color.WHITE);

        panel.add(new JLabel("Book ID:"));
        JTextField bookIdField = new JTextField();
        panel.add(bookIdField);

        panel.add(new JLabel("Member ID:"));
        JTextField memberIdField = new JTextField();
        panel.add(memberIdField);

        JButton returnBtn = createStyledButton("Return Book", ACCENT_ORANGE, 14);
        returnBtn.addActionListener(e -> {
            String result = LibraryBackend.returnBook(bookIdField.getText().trim(), memberIdField.getText().trim());
            if (result.startsWith("SUCCESS")) {
                String message = "✅ Book returned successfully!";
                if (result.contains("LATE_FEE:")) {
                    String fee = result.split(":")[1];
                    message = "⚠️ Late fee of $" + fee + " collected!";
                }
                JOptionPane.showMessageDialog(panel, message);
                bookIdField.setText("");
                memberIdField.setText("");
            } else {
                JOptionPane.showMessageDialog(panel, "❌ " + result);
            }
        });

        panel.add(returnBtn);

        return panel;
    }

    static JPanel createBookHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Transaction ID", "Book", "Member", "Borrow Date", "Return Date", "Status", "Late Fee"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        ArrayList<HashMap<String, String>> active = LibraryBackend.getAllActiveTransactions();
        for (HashMap<String, String> trans : active) {
            model.addRow(new Object[]{
                    trans.get("transaction_id"),
                    trans.get("book_title"),
                    trans.get("member_id"),
                    formatDate(trans.get("borrow_date")),
                    "Not Returned",
                    "Active",
                    "$0.00"
            });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    static JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));

        JTextArea settingsText = new JTextArea();
        settingsText.setEditable(false);
        settingsText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        settingsText.setText(
                "⚙️ System Settings\n\n" +
                        "• Late Fee Per Day: $2.00\n" +
                        "• Default Loan Period: 14 days\n" +
                        "• Maximum Books Per Member: 5\n" +
                        "• Reservation Validity: 3 days\n\n" +
                        "📧 Notification Settings\n" +
                        "• Overdue Alerts: Enabled\n" +
                        "• Due Date Reminders: 3 days before\n\n" +
                        "📊 Report Settings\n" +
                        "• Auto-generate monthly reports: Enabled\n" +
                        "• Export format: CSV, PDF\n\n" +
                        "To modify these settings, please contact the system administrator."
        );

        JScrollPane scrollPane = new JScrollPane(settingsText);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ========== COMMON COMPONENTS ==========

    static JPanel createModernStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(TEXT_GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    static JPanel createAmazonBookCardsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_GRAY);

        // Search Bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(BACKGROUND_GRAY);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JTextField searchField = new JTextField(30);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JButton searchBtn = createStyledButton("🔍 Search", ACCENT_BLUE, 12);
        searchBtn.addActionListener(e -> refreshBookCards(searchField.getText()));

        searchPanel.add(new JLabel("Search by Title or Author:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        booksCardPanel = new JPanel();
        booksCardPanel.setLayout(new GridLayout(0, 4, 20, 20));
        booksCardPanel.setBackground(BACKGROUND_GRAY);
        booksCardPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        refreshBookCards(null);

        JScrollPane scrollPane = new JScrollPane(booksCardPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(searchPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        return mainPanel;
    }

    static void refreshBookCards(String searchQuery) {
        if (booksCardPanel == null) return;
        booksCardPanel.removeAll();

        ArrayList<HashMap<String, String>> books = LibraryBackend.getAllBooks();

        for (HashMap<String, String> book : books) {
            String title = book.get("title").toLowerCase();
            String author = book.get("author").toLowerCase();

            if (searchQuery != null && !searchQuery.isEmpty() &&
                    !title.contains(searchQuery.toLowerCase()) &&
                    !author.contains(searchQuery.toLowerCase())) {
                continue;
            }

            JPanel card = createBookCard(book);
            booksCardPanel.add(card);
        }

        booksCardPanel.revalidate();
        booksCardPanel.repaint();
    }

    static JPanel createBookCard(HashMap<String, String> book) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel coverLabel = new JLabel("📖", SwingConstants.CENTER);
        coverLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        coverLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JLabel titleLabel = new JLabel(book.get("title"));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_DARK);

        JLabel authorLabel = new JLabel("by " + book.get("author"));
        authorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        authorLabel.setForeground(TEXT_GRAY);

        int available = LibraryBackend.getAvailableCopies(book.get("book_id"));
        int total = Integer.parseInt(book.get("total_copies"));

        JLabel availabilityLabel = new JLabel(available + " of " + total + " available");
        availabilityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        availabilityLabel.setForeground(available > 0 ? ACCENT_GREEN : ACCENT_RED);

        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 3, 3));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.add(titleLabel);
        infoPanel.add(authorLabel);
        infoPanel.add(availabilityLabel);

        JButton actionBtn;
        if (available > 0) {
            actionBtn = createStyledButton("📖 Rent Now", ACCENT_BLUE, 10);
            actionBtn.addActionListener(e -> showLoanPeriodDialog(book.get("book_id")));
        } else {
            actionBtn = createStyledButton("⏰ Reserve", TEXT_GRAY, 10);
            actionBtn.addActionListener(e -> {
                boolean reserved = LibraryBackend.reserveBook(book.get("book_id"), currentMemberId);
                if (reserved) {
                    JOptionPane.showMessageDialog(card, "✅ Book reserved!");
                } else {
                    JOptionPane.showMessageDialog(card, "❌ Unable to reserve.");
                }
            });
        }

        card.add(coverLabel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionBtn, BorderLayout.SOUTH);

        return card;
    }

    static void showLoanPeriodDialog(String bookId) {
        String[] periods = {"7 days (1 week)", "14 days (2 weeks)", "21 days (3 weeks)"};
        int[] days = {7, 14, 21};

        int choice = JOptionPane.showOptionDialog(null,
                "Select loan period:", "Borrow Book",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, periods, periods[1]);

        if (choice >= 0) {
            int loanDays = days[choice];
            String result = LibraryBackend.borrowBook(bookId, currentMemberId, loanDays);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(null, "✅ Book borrowed!\nLoan period: " + loanDays + " days");
                refreshMemberDashboard();
            } else {
                JOptionPane.showMessageDialog(null, "❌ " + result);
            }
        }
    }

    static JPanel createMyBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Book", "Author", "Borrowed Date", "Due Date", "Status", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };

        ArrayList<HashMap<String, String>> myBooks = LibraryBackend.getMemberBorrowedBooks(currentMemberId);

        for (HashMap<String, String> book : myBooks) {
            boolean overdue = isOverdue(book.get("due_date"));
            String status = overdue ? "⚠️ OVERDUE" : "✓ Active";

            model.addRow(new Object[]{
                    book.get("title"),
                    book.get("author"),
                    formatDate(book.get("borrow_date")),
                    formatDate(book.get("due_date")),
                    status,
                    "Return"
            });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ButtonEditorForReturn(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    static JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"Book", "Author", "Borrowed", "Returned", "Status", "Late Fee"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        ArrayList<HashMap<String, String>> history = LibraryBackend.getMemberTransactionHistory(currentMemberId);

        for (HashMap<String, String> record : history) {
            String status = record.get("status");
            model.addRow(new Object[]{
                    record.get("book_title"),
                    record.get("book_author"),
                    formatDate(record.get("borrow_date")),
                    status.equals("RETURNED") ? formatDate(record.get("return_date")) : "Not Returned",
                    status.equals("RETURNED") ? "✅ Returned" : "📖 Borrowed",
                    "$" + record.get("fee_assessed")
            });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    static JPanel createAllBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Title", "Author", "Category", "Copies", "Available", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (HashMap<String, String> book : LibraryBackend.getAllBooks()) {
            int available = LibraryBackend.getAvailableCopies(book.get("book_id"));
            int total = Integer.parseInt(book.get("total_copies"));
            model.addRow(new Object[]{
                    book.get("book_id"), book.get("title"), book.get("author"),
                    book.get("category"), total, available,
                    available > 0 ? "✅ Available" : "📖 Borrowed"
            });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    static JPanel createAddBookPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 15, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));
        formPanel.setBackground(Color.WHITE);

        JTextField idField = new JTextField(LibraryBackend.generateNextBookId());
        idField.setEditable(false);
        idField.setBackground(new Color(240, 240, 240));

        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField categoryField = new JTextField();
        JSpinner copiesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        JTextField isbnField = new JTextField();
        JTextField publisherField = new JTextField();
        JTextField yearField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);

        formPanel.add(new JLabel("Book ID:")); formPanel.add(idField);
        formPanel.add(new JLabel("Title:*")); formPanel.add(titleField);
        formPanel.add(new JLabel("Author:*")); formPanel.add(authorField);
        formPanel.add(new JLabel("Category:*")); formPanel.add(categoryField);
        formPanel.add(new JLabel("Copies:")); formPanel.add(copiesSpinner);
        formPanel.add(new JLabel("ISBN:")); formPanel.add(isbnField);
        formPanel.add(new JLabel("Publisher:")); formPanel.add(publisherField);
        formPanel.add(new JLabel("Year:")); formPanel.add(yearField);
        formPanel.add(new JLabel("Description:")); formPanel.add(new JScrollPane(descArea));

        JButton addBtn = createStyledButton("➕ Add Book", ACCENT_GREEN, 14);
        addBtn.addActionListener(e -> {
            int year = 2024;
            try {
                if (!yearField.getText().trim().isEmpty()) {
                    year = Integer.parseInt(yearField.getText().trim());
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Invalid year format!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = LibraryBackend.addBook(
                    idField.getText(), titleField.getText(), authorField.getText(),
                    categoryField.getText(), (Integer) copiesSpinner.getValue(),
                    descArea.getText(), isbnField.getText(), publisherField.getText(), year
            );

            if (result.equals("SUCCESS")) {
                JOptionPane.showMessageDialog(panel, "✅ Book added!");
                showAdminDashboard();
            } else {
                JOptionPane.showMessageDialog(panel, "❌ " + result);
            }
        });

        panel.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.add(addBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    static JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTabbedPane reportTabs = new JTabbedPane();

        JPanel popularPanel = new JPanel(new BorderLayout());
        String[] popularColumns = {"Book", "Author", "Borrow Count"};
        DefaultTableModel popularModel = new DefaultTableModel(popularColumns, 0);

        for (HashMap<String, String> book : LibraryBackend.getPopularBooks()) {
            popularModel.addRow(new Object[]{book.get("title"), book.get("author"), book.get("borrow_count")});
        }

        JTable popularTable = new JTable(popularModel);
        popularTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        popularTable.setRowHeight(30);
        popularPanel.add(new JScrollPane(popularTable), BorderLayout.CENTER);
        reportTabs.addTab("📈 Popular Books", popularPanel);

        JPanel financialPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        financialPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        double totalFees = LibraryBackend.getTotalLateFeesCollected();
        int overdueCount = LibraryBackend.getOverdueBooks().size();
        double estimatedRevenue = overdueCount * 14.0;

        financialPanel.add(createModernStatCard("💰 Total Late Fees Collected", "$" + String.format("%.2f", totalFees), ACCENT_GREEN));
        financialPanel.add(createModernStatCard("⚠️ Current Overdue Books", String.valueOf(overdueCount), ACCENT_RED));
        financialPanel.add(createModernStatCard("📊 Estimated Additional Revenue", "$" + String.format("%.2f", estimatedRevenue), ACCENT_ORANGE));

        reportTabs.addTab("💰 Financial Report", financialPanel);

        panel.add(reportTabs, BorderLayout.CENTER);

        return panel;
    }

    // ========== HELPER METHODS ==========

    static JButton createStyledButton(String text, Color color, int fontSize) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    static String formatDate(String dateStr) {
        if (dateStr == null) return "N/A";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
            Date date = sdf.parse(dateStr);
            return new SimpleDateFormat("MMM dd, yyyy").format(date);
        } catch (Exception e) {
            if (dateStr.length() > 10) return dateStr.substring(0, 10);
            return dateStr;
        }
    }

    static int calculateDaysLeft(String dueDateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
            Date dueDate = sdf.parse(dueDateStr);
            Date now = new Date();
            long diff = dueDate.getTime() - now.getTime();
            return (int) (diff / (1000 * 60 * 60 * 24));
        } catch (Exception e) {
            return 0;
        }
    }

    static boolean isOverdue(String dueDateStr) {
        return calculateDaysLeft(dueDateStr) < 0;
    }

    static void checkOverdueBooksAndNotify(String memberId) {
        ArrayList<HashMap<String, String>> borrowedBooks = LibraryBackend.getMemberBorrowedBooks(memberId);
        ArrayList<String> overdueBooks = new ArrayList<>();

        for (HashMap<String, String> book : borrowedBooks) {
            if (isOverdue(book.get("due_date"))) {
                overdueBooks.add(book.get("title"));
            }
        }

        if (!overdueBooks.isEmpty()) {
            String message = "⚠️ OVERDUE ALERT!\n\nYou have overdue books:\n";
            for (String title : overdueBooks) message += "• " + title + "\n";
            message += "\nLate fee: $2 per day per book.\nPlease return immediately!";
            JOptionPane.showMessageDialog(null, message, "⚠️ Overdue Books", JOptionPane.WARNING_MESSAGE);
        }
    }

    static void refreshMemberDashboard() {
        if (currentMemberFrame != null) showMemberDashboard();
    }

    // ========== TABLE BUTTON RENDERERS ==========

    static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() { setOpaque(true); }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            setBackground(ACCENT_BLUE);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
            return this;
        }
    }

    static class ButtonEditorForReturn extends DefaultCellEditor {
        protected JButton button;
        private boolean isPushed;
        private int currentRow;
        private JTable currentTable;

        public ButtonEditorForReturn(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            button.setText((value == null) ? "" : value.toString());
            isPushed = true;
            currentRow = row;
            currentTable = table;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed && currentTable != null) {
                String bookTitle = currentTable.getValueAt(currentRow, 0).toString();
                String result = LibraryBackend.returnBookByTitle(bookTitle, currentMemberId);

                if (result.startsWith("SUCCESS")) {
                    String message = "✅ Book returned!";
                    if (result.contains("LATE_FEE:")) {
                        String fee = result.split(":")[1];
                        message = "⚠️ Late fee of $" + fee + " added!";
                    }
                    JOptionPane.showMessageDialog(button, message);
                    refreshMemberDashboard();
                } else {
                    JOptionPane.showMessageDialog(button, "❌ " + result);
                }
            }
            isPushed = false;
            return "";
        }
    }
}