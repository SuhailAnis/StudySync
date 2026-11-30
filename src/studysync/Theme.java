
package studysync;

import java.awt.*;
import javax.swing.*;

public class Theme {

    // Shared colours
    public static final Color PRIMARY = Color.decode("#142D43");
    public static final Color ACCENT = Color.decode("#168477");
    public static final Color BACKGROUND = Color.decode("#F1F5F9");
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = Color.decode("#142D43");
    public static final Color SECONDARY_TEXT = Color.decode("#64748B");
    public static final Color SELECTED = Color.decode("#24566A");

    // Shared fonts
    public static final Font TITLE_FONT =
            new Font("Segoe UI", Font.BOLD, 28);

    public static final Font HEADING_FONT =
            new Font("Segoe UI", Font.BOLD, 20);

    public static final Font BODY_FONT =
            new Font("Segoe UI", Font.PLAIN, 14);

    public static final Font BUTTON_FONT =
            new Font("Segoe UI", Font.BOLD, 14);

    // Shared button design
    public static JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(ACCENT);
        button.setForeground(WHITE);
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(
            new Dimension(160, 40)
        );

        return button;
    }
}

