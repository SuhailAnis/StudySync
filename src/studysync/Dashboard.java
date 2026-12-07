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

import analytics.PerformanceAnalyzer;
import analytics.AnalyticsPanel;
import analytics.AIAssistantPanel;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final Student student;
    private final AccountManager accountManager;

    private PlannerPanel plannerPanel;
    private QuizManager quizManager;
    private QuizModulePanel quizModulePanel;

    private PerformanceAnalyzer performanceAnalyzer;
    private AnalyticsPanel analyticsPanel;
    private AIAssistantPanel aiAssistantPanel;

    private final JButton[] navButtons = new JButton[6];
    private final String[] navPages = {"Dashboard", "Planner", "Interactive Learning", "Progress", "AI", "Profile"};
    private int navCount;
    private JProgressBar taskProgress;
    private JLabel progressText;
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

        // Sidebar

        JPanel sidebar = new JPanel(
                new BorderLayout(0, 20));

        sidebar.setBackground(Theme.PRIMARY);
        sidebar.setPreferredSize(new Dimension(230, 750));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 15, 20, 15));

        JLabel logo = new JLabel(
                "StudySync", SwingConstants.CENTER);

        logo.setFont(Theme.TITLE_FONT);
        logo.setForeground(Theme.WHITE);

        sidebar.add(logo, BorderLayout.NORTH);
        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        sidebar.add(navigation, BorderLayout.CENTER);

        // Member 2: Study Planner

        plannerPanel = new PlannerPanel(
                student.getStudentId());

        // Member 3: Interactive Learning

        try {

            quizManager = new QuizManager("data");

            quizModulePanel = new QuizModulePanel(
                    quizManager,
                    student.getStudentId());

        } catch (DataFileException |
                 QuestionBankFullException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load quiz module: "
                            + e.getMessage(),
                    "Quiz Error",
                    JOptionPane.ERROR_MESSAGE);

            quizManager = null;
        }

        // Member 1: Dashboard

        contentPanel.add(
                createHomePage(), "Dashboard");

        contentPanel.add(
                plannerPanel, "Planner");

        // Interactive Learning page

        if (quizModulePanel != null) {

            contentPanel.add(
                    quizModulePanel,
                    "Interactive Learning");

        } else {

            contentPanel.add(
                    createPage("Quiz Module Unavailable"),
                    "Interactive Learning");
        }

        // Member 4: Performance Analytics and AI

        if (quizManager != null) {

            performanceAnalyzer = new PerformanceAnalyzer(
                    student.getStudentId(),
                    plannerPanel.getManager(),
                    quizManager);

            analyticsPanel = new AnalyticsPanel(
                    performanceAnalyzer);

            aiAssistantPanel = new AIAssistantPanel(
                    performanceAnalyzer);

            contentPanel.add(
                    analyticsPanel, "Progress");

            contentPanel.add(
                    aiAssistantPanel, "AI");

        } else {

            contentPanel.add(
                    createPage("Performance Analytics Unavailable"),
                    "Progress");

            contentPanel.add(
                    createPage("AI Study Assistant Unavailable"),
                    "AI");
        }

        // Member 1: Student Profile

        contentPanel.add(
                new ProfilePanel(student, accountManager),
                "Profile");

        // Navigation buttons

        navigation.add(createNavButton(
                "Dashboard", "Dashboard"));

        navigation.add(createNavButton(
                "Study Planner", "Planner"));

        navigation.add(createNavButton(
                "Interactive Learning", "Interactive Learning"));

        navigation.add(createNavButton(
                "Progress", "Progress"));

        navigation.add(createNavButton(
                "AI Assistant", "AI"));

        navigation.add(createNavButton(
                "My Profile", "Profile"));

        // Logout button

        JButton logoutButton = Theme.createButton("Logout");

        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton, BorderLayout.SOUTH);

        // Add sidebar and content

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        refreshDashboard();

        navigate("Dashboard");
    }

    // Navigation buttons

    private JButton createNavButton(String text, String page) {
        JButton button = Theme.createButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 8));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setPreferredSize(new Dimension(200, 48));
        button.setIcon(new NavIcon(navCount));
        button.setIconTextGap(12);
        button.setBackground(Theme.PRIMARY);
        navButtons[navCount++] = button;
        button.addActionListener(e -> navigate(page));
        return button;
    }

    private void navigate(String page) {
        if ("Dashboard".equals(page)) refreshDashboard();
        else if ("Progress".equals(page) && analyticsPanel != null)
            analyticsPanel.refreshAnalytics();
        else if ("AI".equals(page) && aiAssistantPanel != null)
            aiAssistantPanel.refreshRecommendation();
        for (int i = 0; i < navCount; i++) {
            navButtons[i].setBackground(navPages[i].equals(page) ? Theme.ACCENT : Theme.PRIMARY);
        }
        cardLayout.show(contentPanel, page);
    }

    private static class NavIcon implements Icon {
        private final int type;
        NavIcon(int type) { this.type = type; }
        public int getIconWidth() { return 18; }
        public int getIconHeight() { return 18; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create();
            p.translate(x,y);
            p.setColor(Color.WHITE);
            p.setStroke(new BasicStroke(1.5f));
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            switch(type) {
                case 0: for(int i=0;i<2;i++) for(int j=0;j<2;j++) p.drawRect(1+i*9,1+j*9,6,6); break;
                case 1: p.drawRoundRect(1,3,15,13,3,3); p.drawLine(1,7,16,7); p.drawLine(5,1,5,5); p.drawLine(12,1,12,5); break;
                case 2: p.drawRect(1,3,7,12); p.drawRect(8,3,8,12); break;
                case 3: p.drawRect(2,10,3,6); p.drawRect(7,6,3,10); p.drawRect(12,1,3,15); break;
                case 4: p.drawLine(9,1,9,17); p.drawLine(1,9,17,9); p.drawLine(4,4,14,14); p.drawLine(14,4,4,14); break;
                default: p.drawOval(6,1,6,6); p.drawRoundRect(2,10,14,7,5,5);
            }
            p.dispose();
        }
    }

    // Refresh dashboard statistics

    public void refreshDashboard() {

        welcomeLabel.setText(
                "Welcome, " + student.getName() + "!");

        StudyPlannerManager pm = plannerPanel.getManager();

        pendingLabel.setText(
                String.valueOf(pm.getPendingCount()));

        subjectsLabel.setText(
                String.valueOf(pm.getSubjectCount()));

        completedLabel.setText(
                String.valueOf(pm.getCompletedCount()));

        int total = pm.getTaskCount();
        int percent = total == 0 ? 0 : (int)Math.round(100.0 * pm.getCompletedCount() / total);
        taskProgress.setValue(percent);
        progressText.setText(pm.getCompletedCount() + " of " + total + " tasks completed  |  " + percent + "%");
        updateQuizAverage();
    }

    // Calculate student's quiz average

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
                String.format("%.1f%%", average));
    }

    // Current student information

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
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            LoginPage loginPage =
                    new LoginPage(accountManager);

            loginPage.setVisible(true);

            dispose();
        }
    }

    // Fallback page

    private JPanel createPage(String title) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Theme.BACKGROUND);

        JLabel label = new JLabel(
                title, SwingConstants.CENTER);

        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.TEXT);

        JLabel message = new JLabel(
                "This module could not be loaded.",
                SwingConstants.CENTER);

        message.setFont(Theme.BODY_FONT);
        message.setForeground(Theme.SECONDARY_TEXT);

        JPanel placeholder = new JPanel(
                new GridLayout(2, 1, 0, 10));

        placeholder.setOpaque(false);
        placeholder.add(label);
        placeholder.add(message);

        JPanel center = new JPanel(new GridBagLayout());

        center.setOpaque(false);
        center.add(placeholder);

        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // Dashboard home page

    private JPanel createHomePage() {

        JPanel home = new JPanel(
                new BorderLayout(20, 20));

        home.setBackground(Theme.BACKGROUND);

        home.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 30, 30));

        JPanel header = new JPanel(
                new GridLayout(3, 1, 0, 5));

        header.setOpaque(false);

        welcomeLabel = new JLabel(
                "Welcome, " + student.getName() + "!");

        welcomeLabel.setFont(Theme.TITLE_FONT);
        welcomeLabel.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Plan smarter. Learn better. Achieve more.");

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        JLabel studentIdLabel = new JLabel(
                "Student ID: " + student.getStudentId());

        studentIdLabel.setFont(Theme.BODY_FONT);
        studentIdLabel.setForeground(Theme.SECONDARY_TEXT);

        header.add(welcomeLabel);
        header.add(subtitle);
        header.add(studentIdLabel);

        // Dashboard statistics

        JPanel cards = new JPanel(
                new GridLayout(2, 2, 14, 14));

        cards.setOpaque(false);

        pendingLabel = new JLabel("0");
        subjectsLabel = new JLabel("0");
        completedLabel = new JLabel("0");
        quizAverageLabel = new JLabel("N/A");

        cards.add(createCard(
                "Pending Tasks", pendingLabel));

        cards.add(createCard(
                "Subjects", subjectsLabel));

        cards.add(createCard(
                "Quiz Average", quizAverageLabel));

        cards.add(createCard(
                "Completed Tasks", completedLabel));

        home.add(header, BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(cards, BorderLayout.CENTER);
        JPanel lower = new JPanel(new GridLayout(2, 1, 0, 12));
        lower.setOpaque(false);
        JPanel progress = new RoundedPanel();
        progress.setLayout(new GridLayout(3, 1, 0, 5));
        progress.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel progressTitle = new JLabel("Study progress");
        progressTitle.setFont(Theme.HEADING_FONT);
        progressTitle.setForeground(Theme.TEXT);
        progressText = new JLabel();
        progressText.setFont(Theme.BODY_FONT);
        progressText.setForeground(Theme.SECONDARY_TEXT);
        taskProgress = new JProgressBar(0, 100);
        taskProgress.setForeground(Theme.ACCENT);
        taskProgress.setBackground(Theme.LIGHT_SAGE);
        taskProgress.setBorderPainted(false);
        progress.add(progressTitle);
        progress.add(progressText);
        progress.add(taskProgress);
        lower.add(progress);
        JPanel quick = new JPanel(new BorderLayout(0, 8));
        quick.setOpaque(false);
        JLabel quickTitle = new JLabel("Quick actions");
        quickTitle.setFont(Theme.HEADING_FONT);
        quickTitle.setForeground(Theme.TEXT);
        quick.add(quickTitle, BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        JButton addTask = Theme.createButton("Open study planner");
        addTask.addActionListener(e -> navigate("Planner"));
        JButton startQuiz = Theme.createButton("Open interactive learning");
        startQuiz.addActionListener(e -> navigate("Interactive Learning"));
        actions.add(addTask);
        actions.add(startQuiz);
        quick.add(actions, BorderLayout.CENTER);
        lower.add(quick);
        body.add(lower, BorderLayout.SOUTH);
        home.add(body, BorderLayout.CENTER);

        return home;
    }

    // Dashboard information cards

    private JPanel createCard(String title, JLabel valueLabel) {

        JPanel card = new RoundedPanel();
        card.setLayout(new GridLayout(2, 1, 0, 4));

        card.setBackground(Theme.WHITE);

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        14, 20, 14, 20));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(Theme.HEADING_FONT);
        titleLabel.setForeground(Theme.SECONDARY_TEXT);

        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(Theme.ACCENT);

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }
    private static class RoundedPanel extends JPanel {
        RoundedPanel() { setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(Theme.WHITE);
            p.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
            p.setColor(Theme.BORDER);
            p.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
            p.dispose();
            super.paintComponent(g);
        }
    }
}
