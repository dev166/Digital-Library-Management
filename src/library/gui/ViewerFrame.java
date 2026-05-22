package library.gui;

import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import library.database.LibraryRepository;
import library.model.Viewer;

public class ViewerFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JComboBox<Viewer> viewerSelector;
    private final LibraryRepository repository;

    public ViewerFrame() {
        repository = LibraryRepository.getInstance();
        setTitle("Digital Library - Viewer Portal");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(new Dimension(1150, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setIconImage(AppIconFactory.createAppImage(64));

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BACKGROUND);
        viewerSelector = new JComboBox<>();

        setJMenuBar(buildMenuBar());
        add(buildHeader(), BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        registerPanels();
        showPanel("dashboard");
        repository.addChangeListener(this::refreshViewerSelector);
        refreshViewerSelector();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu homeMenu = new JMenu("Home");
        homeMenu.setIcon(AppIconFactory.createSectionIcon("library", 16));
        JMenuItem dashboardItem = new JMenuItem("Dashboard");
        dashboardItem.setIcon(AppIconFactory.createSectionIcon("library", 16));
        dashboardItem.addActionListener(e -> showPanel("dashboard"));
        homeMenu.add(dashboardItem);

        JMenu libraryMenu = new JMenu("Library");
        libraryMenu.setIcon(AppIconFactory.createSectionIcon("books", 16));
        JMenuItem browseItem = new JMenuItem("Browse Books");
        browseItem.setIcon(AppIconFactory.createSectionIcon("books", 16));
        browseItem.addActionListener(e -> showPanel("library"));
        libraryMenu.add(browseItem);

        JMenu activityMenu = new JMenu("My Activity");
        activityMenu.setIcon(AppIconFactory.createSectionIcon("interactions", 16));
        JMenuItem interactionItem = new JMenuItem("Comments, Likes, Shares");
        interactionItem.setIcon(AppIconFactory.createSectionIcon("interactions", 16));
        interactionItem.addActionListener(e -> showPanel("interactions"));
        activityMenu.add(interactionItem);

        JMenu membershipMenu = new JMenu("Membership");
        membershipMenu.setIcon(AppIconFactory.createSectionIcon("membership", 16));
        JMenuItem memberItem = new JMenuItem("View Membership");
        memberItem.setIcon(AppIconFactory.createSectionIcon("membership", 16));
        memberItem.addActionListener(e -> showPanel("membership"));
        membershipMenu.add(memberItem);

        menuBar.add(homeMenu);
        menuBar.add(libraryMenu);
        menuBar.add(activityMenu);
        menuBar.add(membershipMenu);

        return menuBar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(46, 125, 50));
        header.setPreferredSize(new Dimension(1150, 64));

        JLabel title = new JLabel("  Viewer Portal", SwingConstants.LEFT);
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.HEADER_FOREGROUND);
        title.setIcon(AppIconFactory.createSectionIcon("viewers", 24));
        title.setIconTextGap(10);

        viewerSelector.addActionListener(e -> {
            Viewer viewer = (Viewer) viewerSelector.getSelectedItem();
            if (viewer != null) {
                repository.setCurrentViewerId(viewer.getViewerId());
            }
        });
        viewerSelector.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                new JLabel(value == null ? "" : value.getFullName()));

        header.add(title, BorderLayout.CENTER);
        header.add(viewerSelector, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.PANEL_BACKGROUND);
        footer.setPreferredSize(new Dimension(1150, 36));

        JLabel status = new JLabel("  Ready - viewer prototype mode");
        status.setFont(Theme.BODY_FONT);
        status.setForeground(Theme.SOFT_TEXT);
        footer.add(status, BorderLayout.WEST);
        return footer;
    }

    private void registerPanels() {
        contentPanel.add(new ViewerDashboardPanel(), "dashboard");
        contentPanel.add(new ViewerLibraryPanel(), "library");
        contentPanel.add(new ViewerInteractionPanel(), "interactions");
        contentPanel.add(new ViewerMembershipPanel(), "membership");
    }

    private void showPanel(String cardName) {
        cardLayout.show(contentPanel, cardName);
    }

    private void refreshViewerSelector() {
        Viewer selected = repository.getCurrentViewer();
        viewerSelector.removeAllItems();
        for (Viewer viewer : repository.getViewers()) {
            viewerSelector.addItem(viewer);
        }
        if (selected != null) {
            viewerSelector.setSelectedItem(selected);
        }
    }
}
