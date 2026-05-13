import java.util.ArrayList;
import java.util.List;
import java.io.PrintWriter;
import java.time.LocalDate;

/**
 * Represents a single exam question and its evaluation.
 */
class Question {
    private final int number;
    private final double maxPoints;
    private final double receivedPoints;
    private final String graderComment;
    private final String topic;

    public Question(int number, double maxPoints, double receivedPoints, String comment, String topic) {
        this.number = number;
        this.maxPoints = maxPoints;
        this.receivedPoints = receivedPoints;
        this.graderComment = comment;
        this.topic = topic;
    }

    /**
     * Calculates the success rate for the question.
     */
    public double getSuccessPercentage() {
        return (receivedPoints / maxPoints) * 100;
    }

    /**
     * Maps grader comments to formal appeal arguments.
     */
    public String getAppealArgument() {
        String comment = graderComment.toLowerCase();
        
        if (comment.contains("לא ברור") || comment.contains("פירוט")) {
            return "The grader's comment indicates difficulty in understanding the solution steps. I would like to clarify that the presented solution follows the principles taught in class.";
        } 
        
        if (comment.contains("טעות") && getSuccessPercentage() > 50) {
            return "The point deduction seems disproportionate to a specific calculation error, considering the overall process is correct.";
        } 
        
        if (comment.length() < 5) {
            return "Points were deducted without detailed justification in the exam notebook. I request clarification on the nature of the error.";
        }
        
        return "I request a re-evaluation of the score for this question in accordance with the official grading rubric.";
    }

    // Standard Getters
    public int getNumber() { return number; }
    public double getReceivedPoints() { return receivedPoints; }
    public double getMaxPoints() { return maxPoints; }
    public String getGraderComment() { return graderComment; }
    public String getTopic() { return topic; }
}

/**
 * Manages exam statistics and student performance data.
 */
class ExamData {
    private final String courseName;
    private final List<Question> questions = new ArrayList<>();
    private final double classAverage;
    private final double classStdDev;

    public ExamData(String courseName, double avg, double stdDev) {
        this.courseName = courseName;
        this.classAverage = avg;
        this.classStdDev = stdDev;
    }

    public void addQuestion(Question q) {
        questions.add(q);
    }

    public double getTotalGrade() {
        return questions.stream().mapToDouble(Question::getReceivedPoints).sum();
    }

    /**
     * Calculates the Z-Score to determine relative standing.
     */
    public double getZScore() {
        if (classStdDev == 0) return 0;
        return (getTotalGrade() - classAverage) / classStdDev;
    }

    /**
     * Approximates the student's percentile based on the Z-Score.
     */
    public int getPercentile() {
        double z = getZScore();
        if (z < -2) return 2;
        if (z < -1) return 16;
        if (z < 0) return 30;
        if (z < 1) return 84;
        if (z < 2) return 97;
        return 99;
    }

    public List<Question> getQuestions() { return questions; }
    public String getCourseName() { return courseName; }
}

/**
 * Core engine for generating professional appeal documents.
 */
class AdvancedAppealSystem {
    
    /**
     * Generates a structured appeal letter and saves it to the local Desktop.
     */
    public void generateProfessionalAppeal(ExamData exam, String studentName) {
        StringBuilder sb = new StringBuilder();
        double grade = exam.getTotalGrade();
        
        // Document Header
        sb.append("To: Academic Staff - Course: ").append(exam.getCourseName()).append("\n");
        sb.append("From: ").append(studentName).append("\n");
        sb.append("Date: ").append(LocalDate.now()).append("\n");
        sb.append("Subject: Formal Appeal Regarding Exam Score\n\n");

        sb.append("To whom it may concern,\n\n");
        sb.append(String.format("After reviewing my exam (Score: %.1f), I would like to request a re-evaluation.\n", grade));
        
        // Statistical Justification
        int percentile = exam.getPercentile();
        if (percentile > 80) {
            sb.append(String.format("Based on the class distribution, my score is in the %dth percentile (Z-Score: %.2f).\n", 
                      percentile, exam.getZScore()));
            sb.append("This level of mastery suggests that any errors were isolated and do not reflect a lack of fundamental knowledge.\n");
        }

        sb.append("\nDetailed Appeal Points:\n\n");

        // Logic for filtering questions that need an appeal
        for (Question q : exam.getQuestions()) {
            if (q.getSuccessPercentage() < 85) { 
                sb.append(String.format("Question %d (%s):\n", q.getNumber(), q.getTopic()));
                sb.append(String.format("- Grader's Comment: \"%s\"\n", q.getGraderComment()));
                sb.append("- Argument: ").append(q.getAppealArgument()).append("\n\n");
            }
        }

        sb.append("Sincerely,\n").append(studentName);

        exportToDesktop(sb.toString(), exam.getCourseName());
    }

    private void exportToDesktop(String content, String course) {
        String userHome = System.getProperty("user.home");
        String fileName = userHome + "/Desktop/Appeal_" + course.replace(" ", "_") + ".txt";
        
        try (PrintWriter writer = new PrintWriter(fileName)) {
            writer.println(content);
            System.out.println("Processing complete. Document preview:\n");
            System.out.println(content);
            System.out.println("\n[Success] Appeal letter saved to: " + fileName);
        } catch (Exception e) {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }
}

/**
 * Main application runner.
 */
public class Main {
    public static void main(String[] args) {
        // Sample scenario: Data Structures and Statistics exam
        ExamData data = new ExamData("Computer Science Foundations", 74.0, 12.5);

        data.addQuestion(new Question(1, 20, 19, "Correct", "Complexity"));
        data.addQuestion(new Question(2, 40, 28, "Missing detail in proof", "Trees"));
        data.addQuestion(new Question(3, 40, 39, "Good", "Graph Theory"));

        AdvancedAppealSystem system = new AdvancedAppealSystem();
        system.generateProfessionalAppeal(data, "Efrat");
    }
}