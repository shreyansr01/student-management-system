package com.student.management.main;

import com.student.management.dao.DataAccessException;
import com.student.management.service.StudentManager;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Application entry point providing the interactive console menu loop.
 */
public class Main
{
    public static void main(String[] args)
    {
        try (Scanner scanner = new Scanner(System.in))
        {
            ConsoleUI ui = new ConsoleUI(scanner, new StudentManager());
            ui.showHeader();

            while (true)
            {
                ui.displayMenu();
                if (!scanner.hasNextLine())
                {
                    break;
                }

                String input = scanner.nextLine().trim();
                try
                {
                    int choice = Integer.parseInt(input);
                    if (choice == 0)
                    {
                        break;
                    }
                    handleChoice(choice, ui);
                }
                catch (NumberFormatException e)
                {
                    System.out.println("\nInvalid option. Enter a number (0-11).");
                }
                catch (DataAccessException e)
                {
                    System.err.println("\nDatabase error: " + e.getMessage());
                }
                catch (NoSuchElementException e)
                {
                    break;
                }
            }

            System.out.println("\nApplication exited.");
        }
    }

    private static void handleChoice(int choice, ConsoleUI ui)
    {
        switch (choice)
        {
            case 1 -> ui.addStudent();
            case 2 -> ui.viewAllStudents();
            case 3 -> ui.searchById();
            case 4 -> ui.searchByName();
            case 5 -> ui.searchByGrade();
            case 6 -> ui.removeStudentById();
            case 7 -> ui.updateStudentById();
            case 8 -> ui.generateGradeReport();
            case 9 -> ui.generateAgeRangeReport();
            case 10 -> ui.generateSummaryStatisticsReport();
            case 11 -> ui.generateTopPerformersReport();
            default -> System.out.println("Invalid option. Enter a number (0-11).");
        }
    }
}
