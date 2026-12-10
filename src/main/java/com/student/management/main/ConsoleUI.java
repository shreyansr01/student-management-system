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
        out.println("\n--- Add Student (leave blank to cancel) ---");
        Optional<String> name = promptName("Name: ");
        if (name.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }

        Optional<Integer> age = promptAge("Age (5-120): ");
        if (age.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }

        Optional<String> grade = promptGrade("Grade (O, E, A, B, C, D, F): ");
        if (grade.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }

        boolean added = manager.addStudent(name.get(), age.get(), grade.get());
        out.println(added ? "Student '" + name.get() + "' added." : "Failed to add student '" + name.get() + "'.");
    }

    public void viewAllStudents()
    {
        List<Student> students = manager.getAllStudents();
        out.println("\n--- All Students ---");
        displayStudents(students);
    }

    public void searchById()
    {
        Optional<Integer> id = promptId("\nEnter student ID (blank to cancel): ");
        if (id.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }

        Optional<Student> student = manager.findStudentById(id.get());

        if (student.isPresent())
        {
            out.println(student.get());
        }
        else
        {
            out.println("No student found with ID: " + id.get());
        }
    }

    public void searchByName()
    {
        Optional<String> name = promptName("\nSearch name (blank to cancel): ");
        if (name.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }
        displayStudents(manager.searchByName(name.get()));
    }

    public void searchByGrade()
    {
        Optional<String> grade = promptGrade("\nSearch grade (O, E, A, B, C, D, F; blank to cancel): ");
        if (grade.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }
        displayStudents(manager.searchByGrade(grade.get()));
    }

    public void removeStudentById()
    {
        Optional<Integer> id = promptId("\nStudent ID to delete (blank to cancel): ");
        if (id.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }

        Optional<Student> student = manager.findStudentById(id.get());
        if (student.isEmpty())
        {
            out.println("No student found with ID " + id.get() + ".");
            return;
        }

        out.println(student.get());
        if (!confirm("Delete this student? [y/N]: "))
        {
            out.println("Deletion cancelled.");
            return;
        }

        boolean deleted = manager.deleteStudentById(id.get());
        out.println(deleted ? "Student ID " + id.get() + " deleted." : "No student found with ID " + id.get() + ".");
    }

    public void updateStudentById()
    {
        Optional<Integer> id = promptId("\nStudent ID to update (blank to cancel): ");
        if (id.isEmpty())
        {
            out.println("Cancelled.");
            return;
        }

        Optional<Student> existing = manager.findStudentById(id.get());
        if (existing.isEmpty())
        {
            out.println("No student found with ID " + id.get() + ".");
            return;
        }

        Student current = existing.get();
        out.println(current);
        out.println("\nEnter updated details (leave blank to keep current):");

        String newName = promptName("Name [" + current.name() + "]: ").orElse(current.name());
        int newAge = promptAge("Age [" + current.age() + "] (5-120): ").orElse(current.age());
        String newGrade = promptGrade("Grade [" + current.grade() + "] (O, E, A, B, C, D, F): ")
                .orElse(current.grade());

        if (newName.equals(current.name()) && newAge == current.age() && newGrade.equals(current.grade()))
        {
            out.println("No changes made.");
            return;
        }

        boolean updated = manager.updateStudent(id.get(), newName, newAge, newGrade);
        out.println(updated ? "Student ID " + id.get() + " updated." : "Failed to update student.");
    }

    public void generateGradeReport()
    {
        out.println("\n--- Grade Distribution ---");
        renderGradeBreakdownTable(manager.getGradeDistribution());
    }

    public void generateAgeRangeReport()
    {
        out.println("\n--- Age Range (leave blank to cancel) ---");
        while (true)
        {
            Optional<Integer> minAge = promptAge("Minimum age (5-120): ");
            if (minAge.isEmpty())
            {
                out.println("Cancelled.");
                return;
            }

            Optional<Integer> maxAge = promptAge("Maximum age (5-120): ");
            if (maxAge.isEmpty())
            {
                out.println("Cancelled.");
                return;
            }

            if (minAge.get() <= maxAge.get())
            {
                out.println("\n--- Age Range (" + minAge.get() + " - " + maxAge.get() + ") ---");
                displayStudents(manager.getStudentsByAgeRange(minAge.get(), maxAge.get()));
                return;
            }
            out.println("Minimum age cannot exceed maximum age.");
        }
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

    private Optional<Integer> promptId(String prompt)
    {
        return promptInt(prompt, InputValidator::isValidId, "ID must be a positive integer.");
    }

    private Optional<Integer> promptAge(String prompt)
    {
        return promptInt(prompt, InputValidator::isValidAge, "Age must be between 5 and 120.");
    }

    private Optional<String> promptName(String prompt)
    {
        return promptString(prompt, InputValidator::isValidName, "Invalid name. Letters and spaces only.")
                .map(String::trim);
    }

    private Optional<String> promptGrade(String prompt)
    {
        return promptString(prompt, InputValidator::isValidGrade, "Invalid grade. Allowed: O, E, A, B, C, D, F.")
                .map(value -> value.trim().toUpperCase());
    }

    private Optional<Integer> promptInt(String prompt, IntPredicate validator, String errorMessage)
    {
        while (true)
        {
            out.print(prompt);
            String trimmed = readLineOrThrow().trim();
            if (trimmed.isEmpty())
            {
                return Optional.empty();
            }

            try
            {
                int value = Integer.parseInt(trimmed);
                if (validator.test(value))
                {
                    return Optional.of(value);
                }
                out.println(errorMessage);
            }
            catch (NumberFormatException e)
            {
                out.println("Invalid input. Enter a valid integer.");
            }
        }
    }

    private Optional<String> promptString(String prompt, Predicate<String> validator, String errorMessage)
    {
        while (true)
        {
            out.print(prompt);
            String raw = readLineOrThrow();
            if (raw.trim().isEmpty())
            {
                return Optional.empty();
            }
            if (validator.test(raw))
            {
                return Optional.of(raw);
            }
            out.println(errorMessage);
        }
    }

    private boolean confirm(String prompt)
    {
        while (true)
        {
            out.print(prompt);
            String answer = readLineOrThrow().trim().toLowerCase();
            if (answer.isEmpty() || answer.equals("n") || answer.equals("no"))
            {
                return false;
            }
            if (answer.equals("y") || answer.equals("yes"))
            {
                return true;
            }
            out.println("Please enter 'y' or 'n'.");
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
