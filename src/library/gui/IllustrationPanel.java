package library.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

public class IllustrationPanel extends JPanel {
    private final Color primary;
    private final Color secondary;

    public IllustrationPanel(Color primary, Color secondary) {
        this.primary = primary;
        this.secondary = secondary;
        setOpaque(false);
        setPreferredSize(new Dimension(300, 180));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        AppIconFactory.paintIllustration(g2, getWidth(), getHeight(), primary, secondary);
        g2.dispose();
    }
}
