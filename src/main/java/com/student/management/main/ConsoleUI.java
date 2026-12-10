package com.student.management.main;

import com.student.management.model.Student;
import com.student.management.model.SummaryStatistics;
import com.student.management.service.StudentManager;
import com.student.management.util.InputValidator;

import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

/**
 * Console UI adapter handling interactive prompts, menu rendering, and formatted tables.
 */
public class ConsoleUI
{
    private static final int TOP_PERFORMERS_LIMIT = 10;

    private final Scanner scanner;
    private final StudentManager manager;
    private final PrintStream out;

    public ConsoleUI(Scanner scanner, StudentManager manager)
    {
        this(scanner, manager, System.out);
    }

    public ConsoleUI(Scanner scanner, StudentManager manager, PrintStream out)
    {
        this.scanner = scanner;
        this.manager = manager;
        this.out = out;
    }

    public void showHeader()
    {
        out.println("+--------------------------------------------------------+");
        out.println("|               STUDENT MANAGEMENT SYSTEM                |");
        out.println("+--------------------------------------------------------+");
    }

    public void displayMenu()
    {
        out.println();
        out.println("  [ Records ]                       [ Reports ]");
        out.println("   1. Add Student                    8. Grade Distribution");
        out.println("   2. View All Students              9. Age Analysis");
        out.println("   3. Search by ID                  10. Summary Statistics");
        out.println("   4. Search by Name                11. Top Performers");
        out.println("   5. Search by Grade");
        out.println("   6. Delete Student                 0. Exit");
        out.println("   7. Update Student");
        out.println();
        out.println("----------------------------------------------------------");
        out.print("Select option [0-11]: ");
    }

    public void addStudent()
    {
        out.println("\n--- Add Student ---");
        String name = promptName("Name: ");
        int age = promptAge("Age (5-120): ");
        String grade = promptGrade("Grade (O, E, A, B, C, D, F): ");

        boolean added = manager.addStudent(name, age, grade);
        out.println(added ? "Student '" + name + "' added." : "Failed to add student '" + name + "'.");
    }

    public void viewAllStudents()
    {
        List<Student> students = manager.getAllStudents();
        out.println("\n--- All Students ---");
        displayStudents(students);
    }

    public void searchById()
    {
        int id = promptId("\nEnter student ID: ");
        Optional<Student> student = manager.findStudentById(id);

        if (student.isPresent())
        {
            out.println(student.get());
        }
        else
        {
            out.println("No student found with ID: " + id);
        }
    }

    public void searchByName()
    {
        String name = promptName("\nSearch name: ");
        displayStudents(manager.searchByName(name));
    }

    public void searchByGrade()
    {
        String grade = promptGrade("\nSearch grade (O, E, A, B, C, D, F): ");
        displayStudents(manager.searchByGrade(grade));
    }

    public void removeStudentById()
    {
        int id = promptId("\nStudent ID to delete: ");
        boolean deleted = manager.deleteStudentById(id);
        out.println(deleted ? "Student ID " + id + " deleted." : "No student found with ID " + id + ".");
    }

    public void updateStudentById()
    {
        int id = promptId("\nStudent ID to update: ");
        if (manager.findStudentById(id).isEmpty())
        {
            out.println("No student found with ID " + id + ".");
            return;
        }

        out.println("\nEnter updated details:");
        String newName = promptName("Name: ");
        int newAge = promptAge("Age (5-120): ");
        String newGrade = promptGrade("Grade (O, E, A, B, C, D, F): ");

        boolean updated = manager.updateStudent(id, newName, newAge, newGrade);
        out.println(updated ? "Student ID " + id + " updated." : "Failed to update student.");
    }

    public void generateGradeReport()
    {
        out.println("\n--- Grade Distribution ---");
        renderGradeBreakdownTable(manager.getGradeDistribution());
    }

    public void generateAgeRangeReport()
    {
        int minAge = promptAge("\nMinimum age (5-120): ");
        int maxAge = promptAge("Maximum age (5-120): ");

        while (minAge > maxAge)
        {
            out.println("Minimum age cannot exceed maximum age.");
            minAge = promptAge("Minimum age (5-120): ");
            maxAge = promptAge("Maximum age (5-120): ");
        }

        out.println("\n--- Age Range (" + minAge + " - " + maxAge + ") ---");
        displayStudents(manager.getStudentsByAgeRange(minAge, maxAge));
    }

    public void generateSummaryStatisticsReport()
    {
        out.println("\n--- Summary Statistics ---");
        SummaryStatistics stats = manager.getSummaryStatistics();
        if (stats.totalStudents() == 0)
        {
            out.println("No student records found.");
            return;
        }

        out.println("Total Students : " + stats.totalStudents());
        out.printf("Average Age    : %.2f%n", stats.averageAge());
        out.println("\nGrade Breakdown:");
        renderGradeBreakdownTable(stats.gradeDistribution());
    }

    public void generateTopPerformersReport()
    {
        List<Student> topPerformers = manager.getTopPerformers(TOP_PERFORMERS_LIMIT);
        out.println("\n--- Top Performers ---");
        displayStudents(topPerformers);
    }

    public void displayStudents(List<Student> students)
    {
        if (students == null || students.isEmpty())
        {
            out.println("No student records found.");
            return;
        }

        int nameWidth = Math.max(18, students.stream()
                .mapToInt(s -> s.name() != null ? s.name().length() : 0)
                .max()
                .orElse(18));

        String divider = "-".repeat(nameWidth + 26);
        String rowFormat = "%-8s | %-" + nameWidth + "s | %-4s | %-5s%n";
        String dataFormat = "%-8d | %-" + nameWidth + "s | %-4d | %-5s%n";

        out.println(divider);
        out.printf(rowFormat, "ID", "Name", "Age", "Grade");
        out.println(divider);

        for (Student student : students)
        {
            out.printf(dataFormat, student.id(), student.name(), student.age(), student.grade());
        }
        out.println(divider);
    }

    private void renderGradeBreakdownTable(Map<String, Integer> gradeCount)
    {
        if (gradeCount == null || gradeCount.isEmpty())
        {
            out.println("No student records found.");
            return;
        }

        int total = gradeCount.values().stream().mapToInt(Integer::intValue).sum();

        out.println("-----------------------");
        out.printf(" %-6s| %-6s| %-6s%n", "Grade", "Count", "Share");
        out.println("-----------------------");

        for (Map.Entry<String, Integer> entry : gradeCount.entrySet())
        {
            String grade = entry.getKey();
            int count = entry.getValue();
            double share = total > 0 ? (count * 100.0) / total : 0.0;
            out.printf("   %-4s|  %4d | %5.1f%%%n", grade, count, share);
        }

        out.println("-----------------------");
        out.printf(" %-6s|  %4d | %5.1f%%%n", "Total", total, 100.0);
        out.println("-----------------------");
    }

    private int promptId(String prompt)
    {
        return promptInt(prompt, InputValidator::isValidId, "ID must be a positive integer.");
    }

    private int promptAge(String prompt)
    {
        return promptInt(prompt, InputValidator::isValidAge, "Age must be between 5 and 120.");
    }

    private String promptName(String prompt)
    {
        return promptString(prompt, InputValidator::isValidName, "Invalid name. Letters and spaces only.").trim();
    }

    private String promptGrade(String prompt)
    {
        return promptString(prompt, InputValidator::isValidGrade, "Invalid grade. Allowed: O, E, A, B, C, D, F.")
                .trim()
                .toUpperCase();
    }

    private int promptInt(String prompt, IntPredicate validator, String errorMessage)
    {
        while (true)
        {
            out.print(prompt);
            String raw = readLineOrThrow();
            try
            {
                int value = Integer.parseInt(raw.trim());
                if (validator.test(value))
                {
                    return value;
                }
                out.println(errorMessage);
            }
            catch (NumberFormatException e)
            {
                out.println("Invalid input. Enter a valid integer.");
            }
        }
    }

    private String promptString(String prompt, Predicate<String> validator, String errorMessage)
    {
        while (true)
        {
            out.print(prompt);
            String raw = readLineOrThrow();
            if (validator.test(raw))
            {
                return raw;
            }
            out.println(errorMessage);
        }
    }

    private String readLineOrThrow()
    {
        if (!scanner.hasNextLine())
        {
            throw new NoSuchElementException("Input stream closed.");
        }
        return scanner.nextLine();
    }
}
