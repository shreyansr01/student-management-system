package com.student.management.model;

/**
 * Represents an immutable student domain entity.
 *
 * @param id    unique student identifier
 * @param name  full name of the student
 * @param age   age in years
 * @param grade letter grade achieved
 */
public record Student(int id, String name, int age, String grade)
{
    @Override
    public String toString()
    {
        return String.format(
                """
                ------------------------------
                ID    : %d
                Name  : %s
                Age   : %d
                Grade : %s
                ------------------------------""",
                id, name, age, grade);
    }
}
