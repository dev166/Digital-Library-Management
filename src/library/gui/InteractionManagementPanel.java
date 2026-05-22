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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import library.database.LibraryRepository;
import library.model.Book;
import library.model.Comment;
import library.model.Like;
import library.model.Share;
import library.model.ViewRecord;
import library.model.Viewer;

public class InteractionManagementPanel extends JPanel {
    private final LibraryRepository repository;
    private final JComboBox<String> typeCombo;
    private final JComboBox<Viewer> viewerCombo;
    private final JComboBox<Book> bookCombo;
    private final JTextArea messageArea;
    private final JTextField platformField;
    private final JTextField dateField;
    private final JTextField idField;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public InteractionManagementPanel() {
        repository = LibraryRepository.getInstance();
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        typeCombo = new JComboBox<>(new String[]{"Comment", "Like", "Share", "View"});
        viewerCombo = new JComboBox<>();
        bookCombo = new JComboBox<>();
        messageArea = new JTextArea(3, 20);
        platformField = new JTextField();
        dateField = new JTextField("2026-05-05");
        idField = new JTextField();
        tableModel = new DefaultTableModel(new String[]{"Type", "ID", "Viewer", "Book", "Message/Platform", "Date"}, 0);
        table = new JTable(tableModel);

        AppIconFactory.styleCombo(typeCombo);
        AppIconFactory.styleCombo(viewerCombo);
        AppIconFactory.styleCombo(bookCombo);
        AppIconFactory.styleTextField(platformField);
        AppIconFactory.styleTextField(dateField);
        AppIconFactory.styleTextField(idField);
        AppIconFactory.styleTable(table);
        messageArea.setFont(Theme.BODY_FONT);
        messageArea.setForeground(Theme.TEXT);
        messageArea.setBackground(Color.WHITE);

        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());
        typeCombo.addActionListener(e -> updateFieldState());

        repository.addChangeListener(() -> {
            refreshCombos();
            refreshTable();
        });
        refreshCombos();
        refreshTable();
        updateFieldState();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR), "Interaction Management"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(panel, gbc, 0, "Type", typeCombo);
        addField(panel, gbc, 1, "Interaction ID", idField);
        addField(panel, gbc, 2, "Viewer", viewerCombo);
        addField(panel, gbc, 3, "Book", bookCombo);
        addField(panel, gbc, 4, "Message", new JScrollPane(messageArea));
        addField(panel, gbc, 5, "Platform", platformField);
        addField(panel, gbc, 6, "Date", dateField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(createButton("Add", new Color(46, 125, 50), e -> addInteraction()));
        buttons.add(createButton("Update", new Color(2, 119, 189), e -> updateInteraction()));
        buttons.add(createButton("Delete", new Color(183, 28, 28), e -> deleteInteraction()));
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
        panel.add(new JLabel(labelText + ":"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private JButton createButton(String text, Color color, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        AppIconFactory.styleButton(button, color, AppIconFactory.createSectionIcon("interactions", 16));
        button.addActionListener(listener);
        return button;
    }

    private void refreshCombos() {
        Viewer selectedViewer = (Viewer) viewerCombo.getSelectedItem();
        viewerCombo.removeAllItems();
        for (Viewer viewer : repository.getViewers()) {
            viewerCombo.addItem(viewer);
        }
        if (selectedViewer != null) {
            viewerCombo.setSelectedItem(selectedViewer);
        }
        viewerCombo.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                AppIconFactory.rendererLabel(value == null ? "" : value.getFullName(), isSelected, list));

        Book selectedBook = (Book) bookCombo.getSelectedItem();
        bookCombo.removeAllItems();
        for (Book book : repository.getBooks()) {
            bookCombo.addItem(book);
        }
        if (selectedBook != null) {
            bookCombo.setSelectedItem(selectedBook);
        }
        bookCombo.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                AppIconFactory.rendererLabel(value == null ? "" : value.getTitle(), isSelected, list));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Comment comment : repository.getComments()) {
            tableModel.addRow(new Object[]{"Comment", comment.getCommentId(), comment.getViewer().getFullName(),
                    comment.getBook().getTitle(), comment.getMessage(), comment.getCommentDate()});
        }
        for (Like like : repository.getLikes()) {
            tableModel.addRow(new Object[]{"Like", like.getLikeId(), like.getViewer().getFullName(),
                    like.getBook().getTitle(), "-", like.getLikeDate()});
        }
        for (Share share : repository.getShares()) {
            tableModel.addRow(new Object[]{"Share", share.getShareId(), share.getViewer().getFullName(),
                    share.getBook().getTitle(), share.getPlatform(), share.getShareDate()});
        }
        for (ViewRecord view : repository.getViews()) {
            tableModel.addRow(new Object[]{"View", view.getViewId(), view.getViewer().getFullName(),
                    view.getBook().getTitle(), "-", view.getViewDate()});
        }
    }

    private void addInteraction() {
        try {
            String type = (String) typeCombo.getSelectedItem();
            Viewer viewer = (Viewer) viewerCombo.getSelectedItem();
            Book book = (Book) bookCombo.getSelectedItem();
            String date = requireText(dateField.getText(), "Date");
            if (viewer == null || book == null) {
                throw new IllegalArgumentException("Please add viewers and books first.");
            }

            switch (type) {
                case "Comment":
                    repository.addComment(new Comment(repository.nextCommentId(), viewer, book,
                            requireText(messageArea.getText(), "Message"), date));
                    break;
                case "Like":
                    repository.addLike(new Like(repository.nextLikeId(), viewer, book, date));
                    break;
                case "Share":
                    repository.addShare(new Share(repository.nextShareId(), viewer, book,
                            requireText(platformField.getText(), "Platform"), date));
                    break;
                default:
                    repository.addView(new ViewRecord(repository.nextViewId(), viewer, book, date));
                    break;
            }
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateInteraction() {
        try {
            int id = parseRequiredInt(idField.getText(), "Interaction ID");
            String type = (String) typeCombo.getSelectedItem();
            Viewer viewer = (Viewer) viewerCombo.getSelectedItem();
            Book book = (Book) bookCombo.getSelectedItem();
            String date = requireText(dateField.getText(), "Date");

            switch (type) {
                case "Comment":
                    repository.updateComment(new Comment(id, viewer, book, requireText(messageArea.getText(), "Message"), date));
                    break;
                case "Like":
                    repository.updateLike(new Like(id, viewer, book, date));
                    break;
                case "Share":
                    repository.updateShare(new Share(id, viewer, book, requireText(platformField.getText(), "Platform"), date));
                    break;
                default:
                    repository.updateView(new ViewRecord(id, viewer, book, date));
                    break;
            }
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteInteraction() {
        try {
            repository.deleteInteraction((String) typeCombo.getSelectedItem(), parseRequiredInt(idField.getText(), "Interaction ID"));
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        typeCombo.setSelectedItem(tableModel.getValueAt(row, 0).toString());
        idField.setText(tableModel.getValueAt(row, 1).toString());
        selectViewerByName(tableModel.getValueAt(row, 2).toString());
        selectBookByTitle(tableModel.getValueAt(row, 3).toString());
        String content = tableModel.getValueAt(row, 4).toString();
        messageArea.setText("Comment".equals(typeCombo.getSelectedItem()) ? content : "");
        platformField.setText("Share".equals(typeCombo.getSelectedItem()) ? content : "");
        dateField.setText(tableModel.getValueAt(row, 5).toString());
        updateFieldState();
    }

    private void selectViewerByName(String fullName) {
        for (int i = 0; i < viewerCombo.getItemCount(); i++) {
            Viewer viewer = viewerCombo.getItemAt(i);
            if (viewer.getFullName().equals(fullName)) {
                viewerCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void selectBookByTitle(String title) {
        for (int i = 0; i < bookCombo.getItemCount(); i++) {
            Book book = bookCombo.getItemAt(i);
            if (book.getTitle().equals(title)) {
                bookCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void updateFieldState() {
        String type = (String) typeCombo.getSelectedItem();
        boolean comment = "Comment".equals(type);
        boolean share = "Share".equals(type);
        messageArea.setEnabled(comment);
        platformField.setEnabled(share);
        if (!comment) {
            messageArea.setText("");
        }
        if (!share) {
            platformField.setText("");
        }
    }

    private void clearForm() {
        idField.setText("");
        messageArea.setText("");
        platformField.setText("");
        dateField.setText("2026-05-05");
        typeCombo.setSelectedIndex(0);
        if (viewerCombo.getItemCount() > 0) {
            viewerCombo.setSelectedIndex(0);
        }
        if (bookCombo.getItemCount() > 0) {
            bookCombo.setSelectedIndex(0);
        }
        table.clearSelection();
        updateFieldState();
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
