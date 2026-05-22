package library.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import library.database.LibraryRepository;
import library.model.Author;
import library.model.Book;

public class BookPanel extends JPanel {
    private final LibraryRepository repository;
    private final JTextField bookIdField;
    private final JTextField titleField;
    private final JTextField categoryField;
    private final JTextField versionField;
    private final JTextField yearField;
    private final JComboBox<Author> authorCombo;
    private final JComboBox<String> contentTypeCombo;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public BookPanel() {
        repository = LibraryRepository.getInstance();

        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        bookIdField = new JTextField();
        titleField = new JTextField();
        categoryField = new JTextField();
        versionField = new JTextField();
        yearField = new JTextField();
        authorCombo = new JComboBox<>();
        authorCombo.setEditable(true);
        contentTypeCombo = new JComboBox<>(new String[]{"PDF", "PPT", "AUDIO"});
        tableModel = new DefaultTableModel(new String[]{"Book ID", "Title", "Category", "Version", "Year", "Author", "Type"}, 0);
        table = new JTable(tableModel);

        AppIconFactory.styleTextField(bookIdField);
        AppIconFactory.styleTextField(titleField);
        AppIconFactory.styleTextField(categoryField);
        AppIconFactory.styleTextField(versionField);
        AppIconFactory.styleTextField(yearField);
        AppIconFactory.styleCombo(authorCombo);
        AppIconFactory.styleCombo(contentTypeCombo);
        AppIconFactory.styleTable(table);

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());

        repository.addChangeListener(() -> {
            refreshAuthorCombo();
            refreshTable();
        });
        refreshAuthorCombo();
        refreshTable();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR), "Book Management"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(panel, gbc, 0, "Book ID", bookIdField);
        addField(panel, gbc, 1, "Title", titleField);
        addField(panel, gbc, 2, "Subject Category", categoryField);
        addField(panel, gbc, 3, "Version Number", versionField);
        addField(panel, gbc, 4, "Year Published", yearField);
        addField(panel, gbc, 5, "Author", authorCombo);
        addField(panel, gbc, 6, "Content Type", contentTypeCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(createButton("Add", new Color(46, 125, 50), e -> addBook()));
        buttons.add(createButton("Update", new Color(2, 119, 189), e -> updateBook()));
        buttons.add(createButton("Delete", new Color(183, 28, 28), e -> deleteBook()));
        buttons.add(createButton("Clear", new Color(97, 97, 97), e -> clearForm()));

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText + ":");
        label.setFont(Theme.LABEL_FONT);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color color, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        AppIconFactory.styleButton(button, color, AppIconFactory.createSectionIcon("books", 16));
        button.addActionListener(listener);
        return button;
    }

    private void refreshAuthorCombo() {
        Author selected = (Author) authorCombo.getSelectedItem();
        authorCombo.removeAllItems();
        for (Author author : repository.getAuthors()) {
            authorCombo.addItem(author);
        }
        if (selected != null) {
            authorCombo.setSelectedItem(selected);
        }
        authorCombo.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                AppIconFactory.rendererLabel(value == null ? "" : value.getFullName(), isSelected, list));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Book book : repository.getBooks()) {
            String type = repository.getInteractionContentType(book);
            String authorName = book.getAuthor() == null ? "" : book.getAuthor().getFullName();
            tableModel.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getSubjectCategory(),
                    book.getVersionNumber(),
                    book.getYearPublished(),
                    authorName,
                    type
            });
        }
    }

    private void addBook() {
        try {
            int id = parseRequiredInt(bookIdField.getText(), "Book ID");
            if (repository.isBookIdUsed(id)) {
                showError("Book ID already exists.");
                return;
            }

            Book book = buildBookFromForm();
            repository.addBook(book);
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateBook() {
        try {
            int id = parseRequiredInt(bookIdField.getText(), "Book ID");
            if (!repository.isBookIdUsed(id)) {
                showError("Book not found.");
                return;
            }

            Book book = buildBookFromForm();
            repository.updateBook(book, (String) contentTypeCombo.getSelectedItem());
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteBook() {
        try {
            int id = parseRequiredInt(bookIdField.getText(), "Book ID");
            repository.deleteBook(id);
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private Book buildBookFromForm() {
        int id = parseRequiredInt(bookIdField.getText(), "Book ID");
        String title = requireText(titleField.getText(), "Title");
        String category = requireText(categoryField.getText(), "Subject Category");
        int version = parseRequiredInt(versionField.getText(), "Version Number");
        int year = parseRequiredInt(yearField.getText(), "Year Published");
        Author author = resolveAuthorFromInput();
        Book book = new Book(id, title, category, version, year, author);
        book.addContent(repository.createContentByType(id, title, (String) contentTypeCombo.getSelectedItem()));
        return book;
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            bookIdField.setText(tableModel.getValueAt(row, 0).toString());
            titleField.setText(tableModel.getValueAt(row, 1).toString());
            categoryField.setText(tableModel.getValueAt(row, 2).toString());
            versionField.setText(tableModel.getValueAt(row, 3).toString());
            yearField.setText(tableModel.getValueAt(row, 4).toString());
            String authorName = tableModel.getValueAt(row, 5).toString();
            for (int i = 0; i < authorCombo.getItemCount(); i++) {
                Author author = authorCombo.getItemAt(i);
                if (author.getFullName().equals(authorName)) {
                    authorCombo.setSelectedIndex(i);
                    break;
                }
            }
            contentTypeCombo.setSelectedItem(tableModel.getValueAt(row, 6).toString());
        }
    }

    private void clearForm() {
        bookIdField.setText("");
        titleField.setText("");
        categoryField.setText("");
        versionField.setText("");
        yearField.setText("");
        if (authorCombo.getItemCount() > 0) {
            authorCombo.setSelectedIndex(0);
        } else {
            authorCombo.setSelectedItem("");
        }
        contentTypeCombo.setSelectedIndex(0);
        table.clearSelection();
    }

    private Author resolveAuthorFromInput() {
        Object selectedItem = authorCombo.getEditor().getItem();
        if (selectedItem instanceof Author) {
            return (Author) selectedItem;
        }

        String authorName = requireText(String.valueOf(selectedItem), "Author");
        Author author = repository.findAuthorByName(authorName);
        if (author != null) {
            return author;
        }
        return repository.findOrCreateAuthor(authorName);
    }

    private int parseRequiredInt(String text, String fieldName) {
        try {
            return Integer.parseInt(requireText(text, fieldName));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
    }

    private String requireText(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return text.trim();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
