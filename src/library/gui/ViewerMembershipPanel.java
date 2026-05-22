package library.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import library.database.LibraryRepository;
import library.model.Membership;
import library.model.Viewer;

public class ViewerMembershipPanel extends JPanel {
    private final JLabel membershipIdValue;
    private final JLabel statusValue;
    private final JLabel expiryValue;
    private final JLabel nameValue;
    private final JLabel emailValue;
    private final JLabel startDateValue;
    private final JLabel benefitsValue;

    public ViewerMembershipPanel() {
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel summary = new JPanel(new GridLayout(1, 3, 16, 16));
        summary.setOpaque(false);
        membershipIdValue = new JLabel();
        statusValue = new JLabel();
        expiryValue = new JLabel();
        summary.add(createInfoCard("Membership ID", membershipIdValue));
        summary.add(createInfoCard("Status", statusValue));
        summary.add(createInfoCard("Expiry Date", expiryValue));

        JPanel details = new JPanel(new GridLayout(4, 1, 10, 10));
        details.setBackground(Theme.PANEL_BACKGROUND);
        details.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        nameValue = new JLabel();
        emailValue = new JLabel();
        startDateValue = new JLabel();
        benefitsValue = new JLabel();
        details.add(createLine("Member Name", nameValue));
        details.add(createLine("Gmail Address", emailValue));
        details.add(createLine("Start Date", startDateValue));
        details.add(createLine("Benefits", benefitsValue));

        add(summary, BorderLayout.NORTH);
        add(details, BorderLayout.CENTER);

        LibraryRepository.getInstance().addChangeListener(this::refreshMembership);
        refreshMembership();
    }

    private JPanel createInfoCard(String titleText, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Theme.PANEL_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel(titleText);
        title.setFont(Theme.LABEL_FONT);
        title.setForeground(new Color(90, 98, 104));

        value.setFont(Theme.TITLE_FONT);
        value.setForeground(new Color(46, 125, 50));

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel createLine(String labelText, JLabel value) {
        JPanel line = new JPanel(new BorderLayout());
        line.setOpaque(false);

        JLabel label = new JLabel(labelText + ": ");
        label.setFont(Theme.LABEL_FONT);
        label.setForeground(Theme.TEXT);

        value.setFont(Theme.BODY_FONT);
        value.setForeground(new Color(90, 98, 104));

        line.add(label, BorderLayout.WEST);
        line.add(value, BorderLayout.CENTER);
        return line;
    }

    private void refreshMembership() {
        LibraryRepository repository = LibraryRepository.getInstance();
        Viewer viewer = repository.getCurrentViewer();
        Membership currentMembership = null;

        for (Membership membership : repository.getMemberships()) {
            if (viewer != null && membership.getViewer() != null
                    && membership.getViewer().getViewerId() == viewer.getViewerId()) {
                currentMembership = membership;
                break;
            }
        }

        if (viewer == null || currentMembership == null) {
            membershipIdValue.setText("-");
            statusValue.setText("No Membership");
            expiryValue.setText("-");
            nameValue.setText("-");
            emailValue.setText("-");
            startDateValue.setText("-");
            benefitsValue.setText("Membership information is not available");
            return;
        }

        membershipIdValue.setText(String.valueOf(currentMembership.getMembershipId()));
        statusValue.setText(currentMembership.getStatus());
        expiryValue.setText(currentMembership.getEndDate());
        nameValue.setText(viewer.getFullName());
        emailValue.setText(viewer.getGmailAddress());
        startDateValue.setText(currentMembership.getStartDate());
        benefitsValue.setText("Access to PDF, PPT, audio and community interactions");
    }
}
