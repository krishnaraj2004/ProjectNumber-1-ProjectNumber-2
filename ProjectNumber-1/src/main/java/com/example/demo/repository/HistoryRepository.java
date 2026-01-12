package com.example.demo.repository;

import com.example.demo.model.History;
import com.example.demo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for History entity.
 * Provides pagination and search functionality.
 */
@Repository
public interface HistoryRepository extends JpaRepository<History, Long> {

    /**
     * Find all history entries for a specific user with pagination.
     * Results are ordered by creation date descending (newest first).
     */
    Page<History> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    /**
     * Search history entries by user and analysis name (case-insensitive).
     * Results are ordered by creation date descending (newest first).
     */
    @Query("SELECT h FROM History h WHERE h.user = :user " +
           "AND LOWER(h.analysisName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "ORDER BY h.createdAt DESC")
    Page<History> findByUserAndAnalysisNameContainingIgnoreCase(
            @Param("user") User user,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    /**
     * Count all history entries for a specific user.
     */
    long countByUser(User user);

    /**
     * Delete all history entries for a specific user.
     */
    void deleteByUser(User user);

    /**
     * Find a history entry by ID and user (for security - ensures user can only delete their own history).
     */
    List<History> findByIdAndUser(Long id, User user);
}
