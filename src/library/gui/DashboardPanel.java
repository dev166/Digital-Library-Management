package library.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardPanel extends JPanel {
    public DashboardPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Theme.HEADER_BACKGROUND);
        banner.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Digital Library Information Management System");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.HEADER_FOREGROUND);

        JLabel subtitle = new JLabel("Manage authors, books, viewers, memberships and interactions from one place.");
        subtitle.setFont(Theme.SUBTITLE_FONT);
        subtitle.setForeground(new Color(220, 230, 240));

        JPanel textBlock = new JPanel(new BorderLayout(0, 8));
        textBlock.setOpaque(false);
        textBlock.add(title, BorderLayout.NORTH);
        textBlock.add(subtitle, BorderLayout.CENTER);

        banner.add(textBlock, BorderLayout.CENTER);
        banner.add(new IllustrationPanel(Theme.HEADER_BACKGROUND, Theme.SECONDARY_HEADER), BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(2, 3, 16, 16));
        cards.setOpaque(false);
        cards.add(createCard("Authors", "Store author ID, full name and title.", AppIconFactory.createSectionIcon("authors", 32)));
        cards.add(createCard("Books", "Track title, subject, version and publishing year.", AppIconFactory.createSectionIcon("books", 32)));
        cards.add(createCard("Contents", "Manage PDF, PPT and audio resources.", AppIconFactory.createSectionIcon("library", 32)));
        cards.add(createCard("Viewers", "Register members using name and Gmail address.", AppIconFactory.createSectionIcon("viewers", 32)));
        cards.add(createCard("Memberships", "Monitor membership status and dates.", AppIconFactory.createSectionIcon("membership", 32)));
        cards.add(createCard("Interactions", "Review comments, likes, shares and views.", AppIconFactory.createSectionIcon("interactions", 32)));

        add(banner, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
    }

    private JPanel createCard(String heading, String text, Icon icon) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Theme.PANEL_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel(heading, icon, SwingConstants.LEFT);
        title.setFont(Theme.LABEL_FONT);
        title.setForeground(Theme.TEXT);
        title.setIconTextGap(10);

        JLabel body = new JLabel("<html><body style='width:220px'>" + text + "</body></html>");
        body.setFont(Theme.BODY_FONT);
        body.setForeground(Theme.SOFT_TEXT);

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }
}
