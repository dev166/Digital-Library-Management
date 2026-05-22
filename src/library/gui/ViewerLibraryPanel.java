package library.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import library.database.LibraryRepository;
import library.model.Book;

public class ViewerLibraryPanel extends JPanel {
    private final LibraryRepository repository;
    private final JComboBox<String> categoryFilter;
    private final JPanel booksGrid;
    private final JLabel selectedBookLabel;
    private int selectedBookId;

    public ViewerLibraryPanel() {
        repository = LibraryRepository.getInstance();
        selectedBookId = -1;
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Theme.PANEL_BACKGROUND);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel("Available Books");
        title.setFont(Theme.LABEL_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel("Select a book to view details or open its content.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(new Color(90, 98, 104));

        categoryFilter = new JComboBox<>(new String[]{"All Categories"});
        categoryFilter.addActionListener(e -> refreshGrid());
        AppIconFactory.styleCombo(categoryFilter);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(subtitle, BorderLayout.CENTER);
        topPanel.add(categoryFilter, BorderLayout.EAST);

        booksGrid = new JPanel(new GridLayout(0, 3, 18, 18));
        booksGrid.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        actions.add(createActionButton("Open Book", new Color(46, 125, 50), this::openSelectedBook));
        actions.add(createActionButton("Play Audio", new Color(2, 119, 189), this::playSelectedAudio));
        actions.add(createActionButton("View Details", new Color(97, 97, 97), this::showBookDetails));

        selectedBookLabel = new JLabel("Select a book card to preview it here.");
        selectedBookLabel.setFont(Theme.BODY_FONT);
        selectedBookLabel.setForeground(Theme.SOFT_TEXT);

        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setBackground(Theme.PANEL_BACKGROUND);
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        actionsPanel.add(selectedBookLabel);
        actionsPanel.add(actions);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);
        JScrollPane scrollPane = new JScrollPane(booksGrid);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        center.add(scrollPane, BorderLayout.CENTER);
        center.add(actionsPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        repository.addChangeListener(() -> {
            refreshCategoryFilter();
            refreshGrid();
        });
        refreshCategoryFilter();
        refreshGrid();
    }

    private JButton createActionButton(String text, Color color, Runnable action) {
        JButton button = new JButton(text);
        AppIconFactory.styleButton(button, color, AppIconFactory.createSectionIcon("library", 16));
        button.addActionListener(e -> action.run());
        return button;
    }

    private void refreshCategoryFilter() {
        String selected = (String) categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem("All Categories");
        for (Book book : repository.getBooks()) {
            boolean exists = false;
            for (int i = 0; i < categoryFilter.getItemCount(); i++) {
                if (book.getSubjectCategory().equals(categoryFilter.getItemAt(i))) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                categoryFilter.addItem(book.getSubjectCategory());
            }
        }
        categoryFilter.setSelectedItem(selected == null ? "All Categories" : selected);
    }

    private void refreshGrid() {
        booksGrid.removeAll();
        String filter = (String) categoryFilter.getSelectedItem();
        boolean hasSelection = false;
        for (Book book : repository.getBooks()) {
            if (!"All Categories".equals(filter) && !book.getSubjectCategory().equals(filter)) {
                continue;
            }
            booksGrid.add(createBookCard(book));
            if (book.getBookId() == selectedBookId) {
                hasSelection = true;
            }
        }
        if (!hasSelection) {
            selectedBookId = -1;
            selectedBookLabel.setText("Select a book card to preview it here.");
        }
        booksGrid.revalidate();
        booksGrid.repaint();
    }

    private Book getSelectedBook() {
        if (selectedBookId < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book card first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return repository.findBookById(selectedBookId);
    }

    private void openSelectedBook() {
        Book book = getSelectedBook();
        if (book != null) {
            JOptionPane.showMessageDialog(this,
                    "Opening " + book.getTitle() + " in " + repository.getInteractionContentType(book) + " format.",
                    "Open Book",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void playSelectedAudio() {
        Book book = getSelectedBook();
        if (book != null) {
            String type = repository.getInteractionContentType(book);
            if (!"AUDIO".equals(type)) {
                JOptionPane.showMessageDialog(this, "Selected book is not an audio resource.", "Audio Only",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Playing audio for " + book.getTitle() + ".", "Audio Playback",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showBookDetails() {
        Book book = getSelectedBook();
        if (book != null) {
            JOptionPane.showMessageDialog(this, book.displayBookInfo(), "Book Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private JPanel createBookCard(Book book) {
        String type = repository.getInteractionContentType(book);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Theme.PANEL_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(book.getBookId() == selectedBookId ? Theme.TABLE_SELECTION : Theme.BORDER_COLOR, book.getBookId() == selectedBookId ? 2 : 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel cover = new JLabel(AppIconFactory.createBookCover(book.getTitle(), book.getSubjectCategory(), type, 210, 150));
        cover.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel title = new JLabel("<html><b>" + book.getTitle() + "</b></html>");
        title.setFont(Theme.LABEL_FONT);
        title.setForeground(Theme.TEXT);

        JLabel meta = new JLabel("<html>" + book.getSubjectCategory()
                + "<br>Version " + book.getVersionNumber()
                + " • " + book.getYearPublished()
                + "<br>Format: " + type + "</html>");
        meta.setFont(Theme.BODY_FONT);
        meta.setForeground(Theme.SOFT_TEXT);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(meta);

        JButton selectButton = new JButton(book.getBookId() == selectedBookId ? "Selected" : "Select Book");
        AppIconFactory.styleButton(selectButton, book.getBookId() == selectedBookId ? Theme.INFO : Theme.ACCENT,
                AppIconFactory.createSectionIcon("books", 16));
        selectButton.addActionListener(e -> {
            selectedBookId = book.getBookId();
            selectedBookLabel.setText("Selected: " + book.getTitle() + " by "
                    + (book.getAuthor() == null ? "Unknown" : book.getAuthor().getFullName()));
            refreshGrid();
        });

        card.add(cover, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);
        card.add(selectButton, BorderLayout.SOUTH);
        return card;
    }
}
