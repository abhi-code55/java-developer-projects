import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

enum QuestionType {
    MCQ,
    TRUE_FALSE
}

class Question {
    private final int id;
    private final String text;
    private final QuestionType type;
    private final List<String> options;
    private final int correctAnswer;
    private final int marks;
    private final double negativeMarks;

    public Question(int id, String text, QuestionType type,
                    List<String> options, int correctAnswer,
                    int marks, double negativeMarks) {

        this.id = id;
        this.text = text;
        this.type = type;
        this.options = new ArrayList<>(options);
        this.correctAnswer = correctAnswer;
        this.marks = marks;
        this.negativeMarks = negativeMarks;
    }

    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public QuestionType getType() {
        return type;
    }

    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }

    public int getMarks() {
        return marks;
    }

    public double getNegativeMarks() {
        return negativeMarks;
    }
}

class Answer {
    private final int questionId;
    private final int selectedOption;
    private final LocalDateTime answeredAt;

    public Answer(int questionId, int selectedOption) {
        this.questionId = questionId;
        this.selectedOption = selectedOption;
        this.answeredAt = LocalDateTime.now();
    }

    public int getQuestionId() {
        return questionId;
    }

    public int getSelectedOption() {
        return selectedOption;
    }

    public LocalDateTime getAnsweredAt() {
        return answeredAt;
    }
}

class Student {
    private final String studentId;
    private final String name;
    private final String email;

    public Student(String studentId, String name, String email) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}

class Exam {
    private final String examId;
    private final String title;
    private final int durationMinutes;
    private final double passingPercentage;
    private final List<Question> questions;

    public Exam(String examId, String title,
                int durationMinutes, double passingPercentage) {

        this.examId = examId;
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.passingPercentage = passingPercentage;
        this.questions = new ArrayList<>();
    }

    public void addQuestion(Question question) {
        questions.add(question);
    }

    public String getExamId() {
        return examId;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public double getPassingPercentage() {
        return passingPercentage;
    }

    public List<Question> getQuestions() {
        return new ArrayList<>(questions);
    }

    public int getTotalMarks() {
        return questions.stream()
                .mapToInt(Question::getMarks)
                .sum();
    }
}

class ExamAttempt {
    private final Student student;
    private final Exam exam;
    private final Map<Integer, Answer> answers;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private double score;
    private int correctAnswers;
    private int wrongAnswers;
    private int unanswered;

    public ExamAttempt(Student student, Exam exam) {
        this.student = student;
        this.exam = exam;
        this.answers = new HashMap<>();
        this.score = 0;
        this.correctAnswers = 0;
        this.wrongAnswers = 0;
        this.unanswered = 0;
    }

    public void start() {
        startTime = LocalDateTime.now();
    }

    public void submitAnswer(Answer answer) {
        answers.put(answer.getQuestionId(), answer);
    }

    public void finish() {
        endTime = LocalDateTime.now();
        evaluate();
    }

    private void evaluate() {

        score = 0;
        correctAnswers = 0;
        wrongAnswers = 0;
        unanswered = 0;

        for (Question question : exam.getQuestions()) {

            Answer answer = answers.get(question.getId());

            if (answer == null || answer.getSelectedOption() == 0) {
                unanswered++;
                continue;
            }

            if (answer.getSelectedOption()
                    == question.getCorrectAnswer()) {

                correctAnswers++;
                score += question.getMarks();

            } else {

                wrongAnswers++;
                score -= question.getNegativeMarks();
            }
        }

        if (score < 0) {
            score = 0;
        }
    }

    public double getScore() {
        return score;
    }

    public double getPercentage() {

        if (exam.getTotalMarks() == 0) {
            return 0;
        }

        return (score / exam.getTotalMarks()) * 100;
    }

    public boolean isPassed() {
        return getPercentage() >= exam.getPassingPercentage();
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getWrongAnswers() {
        return wrongAnswers;
    }

    public int getUnanswered() {
        return unanswered;
    }

    public Student getStudent() {
        return student;
    }

    public Exam getExam() {
        return exam;
    }

    public long getTimeTakenSeconds() {

        if (startTime == null || endTime == null) {
            return 0;
        }

        return Duration.between(startTime, endTime).getSeconds();
    }

    public Map<Integer, Answer> getAnswers() {
        return new HashMap<>(answers);
    }
}

public class Onlineexaminationsystem {

    private final Scanner scanner;
    private final Map<String, Student> students;
    private final Map<String, Exam> exams;
    private final List<ExamAttempt> attempts;

    public Onlineexaminationsystem() {
        scanner = new Scanner(System.in);
        students = new HashMap<>();
        exams = new HashMap<>();
        attempts = new ArrayList<>();
    }

    // ================= STUDENT MANAGEMENT =================

    private void registerStudent() {

        System.out.println("\n===== STUDENT REGISTRATION =====");

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine().trim();

        if (students.containsKey(id)) {
            System.out.println("Student ID already exists.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();

        if (name.isEmpty() || email.isEmpty()) {
            System.out.println("Invalid student details.");
            return;
        }

        Student student = new Student(id, name, email);

        students.put(id, student);

        System.out.println("Student registered successfully.");
    }

    private void displayStudents() {

        System.out.println("\n===== REGISTERED STUDENTS =====");

        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }

        students.values()
                .stream()
                .sorted(Comparator.comparing(Student::getStudentId))
                .forEach(student -> {

                    System.out.println(
                            "ID: " + student.getStudentId()
                            + " | Name: " + student.getName()
                            + " | Email: " + student.getEmail()
                    );
                });
    }

    // ================= EXAM MANAGEMENT =================

    private void createExam() {

        System.out.println("\n===== CREATE EXAM =====");

        System.out.print("Enter Exam ID: ");
        String examId = scanner.nextLine().trim();

        if (exams.containsKey(examId)) {
            System.out.println("Exam ID already exists.");
            return;
        }

        System.out.print("Enter Exam Title: ");
        String title = scanner.nextLine().trim();

        int duration = readPositiveInteger(
                "Enter Duration (minutes): ");

        double passingPercentage =
                readDouble("Enter Passing Percentage: ", 1, 100);

        Exam exam = new Exam(
                examId,
                title,
                duration,
                passingPercentage
        );

        exams.put(examId, exam);

        System.out.println("Exam created successfully.");
    }

    private void addQuestion() {

        System.out.println("\n===== ADD QUESTION =====");

        if (exams.isEmpty()) {
            System.out.println("Create an exam first.");
            return;
        }

        System.out.print("Enter Exam ID: ");
        String examId = scanner.nextLine().trim();

        Exam exam = exams.get(examId);

        if (exam == null) {
            System.out.println("Exam not found.");
            return;
        }

        int questionId = exam.getQuestions().size() + 1;

        System.out.print("Enter Question: ");
        String text = scanner.nextLine().trim();

        System.out.println("\n1. MCQ");
        System.out.println("2. TRUE/FALSE");

        int typeChoice = readInteger(
                "Select Question Type: ", 1, 2);

        QuestionType type =
                typeChoice == 1
                        ? QuestionType.MCQ
                        : QuestionType.TRUE_FALSE;

        List<String> options = new ArrayList<>();

        if (type == QuestionType.MCQ) {

            System.out.println("\nEnter 4 options:");

            for (int i = 1; i <= 4; i++) {
                System.out.print("Option " + i + ": ");
                options.add(scanner.nextLine());
            }

        } else {

            options.add("True");
            options.add("False");
        }

        int correctAnswer = readInteger(
                "Enter Correct Option Number: ",
                1,
                options.size()
        );

        int marks = readPositiveInteger(
                "Enter Marks: ");

        double negativeMarks =
                readDouble(
                        "Enter Negative Marks: ",
                        0,
                        marks
                );

        Question question = new Question(
                questionId,
                text,
                type,
                options,
                correctAnswer,
                marks,
                negativeMarks
        );

        exam.addQuestion(question);

        System.out.println("Question added successfully.");
    }

    private void displayExams() {

        System.out.println("\n===== AVAILABLE EXAMS =====");

        if (exams.isEmpty()) {
            System.out.println("No exams available.");
            return;
        }

        exams.values()
                .stream()
                .sorted(Comparator.comparing(Exam::getExamId))
                .forEach(exam -> {

                    System.out.println(
                            "\nExam ID: " + exam.getExamId()
                            + "\nTitle: " + exam.getTitle()
                            + "\nDuration: "
                            + exam.getDurationMinutes()
                            + " minutes"
                            + "\nQuestions: "
                            + exam.getQuestions().size()
                            + "\nTotal Marks: "
                            + exam.getTotalMarks()
                            + "\nPassing: "
                            + exam.getPassingPercentage()
                            + "%"
                    );
                });
    }

    // ================= START EXAM =================

    private void startExam() {

        System.out.println("\n===== START EXAM =====");

        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }

        if (exams.isEmpty()) {
            System.out.println("No exams available.");
            return;
        }

        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine().trim();

        Student student = students.get(studentId);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.print("Enter Exam ID: ");
        String examId = scanner.nextLine().trim();

        Exam exam = exams.get(examId);

        if (exam == null) {
            System.out.println("Exam not found.");
            return;
        }

        List<Question> questions = exam.getQuestions();

        if (questions.isEmpty()) {
            System.out.println("This exam has no questions.");
            return;
        }

        ExamAttempt attempt =
                new ExamAttempt(student, exam);

        attempt.start();

        List<Question> shuffledQuestions =
                new ArrayList<>(questions);

        Collections.shuffle(shuffledQuestions);

        System.out.println("\n====================================");
        System.out.println("          ONLINE EXAM STARTED");
        System.out.println("====================================");

        System.out.println("Student: " + student.getName());
        System.out.println("Exam: " + exam.getTitle());
        System.out.println("Duration: "
                + exam.getDurationMinutes() + " minutes");

        System.out.println("\nType 0 to leave a question unanswered.");

        for (int i = 0; i < shuffledQuestions.size(); i++) {

            Question question = shuffledQuestions.get(i);

            System.out.println("\n------------------------------------");
            System.out.println(
                    "Question " + (i + 1)
                    + " [" + question.getMarks() + " Marks]"
            );

            System.out.println(question.getText());

            List<String> options =
                    question.getOptions();

            for (int j = 0; j < options.size(); j++) {
                System.out.println(
                        (j + 1) + ". " + options.get(j)
                );
            }

            int answer = readInteger(
                    "Your Answer: ",
                    0,
                    options.size()
            );

            Answer selectedAnswer =
                    new Answer(
                            question.getId(),
                            answer
                    );

            attempt.submitAnswer(selectedAnswer);
        }

        attempt.finish();

        attempts.add(attempt);

        displayResult(attempt);
    }

    // ================= RESULT =================

    private void displayResult(ExamAttempt attempt) {

        System.out.println("\n====================================");
        System.out.println("           EXAM RESULT");
        System.out.println("====================================");

        System.out.println(
                "Student: "
                + attempt.getStudent().getName()
        );

        System.out.println(
                "Exam: "
                + attempt.getExam().getTitle()
        );

        System.out.printf(
                "Score: %.2f / %d%n",
                attempt.getScore(),
                attempt.getExam().getTotalMarks()
        );

        System.out.printf(
                "Percentage: %.2f%%%n",
                attempt.getPercentage()
        );

        System.out.println(
                "Correct Answers: "
                + attempt.getCorrectAnswers()
        );

        System.out.println(
                "Wrong Answers: "
                + attempt.getWrongAnswers()
        );

        System.out.println(
                "Unanswered: "
                + attempt.getUnanswered()
        );

        System.out.println(
                "Time Taken: "
                + attempt.getTimeTakenSeconds()
                + " seconds"
        );

        System.out.println(
                "Result: "
                + (attempt.isPassed() ? "PASS" : "FAIL")
        );

        System.out.println("====================================");
    }

    // ================= LEADERBOARD =================

    private void displayLeaderboard() {

        System.out.println("\n====================================");
        System.out.println("             LEADERBOARD");
        System.out.println("====================================");

        if (attempts.isEmpty()) {
            System.out.println("No examination attempts found.");
            return;
        }

        attempts.stream()
                .sorted(
                        Comparator.comparingDouble(
                                ExamAttempt::getPercentage
                        ).reversed()
                )
                .forEach(attempt -> {

                    System.out.printf(
                            "%-15s %-20s %8.2f%%  %s%n",
                            attempt.getStudent().getStudentId(),
                            attempt.getStudent().getName(),
                            attempt.getPercentage(),
                            attempt.isPassed()
                                    ? "PASS"
                                    : "FAIL"
                    );
                });
    }

    // ================= DETAILED REPORT =================

    private void detailedReport() {

        System.out.println("\n===== DETAILED REPORT =====");

        if (attempts.isEmpty()) {
            System.out.println("No attempts available.");
            return;
        }

        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine().trim();

        List<ExamAttempt> studentAttempts =
                attempts.stream()
                        .filter(a ->
                                a.getStudent()
                                        .getStudentId()
                                        .equals(studentId))
                        .toList();

        if (studentAttempts.isEmpty()) {
            System.out.println("No attempts found.");
            return;
        }

        for (ExamAttempt attempt : studentAttempts) {

            displayResult(attempt);

            System.out.println("\nQuestion Analysis:");

            for (Question question :
                    attempt.getExam().getQuestions()) {

                Answer answer =
                        attempt.getAnswers()
                                .get(question.getId());

                System.out.println(
                        "\nQ" + question.getId()
                        + ". " + question.getText()
                );

                if (answer == null
                        || answer.getSelectedOption() == 0) {

                    System.out.println(
                            "Your Answer: Not Attempted"
                    );

                } else {

                    System.out.println(
                            "Your Answer: "
                            + answer.getSelectedOption()
                    );
                }

                System.out.println(
                        "Correct Answer: "
                        + question.getCorrectAnswer()
                );
            }
        }
    }

    // ================= INPUT VALIDATION =================

    private int readInteger(
            String message,
            int min,
            int max) {

        while (true) {

            try {

                System.out.print(message);

                int value =
                        Integer.parseInt(
                                scanner.nextLine().trim()
                        );

                if (value >= min && value <= max) {
                    return value;
                }

                System.out.println(
                        "Enter a value between "
                        + min + " and " + max
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }

    private int readPositiveInteger(
            String message) {

        return readInteger(
                message,
                1,
                Integer.MAX_VALUE
        );
    }

    private double readDouble(
            String message,
            double min,
            double max) {

        while (true) {

            try {

                System.out.print(message);

                double value =
                        Double.parseDouble(
                                scanner.nextLine().trim()
                        );

                if (value >= min && value <= max) {
                    return value;
                }

                System.out.println(
                        "Enter value between "
                        + min + " and " + max
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }

    // ================= MENU =================

    private void menu() {

        while (true) {

            System.out.println("\n");
            System.out.println("========================================");
            System.out.println("      ONLINE EXAMINATION SYSTEM");
            System.out.println("========================================");

            System.out.println("1. Register Student");
            System.out.println("2. View Students");
            System.out.println("3. Create Exam");
            System.out.println("4. Add Question");
            System.out.println("5. View Exams");
            System.out.println("6. Start Exam");
            System.out.println("7. Leaderboard");
            System.out.println("8. Detailed Student Report");
            System.out.println("9. Exit");

            int choice =
                    readInteger(
                            "Enter your choice: ",
                            1,
                            9
                    );

            switch (choice) {

                case 1:
                    registerStudent();
                    break;

                case 2:
                    displayStudents();
                    break;

                case 3:
                    createExam();
                    break;

                case 4:
                    addQuestion();
                    break;

                case 5:
                    displayExams();
                    break;

                case 6:
                    startExam();
                    break;

                case 7:
                    displayLeaderboard();
                    break;

                case 8:
                    detailedReport();
                    break;

                case 9:

                    System.out.println(
                            "\nThank you for using "
                            + "Online Examination System."
                    );

                    scanner.close();
                    return;
            }
        }
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        Onlineexaminationsystem system =
                new Onlineexaminationsystem();

        system.menu();
    }
}