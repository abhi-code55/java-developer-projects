import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

class Student {
    private final String name;
    private final int rollNo;
    private final double[] marks; 
    private double total;
    private double percentage;
    private char grade;

    public Student(int rollNo, String name, double[] marks) {
        this.rollNo = rollNo;
        this.name = name;
        this.marks = marks;
        calculateResult();
    }

    private void calculateResult() {
        total = 0;
        for (double m : marks) {
            total += m;
        }
        percentage = (total / (marks.length * 100)) * 100;
        grade = computeGrade(percentage);
    }

    private char computeGrade(double pct) {
        if (pct >= 90) return 'A';
        if (pct >= 75) return 'B';
        if (pct >= 60) return 'C';
        if (pct >= 40) return 'D';
        return 'F';
    }

    public String getName() { return name; }
    public int getRollNo() { return rollNo; }
    public double getTotal() { return total; }
    public double getPercentage() { return percentage; }
    public char getGrade() { return grade; }
    public boolean isPass() { return grade != 'F'; }
}

public class Atssimulator {
    private final List<Student> students = new ArrayList<>();
    private final int numSubjects;

    // FIXED: Constructor name now matches the class name Atssimulator
    public Atssimulator(int numSubjects) {
        this.numSubjects = numSubjects;
    }

    public void addStudent(int rollNo, String name, double[] marks) {
        if (marks.length != numSubjects) {
            System.out.println("Error: " + name + " must have exactly " + numSubjects + " subject marks.");
            return;
        }
        students.add(new Student(rollNo, name, marks));
        System.out.println(name + " added successfully.");
    }

    public void printReport(boolean sortByPercentage) {
        System.out.println("\n=== Student Marks Report ===");
        if (students.isEmpty()) {
            System.out.println("No students in the system.");
            return;
        }

        Comparator<Student> comparator = sortByPercentage
                ? Comparator.comparing(Student::getPercentage).reversed()
                : Comparator.comparing(Student::getRollNo);

        System.out.printf("%-6s | %-15s | %-8s | %-10s | %-5s | %-6s\n",
                "Roll", "Name", "Total", "Percent", "Grade", "Result");
        System.out.println("---------------------------------------------------------------");

        students.stream().sorted(comparator).forEach(s ->
                System.out.printf("%-6d | %-15s | %-8.2f | %-10.2f | %-5c | %-6s\n",
                        s.getRollNo(), s.getName(), s.getTotal(), s.getPercentage(),
                        s.getGrade(), s.isPass() ? "PASS" : "FAIL"));
    }

    public void printClassSummary() {
        if (students.isEmpty()) return;
        double avgPercentage = students.stream().mapToDouble(Student::getPercentage).average().orElse(0);
        long passCount = students.stream().filter(Student::isPass).count();
        Student topper = students.stream().max(Comparator.comparing(Student::getPercentage)).orElse(null);

        System.out.println("\n=== Class Summary ===");
        System.out.printf("Average Percentage: %.2f%%\n", avgPercentage);
        System.out.println("Pass Count: " + passCount + " / " + students.size());
        if (topper != null) {
            System.out.printf("Topper: %s (Roll %d) with %.2f%%\n",
                    topper.getName(), topper.getRollNo(), topper.getPercentage());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int numSubjects = 3; 

        Atssimulator system = new Atssimulator(numSubjects);

        System.out.println("Enter details for 10 students (roll no, name, then " + numSubjects + " marks):");

        for (int i = 1; i <= 10; i++) {
            System.out.println("\n--- Student " + i + " ---");
            System.out.print("Roll No: ");
            int rollNo = Integer.parseInt(sc.nextLine().trim());

            System.out.print("Name: ");
            String name = sc.nextLine().trim();

            double[] marks = new double[numSubjects];
            for (int j = 0; j < numSubjects; j++) {
                System.out.print("Marks for Subject " + (j + 1) + " (out of 100): ");
                marks[j] = Double.parseDouble(sc.nextLine().trim());
            }

            system.addStudent(rollNo, name, marks);
        }

        system.printReport(false); 
        system.printReport(true);  
        system.printClassSummary();

        sc.close();
    }
}