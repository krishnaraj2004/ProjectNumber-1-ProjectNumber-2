package com.selenium.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * OOPS Concept: Composition, Encapsulation, Polymorphism
 * This class demonstrates multiple OOPS concepts:
 * 1. Composition - Contains multiple ValidationRule objects
 * 2. Encapsulation - Private fields, public methods
 * 3. Polymorphism - Works with any ValidationRule implementation
 * 4. Single Responsibility - Validates source folders using composed rules
 */
public class SourceFolderValidator {
    // OOPS: Composition - Has-a relationship with ValidationRule objects
    private final List<ValidationRule> validationRules;
    
    // OOPS: Encapsulation - Private constructor, controlled object creation
    public SourceFolderValidator() {
        this.validationRules = new ArrayList<>();
        initializeDefaultRules();
    }
    
    // OOPS: Encapsulation - Private method for internal initialization
    private void initializeDefaultRules() {
        // OOPS: Polymorphism - Adding different implementations of same interface
        validationRules.add(new FolderExistsRule());
        validationRules.add(new FolderIsDirectoryRule());
        validationRules.add(new FolderNotEmptyRule());
        validationRules.add(new FolderHasSourceFilesRule());
    }
    
    /**
     * OOPS: Encapsulation - Public method to add custom rules
     * Allows extending functionality without modifying existing code
     */
    public void addRule(ValidationRule rule) {
        if (rule != null) {
            validationRules.add(rule);
        }
    }
    
    /**
     * OOPS: Polymorphism - Works with any ValidationRule implementation
     * Validates folder using all registered rules
     * @param folderPath Path to the folder to validate
     * @return FolderValidationSummary containing all validation results
     */
    public FolderValidationSummary validate(String folderPath) {
        File folder = new File(folderPath);
        List<ValidationResult> results = new ArrayList<>();
        
        // OOPS: Polymorphism - Iterating through interface, not concrete classes
        for (ValidationRule rule : validationRules) {
            ValidationResult result = rule.validate(folder);
            results.add(result);
        }
        
        return new FolderValidationSummary(folderPath, results);
    }
    
    /**
     * OOPS: Encapsulation - Getter method
     * Returns count of validation rules
     */
    public int getRuleCount() {
        return validationRules.size();
    }
}



