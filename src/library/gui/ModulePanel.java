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
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class ModulePanel extends JPanel {
    public ModulePanel(String panelTitle, String[] labels, String[] columns) {
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(buildFormPanel(panelTitle, labels), BorderLayout.NORTH);
        add(buildTablePanel(columns), BorderLayout.CENTER);
    }

    private JPanel buildFormPanel(String panelTitle, String[] labels) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BACKGROUND);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.PANEL_BACKGROUND);
        formPanel.setBorder(createTitledBorder(panelTitle + " Form"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = (i % 2) * 2;
            gbc.gridy = i / 2;
            gbc.weightx = 0;

            JLabel label = new JLabel(labels[i] + ":");
            label.setFont(Theme.LABEL_FONT);
            label.setForeground(Theme.TEXT);
            formPanel.add(label, gbc);

            gbc.gridx++;
            gbc.weightx = 1.0;
            formPanel.add(createInputComponent(labels[i]), gbc);
        }

        gbc.gridx = 0;
        gbc.gridy = (labels.length + 1) / 2;
        gbc.gridwidth = 4;
        gbc.weightx = 1.0;
        formPanel.add(buildButtonBar(), gbc);

        wrapper.add(formPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private java.awt.Component createInputComponent(String label) {
        String key = label.toLowerCase();

        if (key.contains("type")) {
            JComboBox<String> comboBox = new JComboBox<>(new String[]{"Select Type", "PDF", "PPT", "AUDIO"});
            comboBox.setFont(Theme.BODY_FONT);
            return comboBox;
        }

        if (key.contains("status")) {
            JComboBox<String> comboBox = new JComboBox<>(new String[]{"Active", "Suspended", "Expired"});
            comboBox.setFont(Theme.BODY_FONT);
            return comboBox;
        }

        if (key.contains("message")) {
            JTextArea textArea = new JTextArea(3, 20);
            textArea.setFont(Theme.BODY_FONT);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));
            return scrollPane;
        }

        JTextField textField = new JTextField();
        textField.setFont(Theme.BODY_FONT);
        return textField;
    }

    private JPanel buildButtonBar() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        buttonPanel.setOpaque(false);

        buttonPanel.add(createButton("Add", Theme.ACCENT));
        buttonPanel.add(createButton("Update", new Color(2, 119, 189)));
        buttonPanel.add(createButton("Delete", Theme.WARNING));
        buttonPanel.add(createButton("Clear", new Color(97, 97, 97)));

        return buttonPanel;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(Theme.BUTTON_FONT);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private JPanel buildTablePanel(String[] columns) {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Theme.PANEL_BACKGROUND);
        tablePanel.setBorder(createTitledBorder("Records"));

        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(Theme.BODY_FONT);
        table.getTableHeader().setFont(Theme.LABEL_FONT);

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        return tablePanel;
    }

    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220)),
                title
        );
        border.setTitleFont(Theme.LABEL_FONT);
        border.setTitleColor(Theme.TEXT);
        return border;
    }
}
