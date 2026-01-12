package com.selenium.utils;

import java.io.File;

/**
 * OOPS Concept: Inheritance & Polymorphism
 * Another concrete implementation of ValidationRule interface
 * Demonstrates: Multiple implementations of same interface (Polymorphism)
 */
public class FolderIsDirectoryRule implements ValidationRule {
    private static final String RULE_NAME = "Folder Is Directory Check";
    
    @Override
    public ValidationResult validate(File file) {
        if (file == null || !file.exists()) {
            return new ValidationResult(false, 
                "Cannot check directory status - file does not exist", 
                RULE_NAME);
        }
        
        if (file.isDirectory()) {
            return new ValidationResult(true, 
                String.format("Path is a valid directory: %s", file.getAbsolutePath()), 
                RULE_NAME);
        } else {
            return new ValidationResult(false, 
                String.format("Path is not a directory: %s", file.getAbsolutePath()), 
                RULE_NAME);
        }
    }
    
    @Override
    public String getRuleName() {
        return RULE_NAME;
    }
}



