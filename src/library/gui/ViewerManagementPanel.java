package library.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import library.database.LibraryRepository;
import library.model.Viewer;

public class ViewerManagementPanel extends JPanel {
    private final LibraryRepository repository;
    private final JTextField viewerIdField;
    private final JTextField fullNameField;
    private final JTextField gmailField;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ViewerManagementPanel() {
        repository = LibraryRepository.getInstance();
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        viewerIdField = new JTextField();
        fullNameField = new JTextField();
        gmailField = new JTextField();
        tableModel = new DefaultTableModel(new String[]{"Viewer ID", "Full Name", "Gmail Address"}, 0);
        table = new JTable(tableModel);

        AppIconFactory.styleTextField(viewerIdField);
        AppIconFactory.styleTextField(fullNameField);
        AppIconFactory.styleTextField(gmailField);
        AppIconFactory.styleTable(table);

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());

        repository.addChangeListener(this::refreshTable);
        refreshTable();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR), "Viewer Management"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(panel, gbc, 0, "Viewer ID", viewerIdField);
        addField(panel, gbc, 1, "Full Name", fullNameField);
        addField(panel, gbc, 2, "Gmail Address", gmailField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(createButton("Add", new Color(46, 125, 50), e -> addViewer()));
        buttons.add(createButton("Update", new Color(2, 119, 189), e -> updateViewer()));
        buttons.add(createButton("Delete", new Color(183, 28, 28), e -> deleteViewer()));
        buttons.add(createButton("Clear", new Color(97, 97, 97), e -> clearForm()));

        gbc.gridx = 0;
        gbc.gridy = 3;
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
        AppIconFactory.styleButton(button, color, AppIconFactory.createSectionIcon("viewers", 16));
        button.addActionListener(listener);
        return button;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Viewer viewer : repository.getViewers()) {
            tableModel.addRow(new Object[]{viewer.getViewerId(), viewer.getFullName(), viewer.getGmailAddress()});
        }
    }

    private void addViewer() {
        try {
            int id = parseRequiredInt(viewerIdField.getText(), "Viewer ID");
            if (repository.isViewerIdUsed(id)) {
                showError("Viewer ID already exists.");
                return;
            }
            String fullName = requireText(fullNameField.getText(), "Full Name");
            String gmail = requireText(gmailField.getText(), "Gmail Address");
            repository.addViewer(new Viewer(id, fullName, gmail));
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateViewer() {
        try {
            int id = parseRequiredInt(viewerIdField.getText(), "Viewer ID");
            if (!repository.isViewerIdUsed(id)) {
                showError("Viewer not found.");
                return;
            }
            repository.updateViewer(new Viewer(id, requireText(fullNameField.getText(), "Full Name"),
                    requireText(gmailField.getText(), "Gmail Address")));
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteViewer() {
        try {
            int id = parseRequiredInt(viewerIdField.getText(), "Viewer ID");
            repository.deleteViewer(id);
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            viewerIdField.setText(tableModel.getValueAt(row, 0).toString());
            fullNameField.setText(tableModel.getValueAt(row, 1).toString());
            gmailField.setText(tableModel.getValueAt(row, 2).toString());
        }
    }

    private void clearForm() {
        viewerIdField.setText("");
        fullNameField.setText("");
        gmailField.setText("");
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
