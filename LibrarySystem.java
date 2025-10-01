import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class LibrarySystem extends JFrame {
    // Book class
    class Book {
        private String title;
        private String author;
        private String isbn;
        private String category;
        private int publicationYear;
        private boolean isAvailable;

        public Book(String title, String author, String isbn, String category, int publicationYear) {
            this.title = title;
            this.author = author;
            this.isbn = isbn;
            this.category = category;
            this.publicationYear = publicationYear;
            this.isAvailable = true;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getAuthor() {
            return author;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public String getIsbn() {
            return isbn;
        }

        public void setIsbn(String isbn) {
            this.isbn = isbn;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public int getPublicationYear() {
            return publicationYear;
        }

        public void setPublicationYear(int publicationYear) {
            this.publicationYear = publicationYear;
        }

        public boolean isAvailable() {
            return isAvailable;
        }

        public void setAvailable(boolean available) {
            isAvailable = available;
        }

        @Override
        public String toString() {
            return String.format("%s by %s (%s) - %s", title, author, isbn, isAvailable ? "Available" : "Borrowed");
        }
    }

    // Library class
    class Library {
        private List<Book> books;
        private List<String> categories;

        public Library() {
            books = new ArrayList<>();
            categories = new ArrayList<>();
            initializeCategories();
            addSampleBooks();
        }

        private void initializeCategories() {
            categories.add("Fiction");
            categories.add("Science Fiction");
            categories.add("Mystery");
            categories.add("Romance");
            categories.add("Biography");
            categories.add("History");
            categories.add("Science");
            categories.add("Technology");
            categories.add("Fantasy");
            categories.add("Children");
        }

        private void addSampleBooks() {
            addBook(new Book("The Great Gatsby", "F. Scott Fitzgerald", "978-0-7432-7356-5", "Fiction", 1925));
            addBook(new Book("To Kill a Mockingbird", "Harper Lee", "978-0-06-112008-4", "Fiction", 1960));
            addBook(new Book("1984", "George Orwell", "978-0-452-28423-4", "Science Fiction", 1949));
            addBook(new Book("Pride and Prejudice", "Jane Austen", "978-0-14-143951-8", "Romance", 1813));
            addBook(new Book("The Catcher in the Rye", "J.D. Salinger", "978-0-316-76948-0", "Fiction", 1951));
            addBook(new Book("The Hobbit", "J.R.R. Tolkien", "978-0-547-92822-7", "Fantasy", 1937));
        }

        public void addBook(Book book) {
            books.add(book);
        }

        public boolean removeBook(String isbn) {
            return books.removeIf(book -> book.getIsbn().equals(isbn));
        }

        public Book findBook(String isbn) {
            for (Book book : books) {
                if (book.getIsbn().equals(isbn)) {
                    return book;
                }
            }
            return null;
        }

        public List<Book> getAllBooks() {
            return new ArrayList<>(books);
        }

        public List<Book> getAvailableBooks() {
            List<Book> availableBooks = new ArrayList<>();
            for (Book book : books) {
                if (book.isAvailable()) {
                    availableBooks.add(book);
                }
            }
            return availableBooks;
        }

        public List<Book> getBorrowedBooks() {
            List<Book> borrowedBooks = new ArrayList<>();
            for (Book book : books) {
                if (!book.isAvailable()) {
                    borrowedBooks.add(book);
                }
            }
            return borrowedBooks;
        }

        public List<Book> searchBooks(String keyword) {
            List<Book> result = new ArrayList<>();
            String lowerKeyword = keyword.toLowerCase();

            for (Book book : books) {
                if (book.getTitle().toLowerCase().contains(lowerKeyword) ||
                        book.getAuthor().toLowerCase().contains(lowerKeyword) ||
                        book.getIsbn().toLowerCase().contains(lowerKeyword) ||
                        book.getCategory().toLowerCase().contains(lowerKeyword)) {
                    result.add(book);
                }
            }
            return result;
        }

        public List<Book> getBooksByCategory(String category) {
            List<Book> result = new ArrayList<>();
            for (Book book : books) {
                if (book.getCategory().equalsIgnoreCase(category)) {
                    result.add(book);
                }
            }
            return result;
        }

        public boolean borrowBook(String isbn) {
            Book book = findBook(isbn);
            if (book != null && book.isAvailable()) {
                book.setAvailable(false);
                return true;
            }
            return false;
        }

        public boolean returnBook(String isbn) {
            Book book = findBook(isbn);
            if (book != null && !book.isAvailable()) {
                book.setAvailable(true);
                return true;
            }
            return false;
        }

        public List<String> getCategories() {
            return new ArrayList<>(categories);
        }

        public void addCategory(String category) {
            if (!categories.contains(category)) {
                categories.add(category);
            }
        }

        public int getTotalBooks() {
            return books.size();
        }

        public int getAvailableBooksCount() {
            return getAvailableBooks().size();
        }

        public int getBorrowedBooksCount() {
            return getBorrowedBooks().size();
        }
    }

    // GUI Components
    private Library library;
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private JTextField titleField, authorField, isbnField, searchField, yearField;
    private JComboBox<String> categoryComboBox;
    private JLabel statsLabel;

    public LibrarySystem() {
        library = new Library();
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("📚 Advanced Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Create main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // Create header
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // Create center panel with book list and search
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);

        // Create footer with operations
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
        refreshBookTable();
        updateStatistics();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Title
        JLabel titleLabel = new JLabel("📖 Advanced Library Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.BLACK);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Statistics
        statsLabel = new JLabel();
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statsLabel.setForeground(Color.BLACK);
        headerPanel.add(statsLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(240, 245, 250));

        // Left panel for adding books and filters
        centerPanel.add(createLeftPanel(), BorderLayout.WEST);

        // Right panel for book list
        centerPanel.add(createBookListPanel(), BorderLayout.CENTER);

        return centerPanel;
    }

    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(240, 245, 250));
        leftPanel.setPreferredSize(new Dimension(350, 0));

        // Add book panel
        leftPanel.add(createAddBookPanel());
        leftPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Search panel
        leftPanel.add(createSearchPanel());
        leftPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Filter panel
        leftPanel.add(createFilterPanel());
        leftPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Quick actions panel
        leftPanel.add(createQuickActionsPanel());

        return leftPanel;
    }

    private JPanel createAddBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "➕ Add New Book"));
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(createLabel("Title:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        titleField = new JTextField();
        panel.add(titleField, gbc);

        // Author
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createLabel("Author:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        authorField = new JTextField();
        panel.add(authorField, gbc);

        // ISBN
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(createLabel("ISBN:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 2;
        isbnField = new JTextField();
        panel.add(isbnField, gbc);

        // Category
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(createLabel("Category:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 3;
        categoryComboBox = new JComboBox<>();
        updateCategoryComboBox();
        panel.add(categoryComboBox, gbc);

        // Publication Year
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(createLabel("Year:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 4;
        yearField = new JTextField();
        panel.add(yearField, gbc);

        // Add button
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        JButton addButton = createStyledButton("Add Book", new Color(46, 204, 113));
        addButton.addActionListener(e -> addBook());
        panel.add(addButton, gbc);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "🔍 Search Books"));
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        searchField = new JTextField();
        panel.add(searchField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);

        JButton searchButton = createStyledButton("Search", new Color(52, 152, 219));
        searchButton.addActionListener(e -> searchBooks());
        buttonPanel.add(searchButton);

        JButton clearButton = createStyledButton("Clear", new Color(149, 165, 166));
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refreshBookTable();
        });
        buttonPanel.add(clearButton);

        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "📊 Filter Books"));
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JButton allButton = createStyledButton("Show All", new Color(52, 152, 219));
        allButton.addActionListener(e -> refreshBookTable());
        panel.add(allButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JButton availableButton = createStyledButton("Available Only", new Color(46, 204, 113));
        availableButton.addActionListener(e -> showAvailableBooks());
        panel.add(availableButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JButton borrowedButton = createStyledButton("Borrowed Only", new Color(230, 126, 34));
        borrowedButton.addActionListener(e -> showBorrowedBooks());
        panel.add(borrowedButton, gbc);

        return panel;
    }

    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "⚡ Quick Actions"));
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JButton addCategoryButton = createStyledButton("Add Category", new Color(155, 89, 182));
        addCategoryButton.addActionListener(e -> addNewCategory());
        panel.add(addCategoryButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JButton exportButton = createStyledButton("Export List", new Color(52, 73, 94));
        exportButton.addActionListener(e -> exportBookList());
        panel.add(exportButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JButton statsButton = createStyledButton("View Statistics", new Color(241, 196, 15));
        statsButton.addActionListener(e -> showStatistics());
        panel.add(statsButton, gbc);

        return panel;
    }

    private JPanel createBookListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
                "📚 Book Collection"));
        panel.setBackground(Color.WHITE);

        // Create table model
        String[] columns = { "Title", "Author", "ISBN", "Category", "Year", "Status" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new JTable(tableModel);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.getTableHeader().setReorderingAllowed(false);
        booksTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        booksTable.setRowHeight(30);
        booksTable.setShowGrid(true);
        booksTable.setGridColor(new Color(220, 220, 220));

        // Customize table header
        booksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        booksTable.getTableHeader().setBackground(new Color(70, 130, 180));
        booksTable.getTableHeader().setForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(booksTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(240, 245, 250));

        JButton borrowButton = createStyledButton("📥 Borrow Book", new Color(46, 204, 113));
        borrowButton.addActionListener(e -> borrowBook());
        panel.add(borrowButton);

        JButton returnButton = createStyledButton("📤 Return Book", new Color(230, 126, 34));
        returnButton.addActionListener(e -> returnBook());
        panel.add(returnButton);

        JButton removeButton = createStyledButton("🗑️ Remove Book", new Color(231, 76, 60));
        removeButton.addActionListener(e -> removeBook());
        panel.add(removeButton);

        JButton editButton = createStyledButton("✏️ Edit Book", new Color(155, 89, 182));
        editButton.addActionListener(e -> editBook());
        panel.add(editButton);

        JButton clearButton = createStyledButton("🧹 Clear Fields", new Color(149, 165, 166));
        clearButton.addActionListener(e -> clearAddFields());
        panel.add(clearButton);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        return button;
    }

    // Enhanced Action Methods
    private void addBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        String yearText = yearField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || yearText.isEmpty()) {
            showMessage("Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int publicationYear = Integer.parseInt(yearText);
            if (publicationYear < 1000 || publicationYear > 2030) {
                showMessage("Please enter a valid publication year (1000-2030)", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            showMessage("Please enter a valid number for publication year", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (library.findBook(isbn) != null) {
            showMessage("A book with this ISBN already exists", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Book newBook = new Book(title, author, isbn, category, Integer.parseInt(yearText));
        library.addBook(newBook);
        refreshBookTable();
        updateStatistics();
        clearAddFields();
        showMessage("Book added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void searchBooks() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshBookTable();
            return;
        }

        List<Book> results = library.searchBooks(keyword);
        updateTable(results);

        if (results.isEmpty()) {
            showMessage("No books found matching: " + keyword, "Search Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showAvailableBooks() {
        List<Book> availableBooks = library.getAvailableBooks();
        updateTable(availableBooks);
    }

    private void showBorrowedBooks() {
        List<Book> borrowedBooks = library.getBorrowedBooks();
        updateTable(borrowedBooks);
    }

    private void borrowBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a book to borrow", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String isbn = tableModel.getValueAt(selectedRow, 2).toString();
        String title = tableModel.getValueAt(selectedRow, 0).toString();

        if (library.borrowBook(isbn)) {
            refreshBookTable();
            updateStatistics();
            showMessage("Book '" + title + "' borrowed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showMessage("Book '" + title + "' is not available for borrowing", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void returnBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a book to return", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String isbn = tableModel.getValueAt(selectedRow, 2).toString();
        String title = tableModel.getValueAt(selectedRow, 0).toString();

        if (library.returnBook(isbn)) {
            refreshBookTable();
            updateStatistics();
            showMessage("Book '" + title + "' returned successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showMessage("Book '" + title + "' is not currently borrowed", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a book to remove", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String isbn = tableModel.getValueAt(selectedRow, 2).toString();
        String title = tableModel.getValueAt(selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove '" + title + "' from the library?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (library.removeBook(isbn)) {
                refreshBookTable();
                updateStatistics();
                showMessage("Book '" + title + "' removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void editBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a book to edit", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String isbn = tableModel.getValueAt(selectedRow, 2).toString();
        Book book = library.findBook(isbn);

        if (book != null) {
            // Create edit dialog
            JTextField titleField = new JTextField(book.getTitle());
            JTextField authorField = new JTextField(book.getAuthor());
            JComboBox<String> categoryCombo = new JComboBox<>();
            for (String category : library.getCategories()) {
                categoryCombo.addItem(category);
            }
            categoryCombo.setSelectedItem(book.getCategory());
            JTextField yearField = new JTextField(String.valueOf(book.getPublicationYear()));

            JPanel panel = new JPanel(new GridLayout(0, 1));
            panel.add(new JLabel("Title:"));
            panel.add(titleField);
            panel.add(new JLabel("Author:"));
            panel.add(authorField);
            panel.add(new JLabel("Category:"));
            panel.add(categoryCombo);
            panel.add(new JLabel("Publication Year:"));
            panel.add(yearField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Edit Book",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                book.setTitle(titleField.getText().trim());
                book.setAuthor(authorField.getText().trim());
                book.setCategory((String) categoryCombo.getSelectedItem());
                try {
                    book.setPublicationYear(Integer.parseInt(yearField.getText().trim()));
                } catch (NumberFormatException e) {
                    showMessage("Invalid year format", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                refreshBookTable();
                showMessage("Book updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void addNewCategory() {
        String newCategory = JOptionPane.showInputDialog(this, "Enter new category name:");
        if (newCategory != null && !newCategory.trim().isEmpty()) {
            library.addCategory(newCategory.trim());
            updateCategoryComboBox();
            showMessage("Category '" + newCategory + "' added successfully!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportBookList() {
        StringBuilder sb = new StringBuilder();
        sb.append("Library Book List\n");
        sb.append("=================\n\n");

        for (Book book : library.getAllBooks()) {
            sb.append(String.format("Title: %s\n", book.getTitle()));
            sb.append(String.format("Author: %s\n", book.getAuthor()));
            sb.append(String.format("ISBN: %s\n", book.getIsbn()));
            sb.append(String.format("Category: %s\n", book.getCategory()));
            sb.append(String.format("Year: %d\n", book.getPublicationYear()));
            sb.append(String.format("Status: %s\n", book.isAvailable() ? "Available" : "Borrowed"));
            sb.append("-----------------\n");
        }

        JTextArea textArea = new JTextArea(sb.toString(), 20, 50);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);

        JOptionPane.showMessageDialog(this, scrollPane, "Export Book List", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStatistics() {
        int total = library.getTotalBooks();
        int available = library.getAvailableBooksCount();
        int borrowed = library.getBorrowedBooksCount();

        String stats = String.format(
                "Library Statistics\n\n" +
                        "Total Books: %d\n" +
                        "Available: %d\n" +
                        "Borrowed: %d\n" +
                        "Availability Rate: %.1f%%",
                total, available, borrowed, total > 0 ? (available * 100.0 / total) : 0);

        showMessage(stats, "Library Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    // Helper Methods
    private void refreshBookTable() {
        updateTable(library.getAllBooks());
        searchField.setText("");
    }

    private void updateTable(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book book : books) {
            String status = book.isAvailable() ? "✅ Available" : "📖 Borrowed";
            tableModel.addRow(new Object[] {
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getCategory(),
                    book.getPublicationYear(),
                    status
            });
        }
    }

    private void updateStatistics() {
        int total = library.getTotalBooks();
        int available = library.getAvailableBooksCount();
        statsLabel.setText(String.format("Books: %d Total | %d Available | %d Borrowed",
                total, available, total - available));
    }

    private void updateCategoryComboBox() {
        categoryComboBox.removeAllItems();
        for (String category : library.getCategories()) {
            categoryComboBox.addItem(category);
        }
    }

    private void clearAddFields() {
        titleField.setText("");
        authorField.setText("");
        isbnField.setText("");
        yearField.setText("");
        categoryComboBox.setSelectedIndex(0);
        titleField.requestFocus();
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    // Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            LibrarySystem librarySystem = new LibrarySystem();
            librarySystem.setVisible(true);
        });
    }
}