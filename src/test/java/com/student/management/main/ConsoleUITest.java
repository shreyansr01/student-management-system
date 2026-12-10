package com.student.management.main;

import com.student.management.dao.StudentDao;
import com.student.management.model.Student;
import com.student.management.service.StudentManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ConsoleUI Tests")
class ConsoleUITest
{
    @Test
    @DisplayName("displayStudents handles empty and null lists gracefully")
    void testDisplayStudentsEmptyAndNull()
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(new Scanner(""), new StudentManager(new StubStudentDao()), new PrintStream(out));

        assertDoesNotThrow(() -> ui.displayStudents(Collections.emptyList()));
        assertDoesNotThrow(() -> ui.displayStudents(null));
        assertTrue(out.toString().contains("No student records found."));
    }

    @Test
    @DisplayName("displayStudents formats student rows and expands width for long names")
    void testDisplayStudentsFormatting()
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(new Scanner(""), new StudentManager(new StubStudentDao()), new PrintStream(out));

        List<Student> students = List.of(new Student(1, "Alexandra Montgomery", 20, "A"));
        ui.displayStudents(students);

        String rendered = out.toString();
        assertTrue(rendered.contains("Alexandra Montgomery"));
        assertTrue(rendered.contains("ID"));
        assertTrue(rendered.contains("Grade"));
    }

    @Test
    @DisplayName("removeStudentById previews student and requires explicit confirmation")
    void testRemoveStudentByIdConfirmation()
    {
        StubStudentDao dao = new StubStudentDao(new Student(1, "Aisha Khan", 23, "A"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI cancelUi = new ConsoleUI(
                new Scanner("1\n\n"),
                new StudentManager(dao),
                new PrintStream(out)
        );

        cancelUi.removeStudentById();
        assertTrue(dao.getStudentById(1).isPresent());
        assertTrue(out.toString().contains("Aisha Khan"));
        assertTrue(out.toString().contains("Deletion cancelled."));

        ByteArrayOutputStream confirmOut = new ByteArrayOutputStream();
        ConsoleUI confirmUi = new ConsoleUI(
                new Scanner("1\ny\n"),
                new StudentManager(dao),
                new PrintStream(confirmOut)
        );

        confirmUi.removeStudentById();
        assertTrue(dao.getStudentById(1).isEmpty());
        assertTrue(confirmOut.toString().contains("Student ID 1 deleted."));
    }

    @Test
    @DisplayName("updateStudentById displays current values and keeps blank fields")
    void testUpdateStudentByIdKeepsBlankFields()
    {
        StubStudentDao dao = new StubStudentDao(new Student(1, "Shreyan Sardar", 22, "E"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(
                new Scanner("1\n\n\nO\n"),
                new StudentManager(dao),
                new PrintStream(out)
        );

        ui.updateStudentById();

        Student updated = dao.getStudentById(1).orElseThrow();
        assertEquals("Shreyan Sardar", updated.name());
        assertEquals(22, updated.age());
        assertEquals("O", updated.grade());
        assertTrue(out.toString().contains("Name [Shreyan Sardar]: "));
        assertTrue(out.toString().contains("Student ID 1 updated."));
    }

    @Test
    @DisplayName("updateStudentById skips update when all fields are kept unchanged")
    void testUpdateStudentByIdNoChanges()
    {
        StubStudentDao dao = new StubStudentDao(new Student(1, "Kavya Joshi", 19, "O"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(
                new Scanner("1\n\n\n\n"),
                new StudentManager(dao),
                new PrintStream(out)
        );

        ui.updateStudentById();

        assertFalse(dao.updateCalled);
        assertTrue(out.toString().contains("No changes made."));
    }

    @Test
    @DisplayName("blank input cancels prompts cleanly")
    void testBlankInputCancelsPrompt()
    {
        StubStudentDao dao = new StubStudentDao();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleUI ui = new ConsoleUI(
                new Scanner("\n\n"),
                new StudentManager(dao),
                new PrintStream(out)
        );

        ui.addStudent();
        ui.searchById();

        assertTrue(dao.getAllStudents().isEmpty());
        assertTrue(out.toString().contains("Cancelled."));
    }

    private static final class StubStudentDao extends StudentDao
    {
        private final List<Student> store = new ArrayList<>();
        private boolean updateCalled;

        private StubStudentDao(Student... initial)
        {
            Collections.addAll(store, initial);
        }

        @Override
        public boolean addStudent(String name, int age, String grade)
        {
            int nextId = store.stream().mapToInt(Student::id).max().orElse(0) + 1;
            return store.add(new Student(nextId, name, age, grade));
        }

        @Override
        public List<Student> getAllStudents()
        {
            return List.copyOf(store);
        }

        @Override
        public Optional<Student> getStudentById(int id)
        {
            return store.stream().filter(s -> s.id() == id).findFirst();
        }

        @Override
        public boolean deleteStudentById(int id)
        {
            return store.removeIf(s -> s.id() == id);
        }

        @Override
        public boolean updateStudent(int id, String newName, int newAge, String newGrade)
        {
            updateCalled = true;
            for (int i = 0; i < store.size(); i++)
            {
                if (store.get(i).id() == id)
                {
                    store.set(i, new Student(id, newName, newAge, newGrade));
                    return true;
                }
            }
            return false;
        }
    }
}
