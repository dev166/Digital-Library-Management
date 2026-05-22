package library.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    public MainFrame() {
        setTitle("Digital Library System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1200, 760));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setIconImage(AppIconFactory.createAppImage(64));

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BACKGROUND);

        setJMenuBar(buildMenuBar());
        add(buildHeader(), BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        registerPanels();
        showPanel("dashboard");
    }

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem dashboardItem = new JMenuItem("Dashboard");
        dashboardItem.setIcon(AppIconFactory.createSectionIcon("library", 16));
        dashboardItem.addActionListener(e -> showPanel("dashboard"));

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setIcon(AppIconFactory.createSectionIcon("interactions", 16));
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(dashboardItem);
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        menuBar.add(createModuleMenu("Authors", "authors"));
        menuBar.add(createModuleMenu("Books", "books"));
        menuBar.add(createModuleMenu("Viewers", "viewers"));
        menuBar.add(createModuleMenu("Memberships", "memberships"));
        menuBar.add(createModuleMenu("Interactions", "interactions"));

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setIcon(AppIconFactory.createSectionIcon("library", 16));
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Digital Library Information Management System\nJava Swing GUI Prototype",
                "About",
                JOptionPane.INFORMATION_MESSAGE
        ));
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private JMenu createModuleMenu(String menuTitle, String cardName) {
        JMenu menu = new JMenu(menuTitle);
        String iconKey = "memberships".equals(cardName) ? "membership" : cardName;
        menu.setIcon(AppIconFactory.createSectionIcon(iconKey, 16));

        JMenuItem openItem = new JMenuItem("Open " + menuTitle);
        openItem.setIcon(AppIconFactory.createSectionIcon(iconKey, 16));
        openItem.addActionListener(e -> showPanel(cardName));

        menu.add(openItem);
        return menu;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER_BACKGROUND);
        header.setPreferredSize(new Dimension(1200, 64));

        JLabel title = new JLabel("  Digital Library Management", SwingConstants.LEFT);
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.HEADER_FOREGROUND);
        title.setIcon(AppIconFactory.createSectionIcon("library", 24));
        title.setIconTextGap(10);

        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.PANEL_BACKGROUND);
        footer.setPreferredSize(new Dimension(1200, 36));

        JLabel status = new JLabel("  Ready - GUI prototype mode");
        status.setFont(Theme.BODY_FONT);
        status.setForeground(Theme.SOFT_TEXT);
        footer.add(status, BorderLayout.WEST);
        return footer;
    }

    private void registerPanels() {
        contentPanel.add(new DashboardPanel(), "dashboard");
        contentPanel.add(new AuthorPanel(), "authors");
        contentPanel.add(new BookPanel(), "books");
        contentPanel.add(new ViewerManagementPanel(), "viewers");
        contentPanel.add(new MembershipPanel(), "memberships");
        contentPanel.add(new InteractionManagementPanel(), "interactions");
    }

    private void showPanel(String cardName) {
        cardLayout.show(contentPanel, cardName);
    }
}
