package com.student.management.util;

import java.util.regex.Pattern;

/**
 * Pure validation and normalization helpers for student attributes.
 */
public final class InputValidator
{
    public static final int MIN_AGE = 5;
    public static final int MAX_AGE = 120;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$");
    private static final Pattern GRADE_PATTERN = Pattern.compile("^(O|E|A|B|C|D|F)$");

    private InputValidator()
    {
    }

    public static boolean isValidName(String name)
    {
        return name != null && !name.trim().isEmpty() && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidAge(int age)
    {
        return age >= MIN_AGE && age <= MAX_AGE;
    }

    public static boolean isValidGrade(String grade)
    {
        return grade != null && GRADE_PATTERN.matcher(grade.trim().toUpperCase()).matches();
    }

    public static boolean isValidId(int id)
    {
        return id > 0;
    }

    public static String normalizeName(String name)
    {
        if (!isValidName(name))
        {
            throw new IllegalArgumentException("Invalid name. Letters and spaces only.");
        }
        return name.trim();
    }

    public static String normalizeGrade(String grade)
    {
        if (!isValidGrade(grade))
        {
            throw new IllegalArgumentException("Invalid grade. Allowed: O, E, A, B, C, D, F.");
        }
        return grade.trim().toUpperCase();
    }
}
