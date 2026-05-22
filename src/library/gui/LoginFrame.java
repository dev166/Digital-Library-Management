package library.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import library.database.LibraryRepository;
import library.model.Admin;
import library.model.Viewer;

public class LoginFrame extends JFrame {

    private final LibraryRepository repo = LibraryRepository.getInstance();

    private CardLayout cardLayout;
    private JPanel cardPanel;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField gmailField;

    private String currentRole = "Admin";

    public LoginFrame() {
        setTitle("Digital Library System – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 430);
        setLocationRelativeTo(null);
        setResizable(false);
        setIconImage(AppIconFactory.createAppImage(64));
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER_BACKGROUND);
        header.setPreferredSize(new Dimension(460, 64));

        JLabel title = new JLabel("  Digital Library System", SwingConstants.LEFT);
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.HEADER_FOREGROUND);
        title.setIcon(AppIconFactory.createSectionIcon("library", 24));
        title.setIconTextGap(10);

        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setBackground(Theme.BACKGROUND);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(28, 52, 28, 52));

        JLabel signInLabel = new JLabel("Sign In");
        signInLabel.setFont(Theme.TITLE_FONT.deriveFont(20f));
        signInLabel.setForeground(Theme.TEXT);
        signInLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel rolePanel = buildRolePanel();
        rolePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(Theme.BACKGROUND);
        cardPanel.add(buildAdminFields(), "Admin");
        cardPanel.add(buildViewerFields(), "Viewer");
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.setMaximumSize(new Dimension(360, 120));

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(Theme.BUTTON_FONT);
        loginBtn.setBackground(Theme.ACCENT);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setOpaque(true);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setPreferredSize(new Dimension(180, 38));
        loginBtn.setMaximumSize(new Dimension(180, 38));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(loginBtn);

        center.add(signInLabel);
        center.add(Box.createVerticalStrut(20));
        center.add(rolePanel);
        center.add(Box.createVerticalStrut(20));
        center.add(cardPanel);
        center.add(Box.createVerticalStrut(28));
        center.add(loginBtn);

        return center;
    }

    private JPanel buildRolePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BACKGROUND);

        JToggleButton adminBtn = new JToggleButton("Admin");
        JToggleButton viewerBtn = new JToggleButton("Viewer");
        ButtonGroup group = new ButtonGroup();
        group.add(adminBtn);
        group.add(viewerBtn);
        adminBtn.setSelected(true);

        styleToggle(adminBtn);
        styleToggle(viewerBtn);

        adminBtn.addActionListener(e -> {
            currentRole = "Admin";
            cardLayout.show(cardPanel, "Admin");
        });
        viewerBtn.addActionListener(e -> {
            currentRole = "Viewer";
            cardLayout.show(cardPanel, "Viewer");
        });

        panel.add(adminBtn);
        panel.add(viewerBtn);
        return panel;
    }

    private JPanel buildAdminFields() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel = new JLabel("Username");
        AppIconFactory.styleLabel(usernameLabel);
        usernameField = new JTextField(18);
        AppIconFactory.styleTextField(usernameField);

        JLabel passwordLabel = new JLabel("Password");
        AppIconFactory.styleLabel(passwordLabel);
        passwordField = new JPasswordField(18);
        AppIconFactory.styleTextField(passwordField);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        panel.add(usernameLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        panel.add(passwordLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(passwordField, gbc);

        return panel;
    }

    private JPanel buildViewerFields() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel gmailLabel = new JLabel("Gmail Address");
        AppIconFactory.styleLabel(gmailLabel);
        gmailField = new JTextField(18);
        AppIconFactory.styleTextField(gmailField);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        panel.add(gmailLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(gmailField, gbc);

        return panel;
    }

    private void styleToggle(JToggleButton btn) {
        btn.setFont(Theme.BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 34));
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.PANEL_BACKGROUND);
        footer.setPreferredSize(new Dimension(460, 36));

        JLabel hint = new JLabel("  Admin: admin / admin123   |   Viewer: use your Gmail address");
        hint.setFont(Theme.BODY_FONT);
        hint.setForeground(Theme.SOFT_TEXT);
        footer.add(hint, BorderLayout.WEST);
        return footer;
    }

    private void attemptLogin() {
        if ("Admin".equals(currentRole)) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            Admin admin = repo.authenticateAdmin(username, password);
            if (admin != null) {
                dispose();
                SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        } else {
            String gmail = gmailField.getText().trim();
            Viewer viewer = repo.findViewerByGmail(gmail);
            if (viewer != null) {
                repo.setCurrentViewerId(viewer.getViewerId());
                dispose();
                SwingUtilities.invokeLater(() -> new ViewerFrame().setVisible(true));
            } else {
                JOptionPane.showMessageDialog(this,
                        "No viewer account found for that Gmail address.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
