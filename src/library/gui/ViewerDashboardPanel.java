package library.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;

import library.database.LibraryRepository;

public class ViewerDashboardPanel extends JPanel {
    private final JLabel booksValue;
    private final JLabel viewersValue;
    private final JLabel interactionsValue;
    private final JLabel membershipValue;

    public ViewerDashboardPanel() {
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel hero = new JPanel(new BorderLayout(12, 12));
        hero.setBackground(new Color(46, 125, 50));
        hero.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));

        JLabel title = new JLabel("Welcome to the Digital Library");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "<html>Browse books, open content in PDF/PPT/Audio formats, and interact with your library community.</html>"
        );
        subtitle.setFont(Theme.SUBTITLE_FONT);
        subtitle.setForeground(new Color(232, 245, 233));

        JPanel textBlock = new JPanel(new BorderLayout(0, 8));
        textBlock.setOpaque(false);
        textBlock.add(title, BorderLayout.NORTH);
        textBlock.add(subtitle, BorderLayout.CENTER);

        hero.add(textBlock, BorderLayout.CENTER);
        hero.add(new IllustrationPanel(new Color(46, 125, 50), new Color(102, 187, 106)), BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(2, 2, 16, 16));
        cards.setOpaque(false);
        booksValue = new JLabel();
        viewersValue = new JLabel();
        membershipValue = new JLabel();
        interactionsValue = new JLabel();
        cards.add(createCard("Browse Books", booksValue, AppIconFactory.createSectionIcon("books", 30)));
        cards.add(createCard("Open Content", viewersValue, AppIconFactory.createSectionIcon("library", 30)));
        cards.add(createCard("Membership", membershipValue, AppIconFactory.createSectionIcon("membership", 30)));
        cards.add(createCard("Interactions", interactionsValue, AppIconFactory.createSectionIcon("interactions", 30)));

        add(hero, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);

        LibraryRepository.getInstance().addChangeListener(this::refreshMetrics);
        refreshMetrics();
    }

    private JPanel createCard(String titleText, JLabel body, Icon icon) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Theme.PANEL_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel(titleText, icon, JLabel.LEFT);
        title.setFont(Theme.LABEL_FONT);
        title.setForeground(Theme.TEXT);
        title.setIconTextGap(10);

        body.setFont(Theme.BODY_FONT);
        body.setForeground(Theme.SOFT_TEXT);

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void refreshMetrics() {
        LibraryRepository repository = LibraryRepository.getInstance();
        booksValue.setText("<html><body style='width:240px'>Available books: " + repository.getBooks().size()
                + "<br>Browse titles by subject and format.</body></html>");
        viewersValue.setText("<html><body style='width:240px'>Registered viewers: " + repository.getViewers().size()
                + "<br>Open PDF, PPT and audio resources.</body></html>");
        membershipValue.setText("<html><body style='width:240px'>Current member: "
                + (repository.getCurrentViewer() == null ? "None" : repository.getCurrentViewer().getFullName())
                + "<br>Check status and subscription dates.</body></html>");
        int totalInteractions = repository.getComments().size()
                + repository.getLikes().size()
                + repository.getShares().size()
                + repository.getViews().size();
        interactionsValue.setText("<html><body style='width:240px'>Total interactions: " + totalInteractions
                + "<br>Comment, like, share and view books easily.</body></html>");
    }
}
