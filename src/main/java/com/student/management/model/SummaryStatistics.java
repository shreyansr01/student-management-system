package com.student.management.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregate enrollment and grade distribution metrics.
 *
 * @param totalStudents     total number of enrolled students
 * @param averageAge        mean student age
 * @param gradeDistribution ordered map of letter grades to student counts
 */
public record SummaryStatistics(int totalStudents, double averageAge, Map<String, Integer> gradeDistribution)
{
    public SummaryStatistics
    {
        gradeDistribution = gradeDistribution == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(gradeDistribution));
    }
}
