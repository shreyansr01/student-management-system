package com.student.management.service;

import com.student.management.dao.DataAccessException;
import com.student.management.dao.StudentDao;
import com.student.management.model.Student;
import com.student.management.model.SummaryStatistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("StudentManager Service Tests")
class StudentManagerTest
{
    private InMemoryStudentDao stubDao;
    private StudentManager studentManager;

    @BeforeEach
    void setUp()
    {
        stubDao = new InMemoryStudentDao();
        studentManager = new StudentManager(stubDao);
    }

    @Test
    @DisplayName("addStudent normalizes inputs and persists record")
    void testAddStudentNormalizesAndPersists()
    {
        assertTrue(studentManager.addStudent("  Alice Smith  ", 21, " a "));

        List<Student> all = studentManager.getAllStudents();
        assertEquals(1, all.size());
        assertEquals("Alice Smith", all.get(0).name());
        assertEquals(21, all.get(0).age());
        assertEquals("A", all.get(0).grade());
    }

    @Test
    @DisplayName("addStudent rejects invalid name, age, or grade")
    void testAddStudentValidation()
    {
        assertThrows(IllegalArgumentException.class, () -> studentManager.addStudent("Alice123", 20, "A"));
        assertThrows(IllegalArgumentException.class, () -> studentManager.addStudent("Alice", 4, "A"));
        assertThrows(IllegalArgumentException.class, () -> studentManager.addStudent("Alice", 20, "Z"));
        assertTrue(studentManager.getAllStudents().isEmpty());
    }

    @Test
    @DisplayName("findStudentById, updateStudent, and deleteStudentById manage records accurately")
    void testCrudById()
    {
        studentManager.addStudent("John Doe", 19, "B");
        int id = studentManager.getAllStudents().get(0).id();

        Optional<Student> found = studentManager.findStudentById(id);
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().name());

        assertTrue(studentManager.updateStudent(id, "John Updated", 20, "o"));
        assertEquals("John Updated", studentManager.findStudentById(id).orElseThrow().name());
        assertEquals("O", studentManager.findStudentById(id).orElseThrow().grade());

        assertTrue(studentManager.deleteStudentById(id));
        assertTrue(studentManager.findStudentById(id).isEmpty());
        assertFalse(studentManager.deleteStudentById(id));
    }

    @Test
    @DisplayName("findStudentById rejects non-positive IDs")
    void testInvalidIdRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> studentManager.findStudentById(0));
        assertThrows(IllegalArgumentException.class, () -> studentManager.deleteStudentById(-5));
    }

    @Test
    @DisplayName("searchByName and searchByGrade return matching records")
    void testSearchQueries()
    {
        studentManager.addStudent("Alice Brown", 20, "A");
        studentManager.addStudent("Bob Green", 22, "B");
        studentManager.addStudent("Alicia Keys", 21, "A");

        assertEquals(2, studentManager.searchByName("  Alic ").size());
        assertEquals(2, studentManager.searchByGrade("a").size());
    }

    @Test
    @DisplayName("getStudentsByAgeRange enforces bounds and min <= max")
    void testAgeRange()
    {
        studentManager.addStudent("Young", 18, "A");
        studentManager.addStudent("Mid", 22, "B");
        studentManager.addStudent("Older", 30, "C");

        List<Student> filtered = studentManager.getStudentsByAgeRange(19, 25);
        assertEquals(1, filtered.size());
        assertEquals("Mid", filtered.get(0).name());

        assertThrows(IllegalArgumentException.class, () -> studentManager.getStudentsByAgeRange(25, 19));
        assertThrows(IllegalArgumentException.class, () -> studentManager.getStudentsByAgeRange(2, 20));
    }

    @Test
    @DisplayName("getSummaryStatistics and getTopPerformers aggregate records accurately")
    void testAnalytics()
    {
        studentManager.addStudent("One", 20, "C");
        studentManager.addStudent("Two", 22, "O");
        studentManager.addStudent("Three", 24, "O");

        SummaryStatistics stats = studentManager.getSummaryStatistics();
        assertEquals(3, stats.totalStudents());
        assertEquals(22.0, stats.averageAge(), 0.001);
        assertEquals(2, stats.gradeDistribution().get("O"));
        assertEquals(1, stats.gradeDistribution().get("C"));

        List<Student> top = studentManager.getTopPerformers(2);
        assertEquals(2, top.size());
        assertEquals("O", top.get(0).grade());
        assertThrows(IllegalArgumentException.class, () -> studentManager.getTopPerformers(0));
    }

    @Test
    @DisplayName("DataAccessException from DAO propagates to caller without being swallowed")
    void testDataAccessExceptionPropagates()
    {
        stubDao.failNextCall = true;
        assertThrows(DataAccessException.class, () -> studentManager.getAllStudents());
    }

    private static class InMemoryStudentDao extends StudentDao
    {
        private final List<Student> store = new ArrayList<>();
        private int nextId = 1;
        boolean failNextCall = false;

        private void checkFailure()
        {
            if (failNextCall)
            {
                failNextCall = false;
                throw new DataAccessException("Simulated DB failure", new SQLException("Connection refused"));
            }
        }

        @Override
        public boolean addStudent(String name, int age, String grade)
        {
            checkFailure();
            return store.add(new Student(nextId++, name, age, grade));
        }

        @Override
        public List<Student> getAllStudents()
        {
            checkFailure();
            return List.copyOf(store);
        }

        @Override
        public Optional<Student> getStudentById(int id)
        {
            checkFailure();
            return store.stream().filter(s -> s.id() == id).findFirst();
        }

        @Override
        public List<Student> getStudentsByName(String nameQuery)
        {
            checkFailure();
            String q = nameQuery.toLowerCase();
            return store.stream().filter(s -> s.name().toLowerCase().contains(q)).toList();
        }

        @Override
        public List<Student> getStudentsByGrade(String grade)
        {
            checkFailure();
            return store.stream().filter(s -> s.grade().equals(grade)).toList();
        }

        @Override
        public boolean deleteStudentById(int id)
        {
            checkFailure();
            return store.removeIf(s -> s.id() == id);
        }

        @Override
        public boolean updateStudent(int id, String newName, int newAge, String newGrade)
        {
            checkFailure();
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

        @Override
        public Map<String, Integer> getGradeDistribution()
        {
            checkFailure();
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (Student s : store)
            {
                counts.merge(s.grade(), 1, Integer::sum);
            }
            return counts;
        }

        @Override
        public List<Student> getStudentsByAgeRange(int minAge, int maxAge)
        {
            checkFailure();
            return store.stream().filter(s -> s.age() >= minAge && s.age() <= maxAge).toList();
        }

        @Override
        public SummaryStatistics getSummaryStatistics()
        {
            checkFailure();
            if (store.isEmpty())
            {
                return new SummaryStatistics(0, 0.0, Map.of());
            }
            double avg = store.stream().mapToInt(Student::age).average().orElse(0.0);
            return new SummaryStatistics(store.size(), avg, getGradeDistribution());
        }

        @Override
        public List<Student> getTopPerformers(int limit)
        {
            checkFailure();
            List<String> order = List.of("O", "E", "A", "B", "C", "D", "F");
            return store.stream()
                    .sorted(Comparator.comparingInt(s -> order.indexOf(s.grade())))
                    .limit(limit)
                    .toList();
        }
    }
}
