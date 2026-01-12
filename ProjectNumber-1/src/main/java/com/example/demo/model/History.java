package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing an analysis history entry.
 * Stores analysis results with user-specific data, pagination support, and searchable fields.
 */
@Entity
@Table(name = "analysis_history", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_created_at", columnList = "created_at"),
    @Index(name = "idx_analysis_name", columnList = "analysis_name")
})
public class History {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "analysis_name", nullable = false, length = 255)
    private String analysisName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "total_files", nullable = false)
    private Integer totalFiles;

    @Column(name = "total_lines", nullable = false)
    private Integer totalLines;

    @Column(name = "code_lines", nullable = false)
    private Integer codeLines;

    @Column(name = "comment_lines", nullable = false)
    private Integer commentLines;

    @Column(name = "blank_lines", nullable = false)
    private Integer blankLines;

    @Column(name = "average_complexity", nullable = false)
    private Double averageComplexity;

    @Column(name = "average_oops_score", nullable = false)
    private Integer averageOopsScore;

    /**
     * Store analysis results as JSON string for retrieval.
     * In a production system, consider using a @OneToMany relationship with a separate HistoryDetail entity.
     */
    @Column(name = "analysis_results", columnDefinition = "TEXT")
    private String analysisResultsJson;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // Default constructor
    public History() {
    }

    // Constructor with essential fields
    public History(String analysisName, User user, Integer totalFiles, Integer totalLines,
                   Integer codeLines, Integer commentLines, Integer blankLines,
                   Double averageComplexity, Integer averageOopsScore) {
        this.analysisName = analysisName;
        this.user = user;
        this.totalFiles = totalFiles;
        this.totalLines = totalLines;
        this.codeLines = codeLines;
        this.commentLines = commentLines;
        this.blankLines = blankLines;
        this.averageComplexity = averageComplexity;
        this.averageOopsScore = averageOopsScore;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAnalysisName() {
        return analysisName;
    }

    public void setAnalysisName(String analysisName) {
        this.analysisName = analysisName;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(Integer totalFiles) {
        this.totalFiles = totalFiles;
    }

    public Integer getTotalLines() {
        return totalLines;
    }

    public void setTotalLines(Integer totalLines) {
        this.totalLines = totalLines;
    }

    public Integer getCodeLines() {
        return codeLines;
    }

    public void setCodeLines(Integer codeLines) {
        this.codeLines = codeLines;
    }

    public Integer getCommentLines() {
        return commentLines;
    }

    public void setCommentLines(Integer commentLines) {
        this.commentLines = commentLines;
    }

    public Integer getBlankLines() {
        return blankLines;
    }

    public void setBlankLines(Integer blankLines) {
        this.blankLines = blankLines;
    }

    public Double getAverageComplexity() {
        return averageComplexity;
    }

    public void setAverageComplexity(Double averageComplexity) {
        this.averageComplexity = averageComplexity;
    }

    public Integer getAverageOopsScore() {
        return averageOopsScore;
    }

    public void setAverageOopsScore(Integer averageOopsScore) {
        this.averageOopsScore = averageOopsScore;
    }

    public String getAnalysisResultsJson() {
        return analysisResultsJson;
    }

    public void setAnalysisResultsJson(String analysisResultsJson) {
        this.analysisResultsJson = analysisResultsJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
