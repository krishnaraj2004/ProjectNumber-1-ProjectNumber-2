package com.selenium.utils;

import java.io.File;

/**
 * OOPS Concept: Interface (Abstraction)
 * This interface defines the contract for all validation rules.
 * Demonstrates: Interface, Abstraction, Polymorphism
 */
public interface ValidationRule {
    /**
     * Validates a file/folder based on specific rule logic
     * @param file The file/folder to validate
     * @return ValidationResult containing validation status and message
     */
    ValidationResult validate(File file);
    
    /**
     * Gets the name/description of this validation rule
     * @return Rule name
     */
    String getRuleName();
}



