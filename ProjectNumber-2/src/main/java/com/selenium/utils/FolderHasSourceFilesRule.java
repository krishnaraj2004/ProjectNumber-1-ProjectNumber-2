package com.selenium.utils;

import java.io.File;

/**
 * OOPS Concept: Inheritance & Polymorphism
 * Concrete implementation checking for source code files
 * Demonstrates: Polymorphism - same interface, different behavior
 */
public class FolderHasSourceFilesRule implements ValidationRule {
    private static final String RULE_NAME = "Source Files Check";
    private static final String[] VALID_EXTENSIONS = {".java", ".py", ".c", ".cpp", ".js", ".ts"};
    
    @Override
    public ValidationResult validate(File file) {
        if (file == null || !file.exists() || !file.isDirectory()) {
            return new ValidationResult(false, 
                "Cannot check source files - invalid directory", 
                RULE_NAME);
        }
        
        File[] sourceFiles = file.listFiles((dir, name) -> {
            for (String ext : VALID_EXTENSIONS) {
                if (name.toLowerCase().endsWith(ext)) {
                    return true;
                }
            }
            return false;
        });
        
        if (sourceFiles != null && sourceFiles.length > 0) {
            return new ValidationResult(true, 
                String.format("Found %d source file(s) in folder", sourceFiles.length), 
                RULE_NAME);
        } else {
            return new ValidationResult(false, 
                "No valid source files found (.java, .py, .c, .cpp, .js, .ts)", 
                RULE_NAME);
        }
    }
    
    @Override
    public String getRuleName() {
        return RULE_NAME;
    }
}



