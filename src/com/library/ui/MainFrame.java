package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainFrame extends JFrame {
    private static final String BUILD_ID = "amber-heron-42";

    private final Library library = new Library();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtTitle = new JTextField(15);
    private final JTextField txtAuthor = new JTextField(15);
    private final JTextField txtYear = new JTextField(7);
    private final JComboBox<String> cmbGenre = new JComboBox<>(new String[]{
            "Fiction", "Non-Fiction", "Sci-Fi", "History", "Programming", "Self-Help"
    });
    private final JTextField txtSearch = new JTextField(16);

    private int idCounter = 1;

    public MainFrame() {
        super("Library Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        String[] cols = {"ID", "Title", "Author", "Year", "Genre", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openDetailsDialog();
                }
            }
        });

        add(makeTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(makeBottomPanel(), BorderLayout.SOUTH);

        loadStarterData();
        refreshTable(library.getAll());
    }

    private JPanel makeTopPanel() {
        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 5));
        form.add(new JLabel("Title"));
        form.add(new JLabel("Author"));
        form.add(new JLabel("Year"));
        form.add(new JLabel("Genre"));

        form.add(txtTitle);
        form.add(txtAuthor);
        form.add(txtYear);
        form.add(cmbGenre);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnSearch = new JButton("Search");
        JButton btnClear = new JButton("Clear");

        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable(library.search(txtSearch.getText()));
            }
        });

        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            clearInputs();
            refreshTable(library.getAll());
        });

        searchBar.add(new JLabel("Search (Title / Author):"));
        searchBar.add(txtSearch);
        searchBar.add(btnSearch);
        searchBar.add(btnClear);

        top.add(form, BorderLayout.CENTER);
        top.add(searchBar, BorderLayout.SOUTH);
        return top;
    }

    private JPanel makeBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));

        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnBorrow = new JButton("Borrow");
        JButton btnReturn = new JButton("Return");

        btnAdd.addActionListener(e -> onAddBook());
        btnEdit.addActionListener(e -> onEditItem());
        btnDelete.addActionListener(e -> onDeleteItem());
        btnBorrow.addActionListener(e -> onBorrowItem());
        btnReturn.addActionListener(e -> onReturnItem());

        bottom.add(btnAdd);
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        bottom.add(btnBorrow);
        bottom.add(btnReturn);
        return bottom;
    }

    public void refreshTable(List<LibraryItem> list) {
        tableModel.setRowCount(0);
        for (LibraryItem item : list) {
            String authorText = "-";
            String genreText = "-";
            if (item instanceof Book) {
                Book b = (Book) item;
                authorText = b.getAuthor();
                genreText = b.getGenre();
            } else if (item instanceof Magazine) {
                Magazine m = (Magazine) item;
                genreText = "Magazine (Issue " + m.getIssueNumber() + ")";
            }

            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    authorText,
                    item.getYear(),
                    genreText,
                    item.getStatusLabel()
            });
        }
    }

    private void onAddBook() {
        try {
            String title = checkNotEmpty(txtTitle.getText(), "Title");
            String author = checkNotEmpty(txtAuthor.getText(), "Author");
            int year = readYear(txtYear.getText());
            String genre = (String) cmbGenre.getSelectedItem();

            String id = nextId();
            Book book = new Book(id, title, year, author, genre);
            library.add(book);
            refreshTable(library.getAll());
            clearInputs();
        } catch (IllegalArgumentException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void onEditItem() {
        String id = getSelectedId();
        if (id == null) {
            showAlert("Select a row in the table first.");
            return;
        }
        try {
            String title = checkNotEmpty(txtTitle.getText(), "Title");
            String author = checkNotEmpty(txtAuthor.getText(), "Author");
            int year = readYear(txtYear.getText());
            String genre = (String) cmbGenre.getSelectedItem();

            boolean ok = library.update(id, title, year, author, genre);
            if (!ok) {
                showAlert("Item not found.");
                return;
            }
            refreshTable(library.getAll());
            clearInputs();
        } catch (IllegalArgumentException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void onDeleteItem() {
        String id = getSelectedId();
        if (id == null) {
            showAlert("Select a row to delete.");
            return;
        }
        int ans = JOptionPane.showConfirmDialog(
                this,
                "Delete " + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (ans == JOptionPane.YES_OPTION) {
            library.remove(id);
            refreshTable(library.getAll());
            clearInputs();
        }
    }

    private void onBorrowItem() {
        String id = getSelectedId();
        if (id == null) {
            showAlert("Select an item to borrow.");
            return;
        }
        LibraryItem item = library.findById(id);
        if (item == null) {
            showAlert("Item not found.");
            return;
        }
        String borrower = JOptionPane.showInputDialog(this, "Borrower name:");
        if (borrower == null) {
            return;
        }
        try {
            item.borrow(borrower);
            refreshTable(library.getAll());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void onReturnItem() {
        String id = getSelectedId();
        if (id == null) {
            showAlert("Select an item to return.");
            return;
        }
        LibraryItem item = library.findById(id);
        if (item == null) {
            showAlert("Item not found.");
            return;
        }
        try {
            item.returnItem();
            refreshTable(library.getAll());
        } catch (IllegalStateException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void openDetailsDialog() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        LibraryItem item = library.findById(id);
        if (item != null) {
            JOptionPane.showMessageDialog(this, item.getDetails(), "Item Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private String getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        Object val = tableModel.getValueAt(row, 0);
        return val == null ? null : val.toString();
    }

    private void fillFormFromSelectedRow() {
        String id = getSelectedId();
        if (id == null) {
            return;
        }
        LibraryItem item = library.findById(id);
        if (item == null) {
            return;
        }
        txtTitle.setText(item.getTitle());
        txtYear.setText(String.valueOf(item.getYear()));
        if (item instanceof Book) {
            Book b = (Book) item;
            txtAuthor.setText(b.getAuthor());
            cmbGenre.setSelectedItem(b.getGenre());
        } else {
            txtAuthor.setText("");
        }
    }

    private void clearInputs() {
        txtTitle.setText("");
        txtAuthor.setText("");
        txtYear.setText("");
        cmbGenre.setSelectedIndex(0);
        table.clearSelection();
    }

    private String checkNotEmpty(String val, String label) {
        if (val == null || val.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return val.trim();
    }

    private int readYear(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Year cannot be empty.");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Year must be a whole number.");
        }
    }

    private String nextId() {
        String id;
        do {
            id = String.format("B%03d", idCounter++);
        } while (library.findById(id) != null);
        return id;
    }

    private void showAlert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    private void loadStarterData() {
        library.add(new Book(nextId(), "Clean Code", 2008, "Robert C. Martin", "Programming"));
        library.add(new Book(nextId(), "Dune", 1965, "Frank Herbert", "Sci-Fi"));
        library.add(new Magazine("M001", "National Geographic", 2024, "08"));
    }
}