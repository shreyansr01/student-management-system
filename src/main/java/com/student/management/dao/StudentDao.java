package com.student.management.dao;

import com.student.management.model.Student;
import com.student.management.model.SummaryStatistics;
import com.student.management.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object for persisting and querying student records in the database.
 */
public class StudentDao
{
    private static final String GRADE_ORDER_CASE = """
            CASE grade
                WHEN 'O' THEN 7
                WHEN 'E' THEN 6
                WHEN 'A' THEN 5
                WHEN 'B' THEN 4
                WHEN 'C' THEN 3
                WHEN 'D' THEN 2
                WHEN 'F' THEN 1
                ELSE 0
            END DESC""";

    /**
     * Inserts a new student record into the database.
     *
     * @param name  student full name
     * @param age   student age
     * @param grade letter grade
     * @return true if inserted successfully
     */
    public boolean addStudent(String name, int age, String grade)
    {
        String sql = "INSERT INTO students (name, age, grade) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, grade);
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to add student record.", e);
        }
    }

    /**
     * Retrieves all student records.
     *
     * @return list of student records
     */
    public List<Student> getAllStudents()
    {
        String sql = "SELECT id, name, age, grade FROM students";
        List<Student> students = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                students.add(mapRow(rs));
            }
            return students;
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to fetch all student records.", e);
        }
    }

    /**
     * Finds a single student by identifier.
     *
     * @param id student unique identifier
     * @return Optional containing the Student if found
     */
    public Optional<Student> getStudentById(int id)
    {
        String sql = "SELECT id, name, age, grade FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to fetch student by ID: " + id, e);
        }
    }

    /**
     * Searches for students matching a name substring.
     *
     * @param nameQuery partial or full name
     * @return matching student list
     */
    public List<Student> getStudentsByName(String nameQuery)
    {
        String sql = "SELECT id, name, age, grade FROM students WHERE name LIKE ? ESCAPE '\\\\'";
        List<Student> students = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, "%" + escapeLikePattern(nameQuery) + "%");
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    students.add(mapRow(rs));
                }
                return students;
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to search students by name.", e);
        }
    }

    /**
     * Searches for students with a specific letter grade.
     *
     * @param grade letter grade
     * @return matching student list
     */
    public List<Student> getStudentsByGrade(String grade)
    {
        String sql = "SELECT id, name, age, grade FROM students WHERE grade = ?";
        List<Student> students = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, grade);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    students.add(mapRow(rs));
                }
                return students;
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to search students by grade.", e);
        }
    }

    /**
     * Deletes a student by identifier.
     *
     * @param id student unique identifier
     * @return true if deleted, false if no matching record existed
     */
    public boolean deleteStudentById(int id)
    {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to delete student with ID: " + id, e);
        }
    }

    /**
     * Updates an existing student's record.
     *
     * @param id       student identifier
     * @param newName  updated name
     * @param newAge   updated age
     * @param newGrade updated letter grade
     * @return true if updated, false if no matching record existed
     */
    public boolean updateStudent(int id, String newName, int newAge, String newGrade)
    {
        String sql = "UPDATE students SET name = ?, age = ?, grade = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, newName);
            ps.setInt(2, newAge);
            ps.setString(3, newGrade);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to update student with ID: " + id, e);
        }
    }

    /**
     * Retrieves grade distribution counts ordered by academic tier.
     *
     * @return ordered map of letter grades to student counts
     */
    public Map<String, Integer> getGradeDistribution()
    {
        String sql = "SELECT grade, COUNT(*) AS count FROM students GROUP BY grade ORDER BY " + GRADE_ORDER_CASE;
        Map<String, Integer> gradeCount = new LinkedHashMap<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                gradeCount.put(rs.getString("grade"), rs.getInt("count"));
            }
            return gradeCount;
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to fetch grade distribution.", e);
        }
    }

    /**
     * Retrieves students within a specified age range.
     *
     * @param minAge minimum age inclusive
     * @param maxAge maximum age inclusive
     * @return list of matching students
     */
    public List<Student> getStudentsByAgeRange(int minAge, int maxAge)
    {
        String sql = "SELECT id, name, age, grade FROM students WHERE age BETWEEN ? AND ?";
        List<Student> students = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, minAge);
            ps.setInt(2, maxAge);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    students.add(mapRow(rs));
                }
                return students;
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to filter students by age range.", e);
        }
    }

    /**
     * Fetches aggregate count, average age, and grade breakdown using a single shared connection.
     *
     * @return summary statistics snapshot
     */
    public SummaryStatistics getSummaryStatistics()
    {
        String summarySql = "SELECT COUNT(*) AS total, COALESCE(AVG(age), 0.0) AS avg_age FROM students";
        String distSql = "SELECT grade, COUNT(*) AS count FROM students GROUP BY grade ORDER BY " + GRADE_ORDER_CASE;

        try (Connection conn = DBConnection.getConnection())
        {
            int total = 0;
            double averageAge = 0.0;

            try (PreparedStatement ps = conn.prepareStatement(summarySql);
                 ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    total = rs.getInt("total");
                    averageAge = rs.getDouble("avg_age");
                }
            }

            if (total == 0)
            {
                return new SummaryStatistics(0, 0.0, Map.of());
            }

            Map<String, Integer> gradeCount = new LinkedHashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(distSql);
                 ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    gradeCount.put(rs.getString("grade"), rs.getInt("count"));
                }
            }

            return new SummaryStatistics(total, averageAge, gradeCount);
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to compute summary statistics.", e);
        }
    }

    /**
     * Retrieves the top performing students ordered by grade tier.
     *
     * @param limit maximum records to retrieve
     * @return top student list
     */
    public List<Student> getTopPerformers(int limit)
    {
        if (limit <= 0)
        {
            return List.of();
        }

        String sql = "SELECT id, name, age, grade FROM students ORDER BY " + GRADE_ORDER_CASE + " LIMIT ?";
        List<Student> topPerformers = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    topPerformers.add(mapRow(rs));
                }
                return topPerformers;
            }
        }
        catch (SQLException e)
        {
            throw new DataAccessException("Failed to fetch top performers.", e);
        }
    }

    private static String escapeLikePattern(String input)
    {
        return input
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private static Student mapRow(ResultSet rs) throws SQLException
    {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("grade")
        );
    }
}
