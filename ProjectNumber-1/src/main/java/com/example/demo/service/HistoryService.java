package com.example.demo.service;

import com.example.demo.model.FileMetrics;
import com.example.demo.model.History;
import com.example.demo.model.User;
import com.example.demo.repository.HistoryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for History operations.
 * Provides business logic for CRUD operations, pagination, and search.
 */
@Service
public class HistoryService {

    @Autowired
    private HistoryRepository historyRepository;

    private final ObjectMapper objectMapper;

    // Constructor injection - Spring Boot auto-configures ObjectMapper as a bean
    @Autowired
    public HistoryService(HistoryRepository historyRepository, ObjectMapper objectMapper) {
        this.historyRepository = historyRepository;
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
    }

    // Fallback constructor if ObjectMapper is not available (shouldn't happen with Spring Boot)
    public HistoryService(HistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Save analysis results to history for a user.
     * 
     * @param user The user who performed the analysis
     * @param analysisName Name/label for this analysis
     * @param results List of FileMetrics from the analysis
     * @return The saved History entity
     */
    @Transactional
    public History saveAnalysisHistory(User user, String analysisName, List<FileMetrics> results) {
        if (results == null || results.isEmpty()) {
            throw new IllegalArgumentException("Analysis results cannot be null or empty");
        }

        // Calculate aggregated metrics
        int totalFiles = results.size();
        int totalLines = results.stream().mapToInt(FileMetrics::getTotalLines).sum();
        int codeLines = 0;
        int commentLines = 0;
        int blankLines = 0;

        for (FileMetrics fm : results) {
            commentLines += fm.getCommentLines();
            blankLines += fm.getBlankLines();
            codeLines += fm.getTotalLines() - fm.getCommentLines() - fm.getBlankLines();
        }

        double avgComplexity = results.stream()
                .mapToDouble(FileMetrics::getComplexityPercentage)
                .average()
                .orElse(0.0);

        int avgOopsScore = (int) results.stream()
                .mapToInt(FileMetrics::getOopsScore)
                .average()
                .orElse(0);

        // Convert results to JSON for storage
        String resultsJson = null;
        try {
            resultsJson = objectMapper.writeValueAsString(results);
        } catch (JsonProcessingException e) {
            // Log error but continue without storing detailed results
            System.err.println("Error serializing analysis results to JSON: " + e.getMessage());
        }

        // Create history entry
        History historyEntry = new History();
        historyEntry.setUser(user);
        historyEntry.setAnalysisName(analysisName != null && !analysisName.trim().isEmpty() 
                ? analysisName 
                : "Analysis - " + java.time.LocalDateTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        historyEntry.setTotalFiles(totalFiles);
        historyEntry.setTotalLines(totalLines);
        historyEntry.setCodeLines(codeLines);
        historyEntry.setCommentLines(commentLines);
        historyEntry.setBlankLines(blankLines);
        historyEntry.setAverageComplexity(avgComplexity);
        historyEntry.setAverageOopsScore(avgOopsScore);
        historyEntry.setAnalysisResultsJson(resultsJson);

        return historyRepository.save(historyEntry);
    }

    /**
     * Get paginated history for a user, optionally filtered by search term.
     * 
     * @param user The user whose history to retrieve
     * @param page Zero-based page index
     * @param size Page size
     * @param searchTerm Optional search term to filter by analysis name
     * @return Page of History entities
     */
    public Page<History> getUserHistory(User user, int page, int size, String searchTerm) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            return historyRepository.findByUserAndAnalysisNameContainingIgnoreCase(
                    user, searchTerm.trim(), pageable);
        } else {
            return historyRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        }
    }

    /**
     * Get total count of history entries for a user.
     * 
     * @param user The user
     * @return Total count
     */
    public long getUserHistoryCount(User user) {
        return historyRepository.countByUser(user);
    }

    /**
     * Delete a specific history entry if it belongs to the user.
     * 
     * @param historyId The ID of the history entry to delete
     * @param user The user (for security verification)
     * @return true if deleted, false if not found or doesn't belong to user
     */
    @Transactional
    public boolean deleteHistory(Long historyId, User user) {
        if (historyId == null || user == null) {
            return false;
        }
        List<History> historyList = historyRepository.findByIdAndUser(historyId, user);
        if (historyList.isEmpty()) {
            return false;
        }
        // Delete the entity - we know it exists and belongs to the user
        History historyToDelete = historyList.get(0);
        Long idToDelete = historyToDelete.getId();
        if (idToDelete != null) {
            historyRepository.deleteById(idToDelete);
            return true;
        }
        return false;
    }

    /**
     * Delete all history entries for a user.
     * 
     * @param user The user whose history to delete
     * @return Number of entries deleted
     */
    @Transactional
    public long deleteAllUserHistory(User user) {
        long count = historyRepository.countByUser(user);
        historyRepository.deleteByUser(user);
        return count;
    }

    /**
     * Get a specific history entry if it belongs to the user.
     * 
     * @param historyId The ID of the history entry
     * @param user The user (for security verification)
     * @return The History entity if found and belongs to user, null otherwise
     */
    public History getHistoryById(Long historyId, User user) {
        List<History> historyList = historyRepository.findByIdAndUser(historyId, user);
        return historyList.isEmpty() ? null : historyList.get(0);
    }

    /**
     * Deserialize stored JSON results back to FileMetrics list.
     * 
     * @param history The history entry containing JSON results
     * @return List of FileMetrics, or empty list if deserialization fails
     */
    public List<FileMetrics> getAnalysisResults(History history) {
        if (history.getAnalysisResultsJson() == null || history.getAnalysisResultsJson().isEmpty()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(
                    history.getAnalysisResultsJson(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, FileMetrics.class)
            );
        } catch (JsonProcessingException e) {
            System.err.println("Error deserializing analysis results from JSON: " + e.getMessage());
            return List.of();
        }
    }
}
