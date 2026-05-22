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
import library.model.Membership;
import library.model.Viewer;

public class MembershipPanel extends JPanel {
    private final LibraryRepository repository;
    private final JTextField membershipIdField;
    private final JComboBox<Viewer> viewerCombo;
    private final JTextField startDateField;
    private final JTextField endDateField;
    private final JComboBox<String> statusCombo;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public MembershipPanel() {
        repository = LibraryRepository.getInstance();
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        membershipIdField = new JTextField();
        viewerCombo = new JComboBox<>();
        startDateField = new JTextField();
        endDateField = new JTextField();
        statusCombo = new JComboBox<>(new String[]{"Active", "Suspended", "Expired"});
        tableModel = new DefaultTableModel(new String[]{"Membership ID", "Viewer", "Start Date", "End Date", "Status"}, 0);
        table = new JTable(tableModel);

        AppIconFactory.styleTextField(membershipIdField);
        AppIconFactory.styleTextField(startDateField);
        AppIconFactory.styleTextField(endDateField);
        AppIconFactory.styleCombo(viewerCombo);
        AppIconFactory.styleCombo(statusCombo);
        AppIconFactory.styleTable(table);

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());

        repository.addChangeListener(() -> {
            refreshViewerCombo();
            refreshTable();
        });
        refreshViewerCombo();
        refreshTable();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR), "Membership Management"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(panel, gbc, 0, "Membership ID", membershipIdField);
        addField(panel, gbc, 1, "Viewer", viewerCombo);
        addField(panel, gbc, 2, "Start Date", startDateField);
        addField(panel, gbc, 3, "End Date", endDateField);
        addField(panel, gbc, 4, "Status", statusCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(createButton("Add", new Color(46, 125, 50), e -> addMembership()));
        buttons.add(createButton("Update", new Color(2, 119, 189), e -> updateMembership()));
        buttons.add(createButton("Delete", new Color(183, 28, 28), e -> deleteMembership()));
        buttons.add(createButton("Clear", new Color(97, 97, 97), e -> clearForm()));

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(labelText + ":"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color color, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        AppIconFactory.styleButton(button, color, AppIconFactory.createSectionIcon("membership", 16));
        button.addActionListener(listener);
        return button;
    }

    private void refreshViewerCombo() {
        Viewer selected = (Viewer) viewerCombo.getSelectedItem();
        viewerCombo.removeAllItems();
        for (Viewer viewer : repository.getViewers()) {
            viewerCombo.addItem(viewer);
        }
        if (selected != null) {
            viewerCombo.setSelectedItem(selected);
        }
        viewerCombo.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                AppIconFactory.rendererLabel(value == null ? "" : value.getFullName(), isSelected, list));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Membership membership : repository.getMemberships()) {
            String viewerName = membership.getViewer() == null ? "" : membership.getViewer().getFullName();
            tableModel.addRow(new Object[]{
                    membership.getMembershipId(),
                    viewerName,
                    membership.getStartDate(),
                    membership.getEndDate(),
                    membership.getStatus()
            });
        }
    }

    private void addMembership() {
        try {
            int id = parseRequiredInt(membershipIdField.getText(), "Membership ID");
            if (repository.isMembershipIdUsed(id)) {
                showError("Membership ID already exists.");
                return;
            }
            Viewer viewer = (Viewer) viewerCombo.getSelectedItem();
            if (viewer == null) {
                showError("Please add a viewer first.");
                return;
            }
            repository.addMembership(new Membership(
                    id,
                    requireText(startDateField.getText(), "Start Date"),
                    requireText(endDateField.getText(), "End Date"),
                    (String) statusCombo.getSelectedItem(),
                    viewer
            ));
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateMembership() {
        try {
            int id = parseRequiredInt(membershipIdField.getText(), "Membership ID");
            if (!repository.isMembershipIdUsed(id)) {
                showError("Membership not found.");
                return;
            }
            Viewer viewer = (Viewer) viewerCombo.getSelectedItem();
            repository.updateMembership(new Membership(
                    id,
                    requireText(startDateField.getText(), "Start Date"),
                    requireText(endDateField.getText(), "End Date"),
                    (String) statusCombo.getSelectedItem(),
                    viewer
            ));
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteMembership() {
        try {
            int id = parseRequiredInt(membershipIdField.getText(), "Membership ID");
            repository.deleteMembership(id);
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            membershipIdField.setText(tableModel.getValueAt(row, 0).toString());
            startDateField.setText(tableModel.getValueAt(row, 2).toString());
            endDateField.setText(tableModel.getValueAt(row, 3).toString());
            statusCombo.setSelectedItem(tableModel.getValueAt(row, 4).toString());
            String viewerName = tableModel.getValueAt(row, 1).toString();
            for (int i = 0; i < viewerCombo.getItemCount(); i++) {
                Viewer viewer = viewerCombo.getItemAt(i);
                if (viewer.getFullName().equals(viewerName)) {
                    viewerCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void clearForm() {
        membershipIdField.setText("");
        startDateField.setText("");
        endDateField.setText("");
        if (viewerCombo.getItemCount() > 0) {
            viewerCombo.setSelectedIndex(0);
        }
        statusCombo.setSelectedIndex(0);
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
