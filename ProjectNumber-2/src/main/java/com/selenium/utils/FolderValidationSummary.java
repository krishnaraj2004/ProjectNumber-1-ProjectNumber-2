package com.selenium.utils;

import java.util.List;

/**
 * OOPS Concept: Encapsulation, Composition
 * Encapsulates the complete validation summary
 * Demonstrates: Encapsulation, Composition (has-a relationship with ValidationResult)
 */
public class FolderValidationSummary {
    private final String folderPath;
    private final List<ValidationResult> results;
    
    // OOPS: Encapsulation - Constructor initializes immutable state
    public FolderValidationSummary(String folderPath, List<ValidationResult> results) {
        this.folderPath = folderPath;
        this.results = results;
    }
    
    // OOPS: Encapsulation - Getter methods provide controlled access
    public String getFolderPath() {
        return folderPath;
    }
    
    public List<ValidationResult> getResults() {
        return results;
    }
    
    /**
     * Checks if all validation rules passed
     * @return true if all rules passed, false otherwise
     */
    public boolean isOverallValid() {
        return results.stream().allMatch(ValidationResult::isValid);
    }
    
    /**
     * Gets count of passed validations
     */
    public int getPassedCount() {
        return (int) results.stream().filter(ValidationResult::isValid).count();
    }
    
    /**
     * Gets count of failed validations
     */
    public int getFailedCount() {
        return (int) results.stream().filter(r -> !r.isValid()).count();
    }
    
    /**
     * Gets total number of validation rules executed
     */
    public int getTotalRules() {
        return results.size();
    }
    
    /**
     * OOPS: Encapsulation - Method to print formatted summary
     */
    public void printSummary() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("           FOLDER VALIDATION SUMMARY (OOPS Feature)");
        System.out.println("=".repeat(80));
        System.out.println("Folder Path: " + folderPath);
        System.out.println("-".repeat(80));
        
        for (ValidationResult result : results) {
            System.out.println(result.toString());
        }
        
        System.out.println("-".repeat(80));
        System.out.println(String.format("Total Rules: %d | Passed: %d | Failed: %d", 
            getTotalRules(), getPassedCount(), getFailedCount()));
        System.out.println("Overall Status: " + (isOverallValid() ? "✅ VALID" : "❌ INVALID"));
        System.out.println("=".repeat(80) + "\n");
    }
}



