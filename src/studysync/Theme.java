package studysync;

import java.awt.*;
import javax.swing.*;

public class Theme {

    // Shared Sage Green colours
    public static final Color PRIMARY = Color.decode("#263D35");
    public static final Color ACCENT = Color.decode("#42735B");
    public static final Color BACKGROUND = Color.decode("#F3F7F3");
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = Color.decode("#263D35");
    public static final Color SECONDARY_TEXT = Color.decode("#64786D");
    public static final Color SELECTED = Color.decode("#365746");

    // Additional theme colours
    public static final Color SAGE = Color.decode("#659A80");
    public static final Color LIGHT_SAGE = Color.decode("#DCE9DF");
    public static final Color BORDER = Color.decode("#D1DED5");
    public static final Color HOVER = Color.decode("#365F4B");

    // Status colours
    public static final Color SUCCESS = Color.decode("#42735B");
    public static final Color WARNING = Color.decode("#B7791F");
    public static final Color ERROR = Color.decode("#B91C1C");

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