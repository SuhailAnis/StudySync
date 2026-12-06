package studysync;

import account.Student;
import account.AccountManager;
import account.ProfilePanel;
import account.LoginPage;
import planner.PlannerPanel;
import planner.StudyPlannerManager;

import quiz.QuizManager;
import quiz.QuizModulePanel;
import quiz.QuizResult;
import quiz.DataFileException;
import quiz.QuestionBankFullException;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private final Student student;
    private final AccountManager accountManager;

    private PlannerPanel plannerPanel;
    private QuizManager quizManager;
    private QuizModulePanel quizModulePanel;

    private JLabel welcomeLabel;
    private JLabel pendingLabel;
    private JLabel subjectsLabel;
    private JLabel completedLabel;
    private JLabel quizAverageLabel;

    public Dashboard(Student student,
                     AccountManager accountManager) {

        this.student = student;
        this.accountManager = accountManager;

        setTitle("StudySync - Student Learning Platform");
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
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

        // Connect planner to the logged-in student
        plannerPanel = new PlannerPanel(student.getStudentId());

        // Connect quiz module to the logged-in student
        try {

            quizManager = new QuizManager("data");

            quizModulePanel = new QuizModulePanel(
                quizManager,
                student.getStudentId()
            );

        } catch (DataFileException | QuestionBankFullException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not load quiz module: " + e.getMessage(),
                "Quiz Error",
                JOptionPane.ERROR_MESSAGE
            );

            quizManager = null;
        }

        // Add application pages
        contentPanel.add(createHomePage(), "Dashboard");
        contentPanel.add(plannerPanel, "Planner");

        // Quiz and flashcard module
        if (quizModulePanel != null) {
            
            contentPanel.add(quizModulePanel, "Interactive Learning");
        } else {

            contentPanel.add(
                createPage("Quiz Module Unavailable"),
                "Interactive Learning"
            );
        }

        // Member 4 modules
        contentPanel.add(
            createPage("Performance Analytics"),
            "Progress"
        );

        contentPanel.add(
            createPage("AI Study Assistant"),
            "AI"
        );

        contentPanel.add(
            new ProfilePanel(student, accountManager),
            "Profile"
        );

        // Navigation buttons
        sidebar.add(createNavButton("Dashboard", "Dashboard"));
        sidebar.add(createNavButton("Study Planner", "Planner"));
        sidebar.add(createNavButton("Interactive Learning", "Interactive Learning"));
        sidebar.add(createNavButton("Progress", "Progress"));
        sidebar.add(createNavButton("AI Assistant", "AI"));
        sidebar.add(createNavButton("My Profile", "Profile"));

        // Logout button
        JButton logoutButton = Theme.createButton("Logout");
        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        refreshDashboard();
        cardLayout.show(contentPanel, "Dashboard");
    }

    // Create navigation buttons
    private JButton createNavButton(String text, String page) {

    JButton button = Theme.createButton(text);
    button.setBackground(Theme.SELECTED);

    button.addActionListener(e -> {

        if ("Dashboard".equals(page)) {
            refreshDashboard();
        }

        cardLayout.show(contentPanel, page);
    });

    return button;
}
    

    // Refresh dashboard statistics
    public void refreshDashboard() {

        welcomeLabel.setText(
            "Welcome, " + student.getName() + "!"
        );

        StudyPlannerManager pm = plannerPanel.getManager();

        pendingLabel.setText(
            pm.getPendingCount() + " Pending"
        );

        subjectsLabel.setText(
            pm.getSubjectCount() + " Subjects"
        );

        completedLabel.setText(
            pm.getCompletedCount() + " Completed"
        );

        // Update quiz average
        updateQuizAverage();
    }

    // Calculate the logged-in student's quiz average
    private void updateQuizAverage() {

        if (quizManager == null) {

            quizAverageLabel.setText("Unavailable");
            return;
        }

        QuizResult[] results =
            quizManager.getResults(student.getStudentId());

        if (results.length == 0) {

            quizAverageLabel.setText("N/A");
            return;
        }

        double totalPercentage = 0;

        for (QuizResult result : results) {

            totalPercentage += result.getPercentage();
        }

        double average = totalPercentage / results.length;

        quizAverageLabel.setText(
            String.format("%.1f%%", average)
        );
    }

    public Student getCurrentStudent() {

        return student;
    }

    public String getCurrentStudentId() {

        return student.getStudentId();
    }

    // Logout functionality
    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            LoginPage loginPage =
                new LoginPage(accountManager);

            loginPage.setVisible(true);
            dispose();
        }
    }

    // Temporary pages for unfinished modules
    private JPanel createPage(String title) {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);

        JLabel label = new JLabel(
            title, SwingConstants.CENTER
        );

        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.TEXT);

        JLabel message = new JLabel(
            "Module under development",
            SwingConstants.CENTER
        );

        message.setFont(Theme.BODY_FONT);
        message.setForeground(Theme.SECONDARY_TEXT);

        JPanel placeholder = new JPanel(
            new GridLayout(2, 1, 0, 10)
        );

        placeholder.setOpaque(false);
        placeholder.add(label);
        placeholder.add(message);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(placeholder);

        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // Create main dashboard page
    private JPanel createHomePage() {

        JPanel home = new JPanel(
            new BorderLayout(20, 20)
        );

        home.setBackground(Theme.BACKGROUND);

        home.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JPanel header = new JPanel(
            new GridLayout(3, 1, 0, 5)
        );

        header.setOpaque(false);

        welcomeLabel = new JLabel(
            "Welcome, " + student.getName() + "!"
        );

        welcomeLabel.setFont(Theme.TITLE_FONT);
        welcomeLabel.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Plan smarter. Learn better. Achieve more."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        JLabel studentIdLabel = new JLabel(
            "Student ID: " + student.getStudentId()
        );

        studentIdLabel.setFont(Theme.BODY_FONT);
        studentIdLabel.setForeground(Theme.SECONDARY_TEXT);

        header.add(welcomeLabel);
        header.add(subtitle);
        header.add(studentIdLabel);

        // Dashboard statistics
        JPanel cards = new JPanel(
            new GridLayout(2, 2, 20, 20)
        );

        cards.setOpaque(false);

        pendingLabel = new JLabel("0 Pending");
        subjectsLabel = new JLabel("0 Subjects");
        completedLabel = new JLabel("0 Completed");
        quizAverageLabel = new JLabel("N/A");

        cards.add(createCard("Study Tasks", pendingLabel));
        cards.add(createCard("Subjects", subjectsLabel));
        cards.add(createCard("Quiz Average", quizAverageLabel));
        cards.add(createCard("Completed Tasks", completedLabel));

        home.add(header, BorderLayout.NORTH);
        home.add(cards, BorderLayout.CENTER);

        return home;
    }

    // Create dashboard information cards
    private JPanel createCard(String title, JLabel valueLabel) {

        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Theme.WHITE);

        card.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.HEADING_FONT);
        titleLabel.setForeground(Theme.SECONDARY_TEXT);

        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(Theme.ACCENT);

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }
}