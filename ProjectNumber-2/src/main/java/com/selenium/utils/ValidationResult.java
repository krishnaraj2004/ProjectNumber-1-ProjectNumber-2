package com.selenium.utils;

/**
 * OOPS Concept: Encapsulation
 * Immutable class that encapsulates validation result data
 * Demonstrates: Encapsulation, Data Hiding
 */
public class ValidationResult {
    private final boolean isValid;
    private final String message;
    private final String ruleName;
    
    public ValidationResult(boolean isValid, String message, String ruleName) {
        this.isValid = isValid;
        this.message = message;
        this.ruleName = ruleName;
    }
    
    // Getters - Encapsulation: controlled access to private fields
    public boolean isValid() {
        return isValid;
    }
    
    public String getMessage() {
        return message;
    }
    
    public String getRuleName() {
        return ruleName;
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s: %s", 
            isValid ? "✅" : "❌", 
            ruleName, 
            message);
    }
}



