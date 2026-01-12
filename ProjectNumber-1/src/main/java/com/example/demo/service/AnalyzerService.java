package com.example.demo.service;

import com.example.demo.model.FileMetrics;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class AnalyzerService {

    public enum Language {
        JAVA, PYTHON, C, CPP, UNKNOWN
    }

    public FileMetrics analyze(String fileName, String content) {
        Language language = detectLanguage(fileName);
        List<String> lines = Arrays.asList(content.split("\n"));
        int totalLines = lines.size();
        int blankLines = 0;
        int commentLines = 0;
        int importCount = 0;
        int variableCount = 0;

        int tryCount = 0, catchCount = 0, finallyCount = 0;
        int inheritanceCount = 0;
        int encapsulationCount = 0;
        int overrideMethods = 0;
        int overloadedMethods = 0;
        boolean inMultiLineComment = false;

        // ===== LANGUAGE-SPECIFIC LINE ANALYSIS =====
        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.isBlank()) {
                blankLines++;
                continue;
            }

            // Comment detection based on language
            boolean isCommentLine = false;
            switch (language) {
                case PYTHON:
                    if (trimmed.startsWith("#")) {
                        commentLines++;
                        isCommentLine = true;
                    } else if (trimmed.startsWith("\"\"\"") || trimmed.startsWith("'''")) {
                        commentLines++;
                        isCommentLine = true;
                        inMultiLineComment = !inMultiLineComment;
                    } else if (inMultiLineComment) {
                        commentLines++;
                        isCommentLine = true;
                        if (trimmed.contains("\"\"\"") || trimmed.contains("'''")) {
                            inMultiLineComment = false;
                        }
                    }
                    break;
                case JAVA:
                case CPP:
                case C:
                    if (trimmed.startsWith("//")) {
                        commentLines++;
                        isCommentLine = true;
                    } else if (trimmed.startsWith("/*")) {
                        commentLines++;
                        isCommentLine = true;
                        inMultiLineComment = true;
                    } else if (trimmed.endsWith("*/")) {
                        commentLines++;
                        isCommentLine = true;
                        inMultiLineComment = false;
                    } else if (inMultiLineComment) {
                        commentLines++;
                        isCommentLine = true;
                    }
                    break;
                case UNKNOWN:
                    // Default comment detection for unknown languages
                    if (trimmed.startsWith("//") || trimmed.startsWith("#")) {
                        commentLines++;
                        isCommentLine = true;
                    }
                    break;
            }

            if (isCommentLine) continue;

            // Import/Include detection
            switch (language) {
                case JAVA:
                    if (trimmed.startsWith("import ")) importCount++;
                    break;
                case PYTHON:
                    if (trimmed.startsWith("import ") || trimmed.startsWith("from ")) importCount++;
                    break;
                case C:
                case CPP:
                    if (trimmed.startsWith("#include")) importCount++;
                    break;
                case UNKNOWN:
                    // Try to detect common import patterns
                    if (trimmed.startsWith("import ") || trimmed.startsWith("from ") || trimmed.startsWith("#include")) {
                        importCount++;
                    }
                    break;
            }

            // Variable detection (language-specific)
            switch (language) {
                case JAVA:
                    if (trimmed.matches(".*\\b(String|int|double|float|boolean|char|long|byte|short|var)\\s+\\w+\\s*=.*;")) {
                        variableCount++;
                    }
                    break;
                case PYTHON:
                    // Python variables: name = value
                    if (trimmed.matches("^\\s*\\w+\\s*=.*") && 
                        !trimmed.contains("def ") && 
                        !trimmed.contains("class ") &&
                        !trimmed.contains("if ") &&
                        !trimmed.contains("for ") &&
                        !trimmed.contains("while ")) {
                        variableCount++;
                    }
                    break;
                case C:
                case CPP:
                    // C/C++ variables: type name = value;
                    if (trimmed.matches(".*\\b(int|float|double|char|void|bool|string|auto)\\s+\\w+\\s*=.*;")) {
                        variableCount++;
                    }
                    break;
                case UNKNOWN:
                    // Generic variable detection
                    if (trimmed.matches(".*\\w+\\s*=.*")) {
                        variableCount++;
                    }
                    break;
            }

            // Inheritance detection
            switch (language) {
                case JAVA:
                    if (trimmed.contains("extends ") || trimmed.contains("implements ")) {
                        inheritanceCount++;
                    }
                    break;
                case PYTHON:
                    if (trimmed.matches(".*class\\s+\\w+\\s*\\(.*\\):.*")) {
                        inheritanceCount++;
                    }
                    break;
                case CPP:
                    if (trimmed.contains(": public ") || trimmed.contains(": private ") || 
                        trimmed.contains(": protected ") || trimmed.contains(": virtual ")) {
                        inheritanceCount++;
                    }
                    break;
                case C:
                case UNKNOWN:
                    // C doesn't support inheritance, UNKNOWN handled as no inheritance
                    break;
            }

            // Encapsulation detection
            switch (language) {
                case JAVA:
                case CPP:
                    if (trimmed.contains("private ") || 
                        trimmed.contains("public ") || 
                        trimmed.contains("protected ")) {
                        encapsulationCount++;
                    }
                    break;
                case PYTHON:
                    // Python uses naming conventions: _private, __private
                    if (trimmed.matches(".*\\b__\\w+|\\b_\\w+.*") && 
                        (trimmed.contains("def ") || trimmed.contains("="))) {
                        encapsulationCount++;
                    }
                    break;
                case C:
                case UNKNOWN:
                    // C doesn't support encapsulation, UNKNOWN handled as no encapsulation
                    break;
            }

            // Override detection
            switch (language) {
                case JAVA:
                    if (trimmed.contains("@Override")) overrideMethods++;
                    break;
                case PYTHON:
                    // Python doesn't have explicit override, but we can check for super()
                    if (trimmed.contains("super().")) overrideMethods++;
                    break;
                case CPP:
                    if (trimmed.contains("override") || trimmed.contains("virtual ")) {
                        overrideMethods++;
                    }
                    break;
                case C:
                case UNKNOWN:
                    // C doesn't support override, UNKNOWN handled as no override
                    break;
            }

            // Method/Function detection (for overload detection)
            switch (language) {
                case JAVA:
                case CPP:
                    if (trimmed.matches(".*\\w+\\s*\\([^)]*\\)\\s*\\{.*")) {
                        overloadedMethods++;
                    }
                    break;
                case PYTHON:
                    if (trimmed.matches(".*def\\s+\\w+\\s*\\(.*\\):.*")) {
                        overloadedMethods++;
                    }
                    break;
                case C:
                    if (trimmed.matches(".*\\w+\\s*\\([^)]*\\)\\s*\\{.*")) {
                        overloadedMethods++;
                    }
                    break;
                case UNKNOWN:
                    // Generic function detection
                    if (trimmed.matches(".*\\w+\\s*\\(.*\\)\\s*[\\{:].*")) {
                        overloadedMethods++;
                    }
                    break;
            }

            // Exception handling
            switch (language) {
                case JAVA:
                case CPP:
                    if (trimmed.contains("try")) tryCount++;
                    if (trimmed.contains("catch")) catchCount++;
                    if (trimmed.contains("finally")) finallyCount++;
                    break;
                case PYTHON:
                    if (trimmed.startsWith("try:") || trimmed.contains("try:")) tryCount++;
                    if (trimmed.startsWith("except") || trimmed.contains("except ")) catchCount++;
                    if (trimmed.startsWith("finally:") || trimmed.contains("finally:")) finallyCount++;
                    break;
                case C:
                case UNKNOWN:
                    // C has limited exception handling, UNKNOWN handled as no exception handling
                    break;
            }
        }

        // ===== COMPLEXITY CALCULATION (0-100%) =====
        int complexityFactors = 0;
        int maxComplexityPoints = 0;

        // Exception handling complexity (max 30 points)
        complexityFactors += (tryCount * 10) + (catchCount * 10) + (finallyCount * 5);
        maxComplexityPoints += 30;

        // OOP complexity (max 40 points) - adjusted for non-OOP languages
        if (language == Language.C) {
            // C doesn't have OOP, so reduce weight
            complexityFactors += (overloadedMethods * 2);
            maxComplexityPoints += 20;
        } else {
            complexityFactors += (inheritanceCount * 5) + (overrideMethods * 5) + (overloadedMethods * 3);
            maxComplexityPoints += 40;
        }

        // Code structure complexity (max 30 points)
        int codeLines = totalLines - blankLines - commentLines;
        if (codeLines > 100) complexityFactors += 30;
        else if (codeLines > 50) complexityFactors += 20;
        else if (codeLines > 20) complexityFactors += 10;
        maxComplexityPoints += 30;

        // Calculate percentage and cap at 100
        double complexityPercentage = maxComplexityPoints > 0 
            ? Math.min(100.0, (complexityFactors * 100.0) / maxComplexityPoints)
            : 0.0;

        // ===== CHARACTER ANALYSIS =====
        int vowels = 0, consonants = 0, specialChars = 0;

        for (char c : content.toCharArray()) {
            if (Character.isAlphabetic(c)) {
                if ("AEIOUaeiou".indexOf(c) >= 0)
                    vowels++;
                else
                    consonants++;
            } else if (!Character.isWhitespace(c) && !Character.isDigit(c)) {
                specialChars++;
            }
        }

        // ===== OOPS SCORE CALCULATION (0-100%) =====
        // Adjusted for different languages
        final int MAX_INHERITANCE = 5;
        final int MAX_ENCAPSULATION = 20;
        final int MAX_OVERRIDE = 10;
        final int MAX_OVERLOAD = 10;

        double inheritanceScore = Math.min(100, (inheritanceCount * 100.0) / MAX_INHERITANCE);
        double encapsulationScore = Math.min(100, (encapsulationCount * 100.0) / MAX_ENCAPSULATION);
        double overrideScore = Math.min(100, (overrideMethods * 100.0) / MAX_OVERRIDE);
        double overloadScore = Math.min(100, (overloadedMethods * 100.0) / MAX_OVERLOAD);

        // For C language, OOPS score should be lower (no OOP support)
        double oopsScore;
        if (language == Language.C) {
            // C doesn't support OOP, so score is based only on function overloading
            oopsScore = overloadScore * 0.5; // Max 50% for C
        } else {
            // Weighted average for OOP languages
            oopsScore = (inheritanceScore * 0.30)
                     + (encapsulationScore * 0.40)
                     + (overrideScore * 0.15)
                     + (overloadScore * 0.15);
        }

        // Ensure it's capped at 100
        oopsScore = Math.min(100.0, Math.max(0.0, oopsScore));

        // ===== RETURN =====
        return new FileMetrics(
                fileName,
                totalLines,
                blankLines,
                commentLines,
                importCount,
                variableCount,
                inheritanceCount,
                encapsulationCount,
                overrideMethods,
                overloadedMethods,
                complexityPercentage,
                tryCount,
                catchCount,
                finallyCount,
                vowels,
                consonants,
                specialChars,
                (int) Math.round(oopsScore),
                content.length()
        );
    }

    /**
     * Detects programming language from file extension
     */
    private Language detectLanguage(String fileName) {
        if (fileName == null) return Language.UNKNOWN;
        
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".java")) {
            return Language.JAVA;
        } else if (lowerName.endsWith(".py")) {
            return Language.PYTHON;
        } else if (lowerName.endsWith(".cpp") || lowerName.endsWith(".cxx") || 
                   lowerName.endsWith(".cc") || lowerName.endsWith(".hpp")) {
            return Language.CPP;
        } else if (lowerName.endsWith(".c") || lowerName.endsWith(".h")) {
            return Language.C;
        }
        return Language.UNKNOWN;
    }
}
