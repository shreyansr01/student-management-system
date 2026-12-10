package com.student.management.main;

import com.student.management.model.Student;
import com.student.management.service.StudentManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ConsoleUI Tests")
class ConsoleUITest
{
    @Test
    @DisplayName("displayStudents handles empty and null lists gracefully")
    void testDisplayStudentsEmptyAndNull()
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(new Scanner(""), new StudentManager(), new PrintStream(out));

        assertDoesNotThrow(() -> ui.displayStudents(Collections.emptyList()));
        assertDoesNotThrow(() -> ui.displayStudents(null));
        assertTrue(out.toString().contains("No student records found."));
    }

    @Test
    @DisplayName("displayStudents formats student rows and expands width for long names")
    void testDisplayStudentsFormatting()
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(new Scanner(""), new StudentManager(), new PrintStream(out));

        List<Student> students = List.of(new Student(1, "Alexandra Montgomery", 20, "A"));
        ui.displayStudents(students);

        String rendered = out.toString();
        assertTrue(rendered.contains("Alexandra Montgomery"));
        assertTrue(rendered.contains("ID"));
        assertTrue(rendered.contains("Grade"));
    }
}
