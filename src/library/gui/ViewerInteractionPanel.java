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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import library.database.LibraryRepository;
import library.model.Book;
import library.model.Comment;
import library.model.Like;
import library.model.Share;
import library.model.ViewRecord;
import library.model.Viewer;

public class ViewerInteractionPanel extends JPanel {
    private final LibraryRepository repository;
    private final JComboBox<Book> bookCombo;
    private final JComboBox<String> actionCombo;
    private final JTextArea messageArea;
    private final JComboBox<String> platformCombo;
    private final DefaultTableModel tableModel;

    public ViewerInteractionPanel() {
        repository = LibraryRepository.getInstance();
        bookCombo = new JComboBox<>();
        actionCombo = new JComboBox<>(new String[]{"Comment", "Like", "Share", "View"});
        messageArea = new JTextArea(3, 24);
        platformCombo = new JComboBox<>(new String[]{"WhatsApp", "Telegram", "Email", "Facebook"});
        tableModel = new DefaultTableModel(new String[]{"Book", "Action", "Message/Platform", "Date"}, 0);
        AppIconFactory.styleCombo(bookCombo);
        AppIconFactory.styleCombo(actionCombo);
        AppIconFactory.styleCombo(platformCombo);
        messageArea.setFont(Theme.BODY_FONT);
        messageArea.setForeground(Theme.TEXT);
        messageArea.setBackground(Color.WHITE);
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(buildInteractionForm(), BorderLayout.NORTH);
        add(buildActivityTable(), BorderLayout.CENTER);

        repository.addChangeListener(() -> {
            refreshBookCombo();
            refreshActivityTable();
        });
        refreshBookCombo();
        refreshActivityTable();
    }

    private JPanel buildInteractionForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        actionCombo.addActionListener(e -> updateFieldState());
        addField(panel, gbc, 0, "Select Book", bookCombo);
        addField(panel, gbc, 1, "Action", actionCombo);

        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        addField(panel, gbc, 2, "Comment Message", new JScrollPane(messageArea));

        addField(panel, gbc, 3, "Share Platform", platformCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(createActionButton("Post Comment", new Color(46, 125, 50), this::postComment));
        buttons.add(createActionButton("Like Book", new Color(2, 119, 189), this::likeBook));
        buttons.add(createActionButton("Share", new Color(123, 31, 162), this::shareBook));
        buttons.add(createActionButton("Mark View", new Color(97, 97, 97), this::markView));

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        updateFieldState();
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;

        JLabel label = new JLabel(labelText + ":");
        label.setFont(Theme.LABEL_FONT);
        label.setForeground(Theme.TEXT);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private JPanel buildActivityTable() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel("My Activity");
        title.setFont(Theme.LABEL_FONT);
        title.setForeground(Theme.TEXT);

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        AppIconFactory.styleTable(table);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JButton createActionButton(String text, Color color, Runnable action) {
        JButton button = new JButton(text);
        AppIconFactory.styleButton(button, color, AppIconFactory.createSectionIcon("interactions", 16));
        button.addActionListener(e -> action.run());
        return button;
    }

    private void refreshBookCombo() {
        Book selected = (Book) bookCombo.getSelectedItem();
        bookCombo.removeAllItems();
        for (Book book : repository.getBooks()) {
            bookCombo.addItem(book);
        }
        if (selected != null) {
            bookCombo.setSelectedItem(selected);
        }
        bookCombo.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                AppIconFactory.rendererLabel(value == null ? "" : value.getTitle(), isSelected, list));
    }

    private void refreshActivityTable() {
        tableModel.setRowCount(0);
        Viewer currentViewer = repository.getCurrentViewer();
        if (currentViewer == null) {
            return;
        }
        for (Comment comment : repository.getComments()) {
            if (comment.getViewer().getViewerId() == currentViewer.getViewerId()) {
                tableModel.addRow(new Object[]{comment.getBook().getTitle(), "Comment", comment.getMessage(), comment.getCommentDate()});
            }
        }
        for (Like like : repository.getLikes()) {
            if (like.getViewer().getViewerId() == currentViewer.getViewerId()) {
                tableModel.addRow(new Object[]{like.getBook().getTitle(), "Like", "-", like.getLikeDate()});
            }
        }
        for (Share share : repository.getShares()) {
            if (share.getViewer().getViewerId() == currentViewer.getViewerId()) {
                tableModel.addRow(new Object[]{share.getBook().getTitle(), "Share", share.getPlatform(), share.getShareDate()});
            }
        }
        for (ViewRecord view : repository.getViews()) {
            if (view.getViewer().getViewerId() == currentViewer.getViewerId()) {
                tableModel.addRow(new Object[]{view.getBook().getTitle(), "View", "-", view.getViewDate()});
            }
        }
    }

    private void updateFieldState() {
        String action = (String) actionCombo.getSelectedItem();
        boolean comment = "Comment".equals(action);
        boolean share = "Share".equals(action);
        messageArea.setEnabled(comment);
        platformCombo.setEnabled(share);
    }

    private Book getSelectedBook() {
        return (Book) bookCombo.getSelectedItem();
    }

    private void postComment() {
        Book book = getSelectedBook();
        Viewer viewer = repository.getCurrentViewer();
        if (book != null && viewer != null && !messageArea.getText().trim().isEmpty()) {
            repository.addComment(new Comment(repository.nextCommentId(), viewer, book, messageArea.getText().trim(), "2026-05-05"));
            messageArea.setText("");
        }
    }

    private void likeBook() {
        Book book = getSelectedBook();
        Viewer viewer = repository.getCurrentViewer();
        if (book != null && viewer != null) {
            repository.addLike(new Like(repository.nextLikeId(), viewer, book, "2026-05-05"));
        }
    }

    private void shareBook() {
        Book book = getSelectedBook();
        Viewer viewer = repository.getCurrentViewer();
        if (book != null && viewer != null) {
            repository.addShare(new Share(repository.nextShareId(), viewer, book, (String) platformCombo.getSelectedItem(), "2026-05-05"));
        }
    }

    private void markView() {
        Book book = getSelectedBook();
        Viewer viewer = repository.getCurrentViewer();
        if (book != null && viewer != null) {
            repository.addView(new ViewRecord(repository.nextViewId(), viewer, book, "2026-05-05"));
        }
    }
}
