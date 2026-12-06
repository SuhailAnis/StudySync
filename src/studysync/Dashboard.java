package studysync;

import javax.swing.*;
import java.awt.*;
import analytics.AnalyticsPanel;
import analytics.AIAssistantPanel;

public class Dashboard extends JFrame {

    private final CardLayout layout = new CardLayout();
    private final JPanel pages = new JPanel(layout);

    public Dashboard() {
        setTitle("StudySync - Student Learning Platform");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new GridLayout(10, 1, 0, 8));
        sidebar.setBackground(Theme.PRIMARY);
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel logo = new JLabel("StudySync", SwingConstants.CENTER);
        logo.setFont(Theme.TITLE_FONT);
        logo.setForeground(Theme.WHITE);
        sidebar.add(logo);

        pages.add(homePage(), "Dashboard");
        pages.add(page("Study Planner"), "Planner");
        pages.add(page("Quizzes"), "Quizzes");
        pages.add(page("Flashcards"), "Flashcards");

        // Temporary ID matching the sample results.
        pages.add(new AnalyticsPanel("ST0001"), "Progress");
        pages.add(new AIAssistantPanel("ST0001"), "AI");

        pages.add(page("My Profile"), "Profile");

        sidebar.add(button("Dashboard", "Dashboard"));
        sidebar.add(button("Study Planner", "Planner"));
        sidebar.add(button("Quizzes", "Quizzes"));
        sidebar.add(button("Flashcards", "Flashcards"));
        sidebar.add(button("Progress", "Progress"));
        sidebar.add(button("AI Assistant", "AI"));
        sidebar.add(button("My Profile", "Profile"));

        JButton exit = Theme.createButton("Exit");
        exit.addActionListener(e -> dispose());
        sidebar.add(exit);

        add(sidebar, BorderLayout.WEST);
        add(pages, BorderLayout.CENTER);
        layout.show(pages, "Dashboard");
    }

    private JButton button(String text, String page) {
        JButton b = Theme.createButton(text);
        b.setBackground(Theme.SELECTED);
        b.addActionListener(e -> layout.show(pages, page));
        return b;
    }

    private JPanel page(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);

        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.TEXT);
        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

    private JPanel homePage() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Welcome to StudySync!");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Plan smarter. Learn better. Achieve more.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setOpaque(false);
        cards.add(card("Study Tasks", "0 Pending"));
        cards.add(card("Subjects", "0 Subjects"));
        cards.add(card("Quiz Average", "N/A"));
        cards.add(card("Completed Tasks", "0 Completed"));

        panel.add(header, BorderLayout.NORTH);
        panel.add(cards, BorderLayout.CENTER);
        return panel;
    }

    private JPanel card(String title, String value) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(Theme.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel t = new JLabel(title);
        t.setFont(Theme.HEADING_FONT);
        t.setForeground(Theme.SECONDARY_TEXT);

        JLabel v = new JLabel(value);
        v.setFont(Theme.TITLE_FONT);
        v.setForeground(Theme.ACCENT);

        panel.add(t);
        panel.add(v);
        return panel;
    }
}
