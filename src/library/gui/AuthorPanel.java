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

public class AuthorPanel extends JPanel {
    private final LibraryRepository repository;
    private final JTextField authorIdField;
    private final JTextField fullNameField;
    private final JComboBox<String> titleCombo;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AuthorPanel() {
        repository = LibraryRepository.getInstance();

        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        authorIdField = new JTextField();
        fullNameField = new JTextField();
        titleCombo = new JComboBox<>(new String[]{"Mr.", "Mrs.", "Ms.", "PhD", "Professor"});
        tableModel = new DefaultTableModel(new String[]{"Author ID", "Full Name", "Title"}, 0);
        table = new JTable(tableModel);

        AppIconFactory.styleTextField(authorIdField);
        AppIconFactory.styleTextField(fullNameField);
        AppIconFactory.styleCombo(titleCombo);
        AppIconFactory.styleTable(table);

        add(buildForm(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);

        repository.addChangeListener(this::refreshTable);
        refreshTable();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR), "Author Management"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(panel, gbc, 0, "Author ID", authorIdField);
        addField(panel, gbc, 1, "Full Name", fullNameField);
        addField(panel, gbc, 2, "Title", titleCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(createButton("Add", new Color(46, 125, 50), e -> addAuthor()));
        buttons.add(createButton("Update", new Color(2, 119, 189), e -> updateAuthor()));
        buttons.add(createButton("Delete", new Color(183, 28, 28), e -> deleteAuthor()));
        buttons.add(createButton("Clear", new Color(97, 97, 97), e -> clearForm()));

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        return panel;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());
        return new JScrollPane(table);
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
        AppIconFactory.styleButton(button, color, AppIconFactory.createSectionIcon("authors", 16));
        button.addActionListener(listener);
        return button;
    }

    private void addAuthor() {
        try {
            int id = parseRequiredInt(authorIdField.getText(), "Author ID");
            String fullName = requireText(fullNameField.getText(), "Full Name");
            String title = (String) titleCombo.getSelectedItem();

            if (repository.isAuthorIdUsed(id)) {
                showError("Author ID already exists.");
                return;
            }

            repository.addAuthor(new Author(id, fullName, title));
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateAuthor() {
        try {
            int id = parseRequiredInt(authorIdField.getText(), "Author ID");
            String fullName = requireText(fullNameField.getText(), "Full Name");
            String title = (String) titleCombo.getSelectedItem();

            if (!repository.isAuthorIdUsed(id)) {
                showError("Author not found.");
                return;
            }

            repository.updateAuthor(new Author(id, fullName, title));
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteAuthor() {
        try {
            int id = parseRequiredInt(authorIdField.getText(), "Author ID");
            repository.deleteAuthor(id);
            clearForm();
        } catch (IllegalStateException | IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Author author : repository.getAuthors()) {
            tableModel.addRow(new Object[]{author.getAuthorId(), author.getFullName(), author.getTitle()});
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            authorIdField.setText(tableModel.getValueAt(row, 0).toString());
            fullNameField.setText(tableModel.getValueAt(row, 1).toString());
            titleCombo.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        }
    }

    private void clearForm() {
        authorIdField.setText("");
        fullNameField.setText("");
        titleCombo.setSelectedIndex(0);
        table.clearSelection();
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
