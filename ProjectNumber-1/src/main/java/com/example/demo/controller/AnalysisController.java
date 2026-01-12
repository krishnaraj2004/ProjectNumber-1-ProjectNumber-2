package com.example.demo.controller;

import com.example.demo.model.FileMetrics;
import com.example.demo.model.History;
import com.example.demo.model.User;
import com.example.demo.service.AnalyzerService;
import com.example.demo.service.HistoryService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.BaseColor;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for analysis operations.
 */

@Controller
public class AnalysisController {

    @Autowired
    private AnalyzerService analyzerService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private UserService userService;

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

    // ================= UPLOAD & ANALYZE =================
    @PostMapping("/upload")
    public String uploadFiles(@RequestParam("files") MultipartFile[] files,
                              Model model,
                              HttpSession session) throws IOException {

        if (files == null || files.length == 0) {
            model.addAttribute("message", "Please upload at least one file");
            model.addAttribute("error", "No files selected");
            return "upload";
        }

        List<FileMetrics> results = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int processedFiles = 0;
        int skippedFiles = 0;

        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                skippedFiles++;
                continue;
            }

            try {
                // Check file size (10MB limit as per application.properties)
                if (file.getSize() > 10 * 1024 * 1024) {
                    errors.add("File '" + file.getOriginalFilename() + "' exceeds 10MB limit");
                    skippedFiles++;
                    continue;
                }

                // Read file content with UTF-8 encoding (fallback to default if needed)
                String content;
                try {
                    content = new String(file.getBytes(), "UTF-8");
                } catch (Exception e) {
                    // Fallback to default encoding
                    content = new String(file.getBytes());
                }

                // Validate file extension
                String fileName = file.getOriginalFilename();
                if (fileName == null || fileName.trim().isEmpty()) {
                    errors.add("Skipped file with empty name");
                    skippedFiles++;
                    continue;
                }

                // Analyze the file
                FileMetrics metrics = analyzerService.analyze(fileName, content);
                results.add(metrics);
                processedFiles++;

            } catch (Exception e) {
                errors.add("Error processing file '" + file.getOriginalFilename() + "': " + e.getMessage());
                skippedFiles++;
            }
        }

        // Check if we have any valid results
        if (results.isEmpty()) {
            model.addAttribute("message", "No valid files could be processed. " + 
                (errors.isEmpty() ? "Please upload valid source code files." : String.join("; ", errors)));
            model.addAttribute("error", "No files processed");
            return "upload";
        }

        // ✅ Store in model + session
        model.addAttribute("results", results);
        session.setAttribute("results", results);

        // KPI
        model.addAttribute("totalFiles", results.size());

        int totalLines = results.stream()
                .mapToInt(FileMetrics::getTotalLines)
                .sum();
        model.addAttribute("totalLines", totalLines);

        double avgComplexity = results.stream()
                .mapToDouble(FileMetrics::getComplexityPercentage)
                .average().orElse(0);
        model.addAttribute("averageComplexity", avgComplexity);

        int avgOopsScore = (int) results.stream()
                .mapToInt(FileMetrics::getOopsScore)
                .average()
                .orElse(0);
        model.addAttribute("avgOopsScore", avgOopsScore);

        // CODE MIX
        int codeLines = 0, commentLines = 0, blankLines = 0;

        for (FileMetrics fm : results) {
            commentLines += fm.getCommentLines();
            blankLines += fm.getBlankLines();
            codeLines += fm.getTotalLines()
                    - fm.getCommentLines()
                    - fm.getBlankLines();
        }

        model.addAttribute("codeLines", codeLines);
        model.addAttribute("commentLines", commentLines);
        model.addAttribute("blankLines", blankLines);

        // Add processing statistics
        model.addAttribute("processedFiles", processedFiles);
        model.addAttribute("skippedFiles", skippedFiles);
        if (!errors.isEmpty()) {
            model.addAttribute("processingErrors", errors);
        }
        
        // Load history for display
        @SuppressWarnings("unchecked")
        java.util.List<java.util.Map<String, Object>> history = 
            (java.util.List<java.util.Map<String, Object>>) session.getAttribute("analysisHistory");
        
        if (history != null && !history.isEmpty()) {
            // Pass history to model (limit to last 20 for performance)
            java.util.List<java.util.Map<String, Object>> recentHistory = history.stream()
                .limit(20)
                .collect(java.util.stream.Collectors.toList());
            model.addAttribute("analysisHistory", recentHistory);
            model.addAttribute("historyCount", recentHistory.size());
        } else {
            model.addAttribute("analysisHistory", new java.util.ArrayList<>());
            model.addAttribute("historyCount", 0);
        }

        return "result";
    }

    @GetMapping("/download-pdf")
    public void downloadPdf(HttpServletResponse response,
                            HttpSession session) throws Exception {

        @SuppressWarnings("unchecked")
        List<FileMetrics> results =
                (List<FileMetrics>) session.getAttribute("results");

        // ✅ SAFETY CHECK
        if (results == null || results.isEmpty()) {
            response.sendRedirect("/upload");
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=analysis_report.pdf"
        );

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // ===== TITLE =====
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Code Analysis Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // ===== TABLE =====
        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        String[] headers = {
            "File",
            "Lines",
            "Code",
            "Comments",
            "Blanks",
            "Imports",
            "Variables",
            "Inheritance",
            "Complexity %",
            "OOPS %"
        };

        Font headFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);

        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        Font dataFont = new Font(Font.FontFamily.HELVETICA, 9);

        for (FileMetrics fm : results) {
            table.addCell(new Phrase(fm.getFileName(), dataFont));
            table.addCell(String.valueOf(fm.getTotalLines()));
            table.addCell(String.valueOf(
                    fm.getTotalLines() - fm.getCommentLines() - fm.getBlankLines()));
            table.addCell(String.valueOf(fm.getCommentLines()));
            table.addCell(String.valueOf(fm.getBlankLines()));
            table.addCell(String.valueOf(fm.getImportCount()));
            table.addCell(String.valueOf(fm.getVariableCount()));
            table.addCell(String.valueOf(fm.getInheritanceCount()));
            table.addCell(String.format("%.2f", fm.getComplexityPercentage()));
            table.addCell(String.valueOf(fm.getOopsScore()));
        }

        document.add(table);
        document.close();
    }
    
    /**
     * API endpoint to get analysis history (for AJAX call from result page)
     */
    @GetMapping("/api/history")
    @org.springframework.web.bind.annotation.ResponseBody
    public org.springframework.http.ResponseEntity<?> getHistoryApi(HttpSession session) {
        try {
            // Simple session-based history storage
            @SuppressWarnings("unchecked")
            java.util.List<java.util.Map<String, Object>> history = 
                (java.util.List<java.util.Map<String, Object>>) session.getAttribute("analysisHistory");
            
            if (history == null || history.isEmpty()) {
                return org.springframework.http.ResponseEntity.ok().body(new java.util.ArrayList<>());
            }
            
            // Return last 10 analyses (most recent first)
            java.util.List<java.util.Map<String, Object>> recentHistory = history.stream()
                .limit(10)
                .collect(java.util.stream.Collectors.toList());
            
            return org.springframework.http.ResponseEntity.ok()
                .header("Content-Type", "application/json")
                .body(recentHistory);
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.status(500)
                .body(java.util.Collections.singletonMap("error", "Failed to load history: " + e.getMessage()));
        }
    }
    
    /**
     * Save current analysis to database history.
     */
    @PostMapping("/save-to-history")
    public String saveToHistory(@RequestParam(value = "analysisName", required = false) String analysisName,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        @SuppressWarnings("unchecked")
        List<FileMetrics> results = (List<FileMetrics>) session.getAttribute("results");
        
        if (results == null || results.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No analysis results to save");
            return "redirect:/upload";
        }
        
        Optional<User> userOpt = getCurrentUser(session);
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please log in to save history");
            return "redirect:/login";
        }
        
        try {
            User user = userOpt.get();
            History savedHistory = historyService.saveAnalysisHistory(user, analysisName, results);
            
            redirectAttributes.addFlashAttribute("success", "Analysis saved to history successfully!");
            return "redirect:/result-success";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save analysis: " + e.getMessage());
            return "redirect:/result-success";
        }
    }
    
    /**
     * Redirect handler to show result page with success/error messages
     */
    @GetMapping("/result-success")
    public String resultSuccess(Model model, HttpSession session) {
        // Get results from session
        @SuppressWarnings("unchecked")
        List<FileMetrics> results = (List<FileMetrics>) session.getAttribute("results");
        
        if (results == null || results.isEmpty()) {
            return "redirect:/upload";
        }
        
        // Add results to model
        model.addAttribute("results", results);
        model.addAttribute("totalFiles", results.size());
        
        int totalLines = results.stream().mapToInt(FileMetrics::getTotalLines).sum();
        model.addAttribute("totalLines", totalLines);
        
        double avgComplexity = results.stream()
            .mapToDouble(FileMetrics::getComplexityPercentage)
            .average().orElse(0);
        model.addAttribute("averageComplexity", avgComplexity);
        
        int avgOopsScore = (int) results.stream()
            .mapToInt(FileMetrics::getOopsScore)
            .average().orElse(0);
        model.addAttribute("avgOopsScore", avgOopsScore);
        
        // Code mix
        int codeLines = 0, commentLines = 0, blankLines = 0;
        for (FileMetrics fm : results) {
            commentLines += fm.getCommentLines();
            blankLines += fm.getBlankLines();
            codeLines += fm.getTotalLines() - fm.getCommentLines() - fm.getBlankLines();
        }
        model.addAttribute("codeLines", codeLines);
        model.addAttribute("commentLines", commentLines);
        model.addAttribute("blankLines", blankLines);
        
        // Load history for display
        @SuppressWarnings("unchecked")
        java.util.List<java.util.Map<String, Object>> history = 
            (java.util.List<java.util.Map<String, Object>>) session.getAttribute("analysisHistory");
        
        if (history != null && !history.isEmpty()) {
            java.util.List<java.util.Map<String, Object>> recentHistory = history.stream()
                .limit(20)
                .collect(java.util.stream.Collectors.toList());
            model.addAttribute("analysisHistory", recentHistory);
            model.addAttribute("historyCount", recentHistory.size());
        } else {
            model.addAttribute("analysisHistory", new java.util.ArrayList<>());
            model.addAttribute("historyCount", 0);
        }
        
        // Check for save messages
        String saveSuccess = (String) session.getAttribute("saveSuccess");
        String saveError = (String) session.getAttribute("saveError");
        
        if (saveSuccess != null) {
            model.addAttribute("success", saveSuccess);
            session.removeAttribute("saveSuccess");
        }
        if (saveError != null) {
            model.addAttribute("error", saveError);
            session.removeAttribute("saveError");
        }
        
        return "result";
    }
    

}
