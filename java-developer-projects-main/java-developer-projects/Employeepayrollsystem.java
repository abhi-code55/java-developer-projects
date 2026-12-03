import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Employee {

    private final int empId;
    private final String name;
    private final String designation;
    private final double basicSalary;
    private final double allowances;
    private final double deductions;

    public Employee(int empId, String name, String designation,
                    double basicSalary, double allowances, double deductions) {

        this.empId = empId;
        this.name = name;
        this.designation = designation;
        this.basicSalary = basicSalary;
        this.allowances = allowances;
        this.deductions = deductions;
    }

    public int getEmpId() {
        return empId;
    }

    public String getName() {
        return name;
    }

    public String getDesignation() {
        return designation;
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public double getAllowances() {
        return allowances;
    }

    public double getDeductions() {
        return deductions;
    }

    public double getNetSalary() {
        return basicSalary + allowances - deductions;
    }
}

public class Employeepayrollsystem {

    private final List<Employee> employees = new ArrayList<>();

    public void addEmployee(int empId, String name, String designation,
                            double basic, double allowances, double deductions) {

        employees.add(
                new Employee(
                        empId,
                        name,
                        designation,
                        basic,
                        allowances,
                        deductions
                )
        );

        System.out.println("Employee " + name + " added successfully.");
    }

    public void removeEmployee(int empId) {

        boolean removed = employees.removeIf(
                employee -> employee.getEmpId() == empId
        );

        if (removed) {
            System.out.println("Employee " + empId + " removed.");
        } else {
            System.out.println("Employee " + empId + " not found.");
        }
    }

    public void generatePayslip(int empId) {

        for (Employee employee : employees) {

            if (employee.getEmpId() == empId) {

                System.out.println("\n===== Employee Payslip =====");

                System.out.println(
                        "Employee ID : " + employee.getEmpId()
                );

                System.out.println(
                        "Name        : " + employee.getName()
                );

                System.out.println(
                        "Designation : " + employee.getDesignation()
                );

                System.out.printf(
                        "Basic Salary: Rs. %.2f%n",
                        employee.getBasicSalary()
                );

                System.out.printf(
                        "Allowances  : Rs. %.2f%n",
                        employee.getAllowances()
                );

                System.out.printf(
                        "Deductions  : Rs. %.2f%n",
                        employee.getDeductions()
                );

                System.out.printf(
                        "Net Salary  : Rs. %.2f%n",
                        employee.getNetSalary()
                );

                System.out.println("============================");

                return;
            }
        }

        System.out.println("Employee " + empId + " not found.");
    }

    public void generatePayrollReport() {

        System.out.println("\n========== Payroll Report ==========");

        if (employees.isEmpty()) {

            System.out.println("No employees in the system.");
            return;
        }

        System.out.printf(
                "%-8s %-18s %-18s %-15s %-15s%n",
                "ID",
                "Name",
                "Designation",
                "Basic Salary",
                "Net Salary"
        );

        System.out.println(
                "-----------------------------------------------------------------------"
        );

        double totalPayout = 0;

        for (Employee employee : employees) {

            System.out.printf(
                    "%-8d %-18s %-18s %-15.2f %-15.2f%n",
                    employee.getEmpId(),
                    employee.getName(),
                    employee.getDesignation(),
                    employee.getBasicSalary(),
                    employee.getNetSalary()
            );

            totalPayout += employee.getNetSalary();
        }

        System.out.println(
                "-----------------------------------------------------------------------"
        );

        System.out.printf(
                "Total Payroll Payout: Rs. %.2f%n",
                totalPayout
        );
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Employeepayrollsystem payroll =
                new Employeepayrollsystem();

        int choice = 0;

        do {

            System.out.println(
                    "\n===== Employee Payroll System ====="
            );

            System.out.println("1. Add Employee");
            System.out.println("2. Remove Employee");
            System.out.println("3. Generate Payslip");
            System.out.println("4. Payroll Report");
            System.out.println("5. Exit");

            System.out.print("Enter choice: ");

            try {

                choice = Integer.parseInt(
                        sc.nextLine().trim()
                );

                switch (choice) {

                    case 1 -> {

                        System.out.print("Employee ID: ");
                        int id = Integer.parseInt(
                                sc.nextLine().trim()
                        );

                        System.out.print("Employee Name: ");
                        String name = sc.nextLine().trim();

                        System.out.print("Designation: ");
                        String designation =
                                sc.nextLine().trim();

                        System.out.print("Basic Salary: ");
                        double basic = Double.parseDouble(
                                sc.nextLine().trim()
                        );

                        System.out.print("Allowances: ");
                        double allowances =
                                Double.parseDouble(
                                        sc.nextLine().trim()
                                );

                        System.out.print("Deductions: ");
                        double deductions =
                                Double.parseDouble(
                                        sc.nextLine().trim()
                                );

                        payroll.addEmployee(
                                id,
                                name,
                                designation,
                                basic,
                                allowances,
                                deductions
                        );
                    }

                    case 2 -> {

                        System.out.print("Employee ID: ");

                        int id = Integer.parseInt(
                                sc.nextLine().trim()
                        );

                        payroll.removeEmployee(id);
                    }

                    case 3 -> {

                        System.out.print("Employee ID: ");

                        int id = Integer.parseInt(
                                sc.nextLine().trim()
                        );

                        payroll.generatePayslip(id);
                    }

                    case 4 ->
                            payroll.generatePayrollReport();

                    case 5 ->
                            System.out.println(
                                    "Exiting Employee Payroll System..."
                            );

                    default ->
                            System.out.println(
                                    "Invalid choice. Please select 1 to 5."
                            );
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Please enter numeric values correctly."
                );
            }

        } while (choice != 5);

        sc.close();
    }
}