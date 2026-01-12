package com.selenium.utils;

import java.io.File;

/**
 * OOPS Concept: Inheritance & Polymorphism
 * Another concrete rule implementation
 * Demonstrates: Multiple classes implementing same interface
 */
public class FolderNotEmptyRule implements ValidationRule {
    private static final String RULE_NAME = "Folder Not Empty Check";
    
    @Override
    public ValidationResult validate(File file) {
        if (file == null || !file.exists() || !file.isDirectory()) {
            return new ValidationResult(false, 
                "Cannot check if folder is empty - invalid directory", 
                RULE_NAME);
        }
        
        File[] files = file.listFiles();
        if (files != null && files.length > 0) {
            return new ValidationResult(true, 
                String.format("Folder contains %d item(s)", files.length), 
                RULE_NAME);
        } else {
            return new ValidationResult(false, 
                "Folder is empty - no files found", 
                RULE_NAME);
        }
    }
    
    @Override
    public String getRuleName() {
        return RULE_NAME;
    }
}



