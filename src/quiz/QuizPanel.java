package quiz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

/** Shows one question at a time. */
public class QuizPanel extends JPanel {
    private final QuizSession session;
    private final Runnable onFinish;
    private final Runnable onQuit;
    private JRadioButton[] choices;

    public QuizPanel(QuizSession session, Runnable onFinish, Runnable onQuit) {
        this.session = session;
        this.onFinish = onFinish;
        this.onQuit = onQuit;
        setLayout(new BorderLayout());
        showQuestion();
    }

    private void showQuestion() {
        removeAll();
        Question q = session.getCurrentQuestion();
        JPanel page = QuizModulePanel.page(session.getSubject() + " - Question "
                + session.getCurrentNumber() + " of " + session.getTotal());
        JPanel body = new JPanel(new GridLayout(0, 1, 5, 5));
        body.add(QuizModulePanel.textArea(q.getText()));
        String[] options = q.getOptions(); // polymorphism: 4 for MCQ, 2 for true/false
        choices = new JRadioButton[options.length];
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < options.length; i++) {
            choices[i] = new JRadioButton(options[i]);
            group.add(choices[i]);
            body.add(choices[i]);
        }
        page.add(body);
        JPanel buttons = new JPanel();
        buttons.add(QuizModulePanel.button("Quit", onQuit));
        boolean last = session.getCurrentNumber() == session.getTotal();
        buttons.add(QuizModulePanel.button(last ? "Submit" : "Next", this::next));
        page.add(buttons, BorderLayout.SOUTH);
        add(page);
        revalidate();
        repaint();
    }

    private void next() {
        int selected = -1;
        for (int i = 0; i < choices.length; i++) {
            if (choices[i].isSelected()) {
                selected = i;
            }
        }
        try {
            session.answerCurrent(selected);
        } catch (NoAnswerSelectedException e) {
            QuizModulePanel.error(this, e);
            return;
        }
        if (session.isFinished()) {
            onFinish.run();
        } else {
            showQuestion();
        }
    }
}
