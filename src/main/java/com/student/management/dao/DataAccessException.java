package com.student.management.dao;

/**
 * Unchecked exception thrown when a database operation fails.
 */
public class DataAccessException extends RuntimeException
{
    public DataAccessException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
