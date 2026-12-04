
package studysync;

import planner.PlannerPanel;
import planner.StudyPlannerManager;
import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private PlannerPanel plannerPanel;

    public Dashboard() {

        setTitle("StudySync - Student Learning Platform");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Navigation sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.PRIMARY);
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setLayout(new GridLayout(10, 1, 0, 8));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        );

        JLabel logo = new JLabel("StudySync");
        logo.setFont(Theme.TITLE_FONT);
        logo.setForeground(Theme.WHITE);
        logo.setHorizontalAlignment(SwingConstants.CENTER);

        sidebar.add(logo);

        // Main content area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        plannerPanel = new PlannerPanel();

        // Add application pages
        contentPanel.add(createHomePage(), "Dashboard");
        contentPanel.add(plannerPanel, "Planner");
        contentPanel.add(createPage("Quizzes"), "Quizzes");
        contentPanel.add(createPage("Flashcards"), "Flashcards");
        contentPanel.add(createPage("Performance Analytics"), "Progress");
        contentPanel.add(createPage("AI Study Assistant"), "AI");
        contentPanel.add(createPage("My Profile"), "Profile");

        // Navigation buttons
        sidebar.add(createNavButton("Dashboard", "Dashboard"));
        sidebar.add(createNavButton("Study Planner", "Planner"));
        sidebar.add(createNavButton("Quizzes", "Quizzes"));
        sidebar.add(createNavButton("Flashcards", "Flashcards"));
        sidebar.add(createNavButton("Progress", "Progress"));
        sidebar.add(createNavButton("AI Assistant", "AI"));
        sidebar.add(createNavButton("My Profile", "Profile"));

        // Exit button
        JButton exitButton = Theme.createButton("Exit");

        exitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?",
                "Exit StudySync",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        sidebar.add(exitButton);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "Dashboard");
    }

    // Create navigation buttons
    private JButton createNavButton(String text, String page) {

        JButton button = Theme.createButton(text);

        button.setBackground(Theme.SELECTED);

        button.addActionListener(e -> {
            if ("Dashboard".equals(page)) {
                contentPanel.add(createHomePage(), "Dashboard");
            }
            cardLayout.show(contentPanel, page);
        });

        return button;
    }

    // Create temporary module pages
    private JPanel createPage(String title) {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);

        JLabel label = new JLabel(
            title,
            SwingConstants.CENTER
        );

        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.TEXT);

        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

    // Create main dashboard page
    private JPanel createHomePage() {

        JPanel home = new JPanel(new BorderLayout(20, 20));

        home.setBackground(Theme.BACKGROUND);
        home.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);

        JLabel welcome = new JLabel("Welcome to StudySync!");
        welcome.setFont(Theme.TITLE_FONT);
        welcome.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Plan smarter. Learn better. Achieve more."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(welcome);
        header.add(subtitle);

        // Dashboard cards synced with StudyPlannerManager
        StudyPlannerManager pm = plannerPanel.getManager();
        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setOpaque(false);

        cards.add(createCard("Study Tasks", pm.getPendingCount() + " Pending"));
        cards.add(createCard("Subjects", pm.getSubjectCount() + " Subjects"));
        cards.add(createCard("Quiz Average", "N/A"));
        cards.add(createCard("Completed Tasks", pm.getCompletedCount() + " Completed"));

        home.add(header, BorderLayout.NORTH);
        home.add(cards, BorderLayout.CENTER);

        return home;
    }

    // Create dashboard information cards
    private JPanel createCard(String title, String value) {

        JPanel card = new JPanel(new GridLayout(2, 1));

        card.setBackground(Theme.WHITE);
        card.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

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