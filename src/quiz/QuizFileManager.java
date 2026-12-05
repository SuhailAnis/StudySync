package quiz;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/** Reads and writes the three text files. */
public class QuizFileManager {
    private final File folder;

    public QuizFileManager(String folderPath) {
        folder = new File(folderPath);
    }

    /** Returns the lines of a file; a missing file gives an empty array. */
    public String[] readLines(String fileName, int maxLines)
            throws DataFileException, QuestionBankFullException {
        File file = new File(folder, fileName);
        if (!file.exists()) {
            return new String[0];
        }
        String[] buffer = new String[maxLines];
        int count = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (count >= maxLines) {
                    throw new QuestionBankFullException(fileName + " has more than "
                            + maxLines + " records.");
                }
                buffer[count++] = line;
            }
        } catch (IOException e) {
            throw new DataFileException("Could not read " + fileName + ": " + e.getMessage());
        }
        String[] lines = new String[count];
        System.arraycopy(buffer, 0, lines, 0, count);
        return lines;
    }

    /** Replaces the file with the first count lines. */
    public void writeLines(String fileName, String[] lines, int count) throws DataFileException {
        if (!folder.exists() && !folder.mkdirs()) {
            throw new DataFileException("Could not create folder " + folder);
        }
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(new File(folder, fileName)), StandardCharsets.UTF_8))) {
            for (int i = 0; i < count; i++) {
                writer.println(lines[i]);
            }
            if (writer.checkError()) {
                throw new DataFileException("Could not write " + fileName);
            }
        } catch (IOException e) {
            throw new DataFileException("Could not write " + fileName + ": " + e.getMessage());
        }
    }

    public Question parseQuestion(String line) throws DataFileException {
        String[] p = line.split("\\|", -1);
        try {
            if (p[0].equals("MCQ") && p.length == 10) {
                String[] options = {p[4], p[5], p[6], p[7]};
                return new MCQQuestion(Integer.parseInt(p[1]), p[2], p[3], options,
                        Integer.parseInt(p[8]), p[9]);
            }
            if (p[0].equals("TF") && p.length == 6
                    && (p[4].equals("true") || p[4].equals("false"))) {
                return new TrueFalseQuestion(Integer.parseInt(p[1]), p[2], p[3],
                        Boolean.parseBoolean(p[4]), p[5]);
            }
        } catch (NumberFormatException | InvalidQuestionException e) {
            throw new DataFileException("Bad line in questions.txt: " + line);
        }
        throw new DataFileException("Bad line in questions.txt: " + line);
    }

    public Flashcard parseFlashcard(String line) throws DataFileException {
        String[] p = line.split("\\|", -1);
        try {
            if (p.length == 3) {
                return new Flashcard(p[0], p[1], p[2]);
            }
        } catch (InvalidQuestionException e) {
            throw new DataFileException("Bad line in flashcards.txt: " + line);
        }
        throw new DataFileException("Bad line in flashcards.txt: " + line);
    }

    public QuizResult parseResult(String line) throws DataFileException {
        String[] p = line.split("\\|", -1);
        try {
            if (p.length == 5) {
                return new QuizResult(p[0], p[1], Integer.parseInt(p[2]),
                        Integer.parseInt(p[3]), p[4]);
            }
        } catch (NumberFormatException e) {
            throw new DataFileException("Bad line in results.txt: " + line);
        }
        throw new DataFileException("Bad line in results.txt: " + line);
    }
}
