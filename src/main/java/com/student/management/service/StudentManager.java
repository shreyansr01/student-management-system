package com.student.management.service;

import com.student.management.dao.StudentDao;
import com.student.management.model.Student;
import com.student.management.model.SummaryStatistics;
import com.student.management.util.InputValidator;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Service layer coordinating validation, business rules, and data access for students.
 */
public class StudentManager
{
    private final StudentDao studentDao;

    public StudentManager()
    {
        this(new StudentDao());
    }

    public StudentManager(StudentDao studentDao)
    {
        this.studentDao = Objects.requireNonNull(studentDao, "studentDao must not be null");
    }

    public boolean addStudent(String name, int age, String grade)
    {
        String normalizedName = InputValidator.normalizeName(name);
        validateAge(age);
        String normalizedGrade = InputValidator.normalizeGrade(grade);
        return studentDao.addStudent(normalizedName, age, normalizedGrade);
    }

    public List<Student> getAllStudents()
    {
        return studentDao.getAllStudents();
    }

    public Optional<Student> findStudentById(int id)
    {
        validateId(id);
        return studentDao.getStudentById(id);
    }

    public List<Student> searchByName(String nameQuery)
    {
        String normalizedName = InputValidator.normalizeName(nameQuery);
        return studentDao.getStudentsByName(normalizedName);
    }

    public List<Student> searchByGrade(String grade)
    {
        String normalizedGrade = InputValidator.normalizeGrade(grade);
        return studentDao.getStudentsByGrade(normalizedGrade);
    }

    public boolean deleteStudentById(int id)
    {
        validateId(id);
        return studentDao.deleteStudentById(id);
    }

    public boolean updateStudent(int id, String newName, int newAge, String newGrade)
    {
        validateId(id);
        String normalizedName = InputValidator.normalizeName(newName);
        validateAge(newAge);
        String normalizedGrade = InputValidator.normalizeGrade(newGrade);
        return studentDao.updateStudent(id, normalizedName, newAge, normalizedGrade);
    }

    public Map<String, Integer> getGradeDistribution()
    {
        return studentDao.getGradeDistribution();
    }

    public List<Student> getStudentsByAgeRange(int minAge, int maxAge)
    {
        validateAge(minAge);
        validateAge(maxAge);
        if (minAge > maxAge)
        {
            throw new IllegalArgumentException("Minimum age cannot exceed maximum age.");
        }
        return studentDao.getStudentsByAgeRange(minAge, maxAge);
    }

    public SummaryStatistics getSummaryStatistics()
    {
        return studentDao.getSummaryStatistics();
    }

    public List<Student> getTopPerformers(int limit)
    {
        if (limit <= 0)
        {
            throw new IllegalArgumentException("Top performers limit must be positive.");
        }
        return studentDao.getTopPerformers(limit);
    }

    private static void validateId(int id)
    {
        if (!InputValidator.isValidId(id))
        {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
    }

    private static void validateAge(int age)
    {
        if (!InputValidator.isValidAge(age))
        {
            throw new IllegalArgumentException(
                    "Age must be between " + InputValidator.MIN_AGE + " and " + InputValidator.MAX_AGE + ".");
        }
    }
}
