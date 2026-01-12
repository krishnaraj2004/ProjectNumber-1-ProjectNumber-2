package com.selenium.utils;

import java.io.File;

/**
 * OOPS Concept: Inheritance & Polymorphism
 * Concrete implementation of ValidationRule interface
 * Demonstrates: Inheritance, Polymorphism, Concrete Class
 */
public class FolderExistsRule implements ValidationRule {
    private static final String RULE_NAME = "Folder Exists Check";
    
    @Override
    public ValidationResult validate(File file) {
        if (file == null) {
            return new ValidationResult(false, "File path is null", RULE_NAME);
        }
        
        if (file.exists()) {
            return new ValidationResult(true, 
                String.format("Folder exists: %s", file.getAbsolutePath()), 
                RULE_NAME);
        } else {
            return new ValidationResult(false, 
                String.format("Folder does not exist: %s", file.getAbsolutePath()), 
                RULE_NAME);
        }
    }
    
    @Override
    public String getRuleName() {
        return RULE_NAME;
    }
}



