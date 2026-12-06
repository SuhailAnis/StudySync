package studysync;

import javax.swing.*;
import java.awt.*;
import analytics.AnalyticsPanel;

public class Dashboard extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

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

        contentPanel.setBackground(Theme.BACKGROUND);
        contentPanel.add(createHomePage(), "Dashboard");
        contentPanel.add(createPage("Study Planner"), "Planner");
        contentPanel.add(createPage("Quizzes"), "Quizzes");
        contentPanel.add(createPage("Flashcards"), "Flashcards");

        // Temporary test ID matching the sample results file.
        contentPanel.add(new AnalyticsPanel("ST0001"), "Progress");

        contentPanel.add(createPage("AI Study Assistant"), "AI");
        contentPanel.add(createPage("My Profile"), "Profile");

        sidebar.add(createNavButton("Dashboard", "Dashboard"));
        sidebar.add(createNavButton("Study Planner", "Planner"));
        sidebar.add(createNavButton("Quizzes", "Quizzes"));
        sidebar.add(createNavButton("Flashcards", "Flashcards"));
        sidebar.add(createNavButton("Progress", "Progress"));
        sidebar.add(createNavButton("AI Assistant", "AI"));
        sidebar.add(createNavButton("My Profile", "Profile"));

        JButton exit = Theme.createButton("Exit");
        exit.addActionListener(e -> dispose());
        sidebar.add(exit);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "Dashboard");
    }

    private JButton createNavButton(String text, String page) {
        JButton button = Theme.createButton(text);
        button.setBackground(Theme.SELECTED);
        button.addActionListener(e -> cardLayout.show(contentPanel, page));
        return button;
    }

    private JPanel createPage(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);

        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.TEXT);
        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHomePage() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Welcome to StudySync!");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel("Plan smarter. Learn better. Achieve more.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setOpaque(false);
        cards.add(createCard("Study Tasks", "0 Pending"));
        cards.add(createCard("Subjects", "0 Subjects"));
        cards.add(createCard("Quiz Average", "N/A"));
        cards.add(createCard("Completed Tasks", "0 Completed"));

        panel.add(header, BorderLayout.NORTH);
        panel.add(cards, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCard(String title, String value) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.HEADING_FONT);
        titleLabel.setForeground(Theme.SECONDARY_TEXT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(Theme.ACCENT);

        card.add(titleLabel);
        card.add(valueLabel);
        return card;
    }
}
