package analytics;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;

public class AIAssistantPanel extends JPanel {
    private final PerformanceAnalyzer analyzer;
    private final StudyRecommendation recommendation = new StudyRecommendation();
    private final JLabel average = new JLabel(), target = new JLabel(), duration = new JLabel(), priority = new JLabel();
    private final JLabel goalText = new JLabel(), checklistText = new JLabel();
    private final JProgressBar goal = new JProgressBar(0, 100), completion = new JProgressBar(0, 3);
    private final JTextArea insight = new JTextArea();
    private final JPanel conversation = new JPanel();
    private final JCheckBox[] activities = new JCheckBox[3];
    private final JTextField question = new JTextField();
    private String[] currentPlan;
    private JScrollPane chatScroll;
    private final Color soft = new Color(216, 231, 222);
    private final Color outline = new Color(207, 221, 212);

    public AIAssistantPanel(PerformanceAnalyzer analyzer) {
        this.analyzer = analyzer;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        JPanel page = vertical();
        page.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));
        page.add(label("AI Study Coach", Theme.TITLE_FONT, Theme.TEXT));
        page.add(label("Your personalised learning companion", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        gap(page, 18);
        JPanel hero = card(Theme.PRIMARY);
        hero.add(label("YOUR PERSONAL STUDY INSIGHT", Theme.BUTTON_FONT, soft));
        gap(hero, 10);
        insight.setFont(Theme.BODY_FONT);
        insight.setForeground(Theme.WHITE);
        insight.setOpaque(false);
        insight.setEditable(false);
        insight.setLineWrap(true);
        insight.setWrapStyleWord(true);
        insight.setRows(3);
        hero.add(insight);
        page.add(hero);
        gap(page, 14);
        JPanel metrics = new JPanel(new GridLayout(2, 2, 12, 12));
        metrics.setOpaque(false);
        metrics.add(metric("Current quiz average", average));
        metrics.add(metric("Next score target", target));
        metrics.add(metric("Recommended study time", duration));
        metrics.add(metric("Study priority", priority));
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        page.add(metrics);
        gap(page, 14);
        JPanel goals = card(Theme.WHITE);
        goals.add(label("Your learning goal", Theme.HEADING_FONT, Theme.TEXT));
        gap(goals, 8);
        goals.add(goalText);
        gap(goals, 8);
        styleProgress(goal);
        goals.add(goal);
        page.add(goals);
        gap(page, 14);
        JPanel plan = card(Theme.WHITE);
        plan.add(label("Today's personalised study plan", Theme.HEADING_FONT, Theme.TEXT));
        gap(plan, 10);
        for (int i = 0; i < activities.length; i++) {
            activities[i] = new JCheckBox();
            activities[i].setOpaque(false);
            activities[i].setFont(Theme.BODY_FONT);
            activities[i].setForeground(Theme.TEXT);
            activities[i].addActionListener(e -> updateChecklist());
            plan.add(activities[i]);
            gap(plan, 8);
        }
        plan.add(checklistText);
        gap(plan, 6);
        styleProgress(completion);
        plan.add(completion);
        page.add(plan);
        gap(page, 14);
        JPanel chat = card(Theme.WHITE);
        chat.add(label("Ask your AI Coach", Theme.HEADING_FONT, Theme.TEXT));
        gap(chat, 6);
        chat.add(label("Rule-based guidance using your study data", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        gap(chat, 12);
        conversation.setLayout(new BoxLayout(conversation, BoxLayout.Y_AXIS));
        conversation.setBackground(Theme.WHITE);
        chatScroll = new JScrollPane(conversation);
        chatScroll.setBorder(BorderFactory.createLineBorder(outline));
        chatScroll.setPreferredSize(new Dimension(500, 240));
        chatScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        chatScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        chat.add(chatScroll);
        addMessage("Study Coach", "Hello! Ask me about your study plan, quiz scores, tasks or learning progress.", false);
        gap(chat, 10);
        JPanel suggestions = new JPanel(new GridLayout(2, 2, 8, 8));
        suggestions.setOpaque(false);
        String[] prompts = {"What should I study today?", "How can I improve my grades?", "Which tasks should I prioritise?", "Analyse my performance"};
        for (String prompt : prompts) {
            JButton b = Theme.createButton(prompt);
            b.setBackground(soft);
            b.setForeground(Theme.TEXT);
            b.addActionListener(e -> ask(prompt));
            suggestions.add(b);
        }
        chat.add(suggestions);
        gap(chat, 10);
        JPanel input = new JPanel(new BorderLayout(8, 0));
        input.setOpaque(false);
        question.setFont(Theme.BODY_FONT);
        question.addActionListener(e -> submitQuestion());
        JButton send = Theme.createButton("Send");
        send.addActionListener(e -> submitQuestion());
        input.add(question, BorderLayout.CENTER);
        input.add(send, BorderLayout.EAST);
        chat.add(input);
        page.add(chat);
        gap(page, 14);
        JButton refresh = Theme.createButton("Refresh Study Plan");
        refresh.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        refresh.addActionListener(e -> refreshRecommendation());
        page.add(refresh);
        gap(page, 8);
        page.add(label("Checklist progress is kept while this coach is open.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
        refreshRecommendation();
    }

    private JPanel vertical() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }
    private JPanel card(Color color) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
    private JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font); l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
    private JPanel metric(String title, JLabel value) {
        JPanel p = card(Theme.WHITE);
        p.add(label(title, Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        gap(p, 8);
        value.setFont(Theme.TITLE_FONT);
        value.setForeground(Theme.ACCENT);
        p.add(value);
        return p;
    }
    private void gap(JPanel p, int n) { p.add(Box.createVerticalStrut(n)); }
    private void styleProgress(JProgressBar bar) {
        bar.setForeground(Theme.ACCENT);
        bar.setBackground(soft);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 12));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
    }
    private void updateChecklist() {
        int count = 0;
        for (JCheckBox activity : activities) if (activity != null && activity.isSelected()) count++;
        checklistText.setText(count + " of 3 activities completed");
        completion.setValue(count);
    }
    private void submitQuestion() {
        String text = question.getText().trim();
        if (!text.isEmpty()) { ask(text); question.setText(""); }
    }
    private void ask(String text) {
        addMessage("You", text, true);
        addMessage("Study Coach", recommendation.answerQuestion(text, analyzer), false);
    }
    private void addMessage(String sender, String text, boolean user) {
        JPanel bubble = new JPanel(new BorderLayout(0, 5));
        bubble.setBackground(user ? Theme.BACKGROUND : soft);
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        bubble.add(label(sender, Theme.BUTTON_FONT, Theme.ACCENT), BorderLayout.NORTH);
        JTextArea message = new JTextArea(text);
        message.setFont(Theme.BODY_FONT);
        message.setForeground(Theme.TEXT);
        message.setOpaque(false);
        message.setEditable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setColumns(35);
        bubble.add(message, BorderLayout.CENTER);
        bubble.setAlignmentX(Component.LEFT_ALIGNMENT);
        conversation.add(bubble);
        gap(conversation, 8);
        conversation.revalidate();
        conversation.repaint();
        SwingUtilities.invokeLater(() -> chatScroll.getVerticalScrollBar().setValue(chatScroll.getVerticalScrollBar().getMaximum()));
    }
    public void refreshRecommendation() {
        boolean hasQuiz = analyzer.getQuizCount() > 0;
        double score = analyzer.getAverageQuizScore();
        int nextTarget = recommendation.getTargetScore(analyzer);
        average.setText(hasQuiz ? String.format("%.1f%%", score) : "N/A");
        target.setText(nextTarget + "%");
        duration.setText(recommendation.getStudyMinutes(analyzer) + " min");
        priority.setText(recommendation.getPriority(analyzer));
        insight.setText(recommendation.generateRecommendation(analyzer));
        goal.setValue(hasQuiz ? (int)Math.round(Math.min(100, score * 100 / nextTarget)) : 0);
        goalText.setText(hasQuiz ? String.format("%.1f percentage points to target (%d%%)", Math.max(0, nextTarget-score), nextTarget) : "Complete your first quiz to track your goal.");
        String[] newPlan = recommendation.generateStudyPlan(analyzer);
        if (!java.util.Arrays.equals(currentPlan, newPlan)) {
            for (int i = 0; i < activities.length; i++) {
                activities[i].setText(newPlan[i]);
                activities[i].setSelected(false);
            }
            currentPlan = newPlan;
        }
        updateChecklist();
        revalidate(); repaint();
    }
}
