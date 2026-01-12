package com.example.demo.controller;

import com.example.demo.model.History;
import com.example.demo.model.User;
import com.example.demo.service.HistoryService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

/**
 * Controller for History management.
 * Provides endpoints for viewing, searching, and deleting history entries.
 */
@Controller
@RequestMapping("/history")
public class HistoryController {

    @Autowired
    private HistoryService historyService;

    @Autowired
    private UserService userService;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final String USER_SESSION_KEY = "userEmail";

    /**
     * Get the current user from session.
     * 
     * @param session HTTP session
     * @return Optional User if logged in
     */
    private Optional<User> getCurrentUser(HttpSession session) {
        String userEmail = (String) session.getAttribute(USER_SESSION_KEY);
        if (userEmail == null) {
            return Optional.empty();
        }
        return userService.getUserByEmail(userEmail);
    }

    /**
     * Display history page with pagination and search.
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @param search Search term for filtering by analysis name
     * @param model Model for view
     * @param session HTTP session
     * @return History page template
     */
    @GetMapping
    public String historyPage(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "" + DEFAULT_PAGE_SIZE) int size,
            @RequestParam(value = "search", required = false) String search,
            Model model,
            HttpSession session) {

        Optional<User> userOpt = getCurrentUser(session);
        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Please log in to view history");
            return "redirect:/login";
        }

        User user = userOpt.get();

        // Validate page size
        if (size < 1 || size > 100) {
            size = DEFAULT_PAGE_SIZE;
        }

        // Get paginated history
        Page<History> historyPageResult = historyService.getUserHistory(user, page, size, search);

        // Add to model
        model.addAttribute("historyPage", historyPageResult);
        model.addAttribute("historyList", historyPageResult.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", historyPageResult.getTotalPages());
        model.addAttribute("totalElements", historyPageResult.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("searchTerm", search != null ? search : "");
        model.addAttribute("hasPrevious", historyPageResult.hasPrevious());
        model.addAttribute("hasNext", historyPageResult.hasNext());
        model.addAttribute("isFirst", historyPageResult.isFirst());
        model.addAttribute("isLast", historyPageResult.isLast());

        return "history";
    }

    /**
     * Delete a single history entry.
     * 
     * @param id History entry ID
     * @param page Current page number (for redirect)
     * @param search Current search term (for redirect)
     * @param session HTTP session
     * @param redirectAttributes Redirect attributes for flash messages
     * @return Redirect to history page
     */
    @PostMapping("/delete/{id}")
    public String deleteHistory(
            @PathVariable Long id,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "search", required = false) String search,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<User> userOpt = getCurrentUser(session);
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please log in to delete history");
            return "redirect:/login";
        }

        User user = userOpt.get();

        boolean deleted = historyService.deleteHistory(id, user);
        if (deleted) {
            redirectAttributes.addFlashAttribute("success", "History entry deleted successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "History entry not found or you don't have permission to delete it");
        }

        // Redirect with current page and search parameters
        StringBuilder redirectUrl = new StringBuilder("/history?page=").append(page);
        if (search != null && !search.trim().isEmpty()) {
            redirectUrl.append("&search=").append(search);
        }
        return "redirect:" + redirectUrl.toString();
    }

    /**
     * Delete all history entries for the current user.
     * 
     * @param session HTTP session
     * @param redirectAttributes Redirect attributes for flash messages
     * @return Redirect to history page
     */
    @PostMapping("/delete-all")
    public String deleteAllHistory(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Optional<User> userOpt = getCurrentUser(session);
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please log in to delete history");
            return "redirect:/login";
        }

        User user = userOpt.get();

        long deletedCount = historyService.deleteAllUserHistory(user);
        if (deletedCount > 0) {
            redirectAttributes.addFlashAttribute("success", 
                    String.format("Deleted %d history entr%s successfully", deletedCount, deletedCount == 1 ? "y" : "ies"));
        } else {
            redirectAttributes.addFlashAttribute("info", "No history entries to delete");
        }

        return "redirect:/history";
    }
    
    @GetMapping("/search")
    public String searchHistory(
            @RequestParam(value = "search", required = false) String search,
            RedirectAttributes redirectAttributes) {

        StringBuilder redirectUrl = new StringBuilder("/history");
        if (search != null && !search.trim().isEmpty()) {
            redirectUrl.append("?search=").append(search);
        }
        return "redirect:" + redirectUrl.toString();
    }
}
