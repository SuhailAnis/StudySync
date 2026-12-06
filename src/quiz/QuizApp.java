package quiz;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Runs the quiz module on its own, for development and testing. */
public class QuizApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                QuizManager manager = new QuizManager("data");
                JFrame frame = new JFrame("Quiz Module");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                // "STUDENT01" is a placeholder until login (Member 1) supplies the real ID.
                frame.add(new QuizModulePanel(manager, "STUDENT01"));
                frame.setSize(750, 520);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            } catch (DataFileException | QuestionBankFullException e) {
                QuizModulePanel.error(null, e);
            }
        });
    }
}
