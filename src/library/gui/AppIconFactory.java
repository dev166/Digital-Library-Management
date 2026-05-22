package library.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.Icon;
import javax.swing.ImageIcon;

public final class AppIconFactory {
    private AppIconFactory() {
    }

    public static BufferedImage createAppImage(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphics.setPaint(new GradientPaint(0, 0, Theme.HEADER_BACKGROUND, size, size, Theme.ACCENT));
        graphics.fillRoundRect(0, 0, size, size, size / 4, size / 4);

        graphics.setColor(Color.WHITE);
        graphics.setStroke(new BasicStroke(Math.max(2f, size / 20f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int bookX = size / 4;
        int bookY = size / 5;
        int bookWidth = size / 2;
        int bookHeight = (int) (size * 0.55);
        graphics.draw(new RoundRectangle2D.Double(bookX, bookY, bookWidth, bookHeight, size / 10.0, size / 10.0));
        graphics.drawLine(size / 2, bookY + size / 12, size / 2, bookY + bookHeight - size / 12);
        graphics.drawLine(bookX + size / 12, bookY + size / 6, size / 2 - size / 18, bookY + size / 6);
        graphics.drawLine(size / 2 + size / 18, bookY + size / 6, bookX + bookWidth - size / 12, bookY + size / 6);
        graphics.dispose();
        return image;
    }

    public static Icon createSectionIcon(String key, int size) {
        return new ImageIcon(createSectionImage(key, size));
    }

    private static BufferedImage createSectionImage(String key, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color base = colorForKey(key);
        g.setPaint(new GradientPaint(0, 0, base.brighter(), size, size, base.darker()));
        g.fillOval(0, 0, size - 1, size - 1);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(Math.max(2f, size / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (key) {
            case "authors":
            case "viewers":
                g.drawOval(size / 3, size / 5, size / 3, size / 3);
                g.drawArc(size / 4, size / 2, size / 2, size / 3, 0, 180);
                break;
            case "books":
                g.drawRoundRect(size / 4, size / 5, size / 2, size * 3 / 5, size / 10, size / 10);
                g.drawLine(size / 2, size / 5 + 2, size / 2, size * 4 / 5 - 2);
                break;
            case "membership":
                g.drawRoundRect(size / 5, size / 4, size * 3 / 5, size / 2, size / 10, size / 10);
                g.drawLine(size / 3, size / 2, size / 2 - 2, size * 2 / 3);
                g.drawLine(size / 2 - 2, size * 2 / 3, size * 3 / 4, size / 3);
                break;
            case "interactions":
                g.drawRoundRect(size / 5, size / 4, size * 3 / 5, size / 2, size / 10, size / 10);
                g.drawLine(size / 3, size * 3 / 4, size / 2, size * 2 / 3);
                break;
            case "library":
                g.drawRoundRect(size / 4, size / 5, size / 2, size * 3 / 5, size / 10, size / 10);
                g.drawLine(size / 4, size * 4 / 5, size * 3 / 4, size * 4 / 5);
                break;
            default:
                g.drawLine(size / 4, size / 2, size * 3 / 4, size / 2);
                g.drawLine(size / 2, size / 4, size / 2, size * 3 / 4);
                break;
        }

        g.dispose();
        return image;
    }

    public static void paintIllustration(Graphics2D g, int width, int height, Color primary, Color secondary) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, primary, width, height, secondary));
        g.fillRoundRect(0, 0, width, height, 32, 32);

        g.setColor(new Color(255, 255, 255, 45));
        g.fillOval(width - 180, 20, 140, 140);
        g.fillOval(width - 280, 80, 160, 160);

        g.setColor(new Color(255, 255, 255, 210));
        g.fillRoundRect(width - 250, height / 2 - 40, 54, 110, 18, 18);
        g.fillRoundRect(width - 186, height / 2 - 58, 54, 128, 18, 18);
        g.fillRoundRect(width - 122, height / 2 - 24, 54, 94, 18, 18);
    }

    public static void styleButton(javax.swing.JButton button, Color color, Icon icon) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(Theme.BUTTON_FONT);
        button.setIcon(icon);
        button.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }

    public static void styleTextField(javax.swing.JTextField field) {
        field.setFont(Theme.BODY_FONT);
        field.setForeground(Theme.TEXT);
        field.setBackground(Color.WHITE);
        field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(Theme.BORDER_COLOR),
                javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    public static void styleCombo(javax.swing.JComboBox<?> comboBox) {
        comboBox.setFont(Theme.BODY_FONT);
        comboBox.setForeground(Theme.TEXT);
        comboBox.setBackground(Color.WHITE);
    }

    public static void styleTable(javax.swing.JTable table) {
        table.setFont(Theme.BODY_FONT);
        table.setForeground(Theme.TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(Theme.TABLE_SELECTION);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(Theme.BORDER_COLOR);
        table.getTableHeader().setFont(Theme.LABEL_FONT);
        table.getTableHeader().setBackground(Theme.TABLE_HEADER);
        table.getTableHeader().setForeground(Theme.HEADER_FOREGROUND);
    }

    public static void styleLabel(javax.swing.JLabel label) {
        label.setFont(Theme.LABEL_FONT);
        label.setForeground(Theme.TEXT);
    }

    public static Icon createBookCover(String title, String category, String type, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color base = colorForBookType(type);
        g.setPaint(new GradientPaint(0, 0, base.brighter(), width, height, base.darker()));
        g.fillRoundRect(0, 0, width, height, 28, 28);

        g.setColor(new Color(255, 255, 255, 40));
        g.fillOval(width - 95, 12, 78, 78);
        g.fillOval(width - 145, 58, 92, 92);

        g.setColor(Color.WHITE);
        g.setFont(Theme.LABEL_FONT.deriveFont(15f));
        drawWrappedText(g, title, 18, 34, width - 36, 20, 3);

        g.setFont(Theme.BODY_FONT.deriveFont(12f));
        g.setColor(new Color(245, 248, 250));
        drawWrappedText(g, category, 18, height - 58, width - 36, 16, 2);

        g.setColor(new Color(255, 255, 255, 220));
        g.fillRoundRect(18, height - 34, 56, 18, 10, 10);
        g.setColor(base.darker());
        g.setFont(Theme.BODY_FONT.deriveFont(11f));
        g.drawString(type, 30, height - 21);

        g.dispose();
        return new ImageIcon(image);
    }

    public static javax.swing.JLabel rendererLabel(String text, boolean selected, Component list) {
        javax.swing.JLabel label = new javax.swing.JLabel(text);
        label.setOpaque(true);
        label.setFont(Theme.BODY_FONT);
        label.setBackground(selected ? Theme.TABLE_SELECTION : Color.WHITE);
        label.setForeground(selected ? Color.WHITE : Theme.TEXT);
        return label;
    }

    private static Color colorForKey(String key) {
        switch (key) {
            case "authors":
                return new Color(25, 118, 210);
            case "books":
                return new Color(0, 121, 107);
            case "viewers":
                return new Color(123, 31, 162);
            case "membership":
                return new Color(251, 140, 0);
            case "interactions":
                return new Color(216, 27, 96);
            case "library":
                return new Color(46, 125, 50);
            default:
                return Theme.HEADER_BACKGROUND;
        }
    }

    private static Color colorForBookType(String type) {
        switch (type) {
            case "AUDIO":
                return new Color(123, 31, 162);
            case "PPT":
                return new Color(230, 81, 0);
            default:
                return new Color(21, 101, 192);
        }
    }

    private static void drawWrappedText(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight, int maxLines) {
        FontMetrics metrics = g.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineCount = 0;
        int drawY = y;

        for (String word : words) {
            String testLine = line.length() == 0 ? word : line + " " + word;
            if (metrics.stringWidth(testLine) > maxWidth && line.length() > 0) {
                g.drawString(line.toString(), x, drawY);
                line = new StringBuilder(word);
                drawY += lineHeight;
                lineCount++;
                if (lineCount >= maxLines - 1) {
                    break;
                }
            } else {
                line = new StringBuilder(testLine);
            }
        }

        String output = line.toString();
        if (lineCount >= maxLines - 1 && metrics.stringWidth(output) > maxWidth - 18) {
            while (output.length() > 3 && metrics.stringWidth(output + "...") > maxWidth) {
                output = output.substring(0, output.length() - 1);
            }
            output += "...";
        }
        g.drawString(output, x, drawY);
    }
}
