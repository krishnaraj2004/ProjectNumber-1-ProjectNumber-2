package com.selenium.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TestResultReporter {
    private static List<TestResult> results = new ArrayList<>();
    
    public static class TestResult {
        private String testName;
        private String status;
        private String errorMessage;
        private long executionTime;
        private String screenshotPath;
        
        public TestResult(String testName, String status, String errorMessage, long executionTime, String screenshotPath) {
            this.testName = testName;
            this.status = status;
            this.errorMessage = errorMessage;
            this.executionTime = executionTime;
            this.screenshotPath = screenshotPath;
        }
        
        public String getTestName() { return testName; }
        public String getStatus() { return status; }
        public String getErrorMessage() { return errorMessage; }
        public long getExecutionTime() { return executionTime; }
        public String getScreenshotPath() { return screenshotPath; }
    }
    
    public static void addResult(String testName, String status, String errorMessage, long executionTime, String screenshotPath) {
        results.add(new TestResult(testName, status, errorMessage, executionTime, screenshotPath));
    }
    
    public static void generateReport() {
        int passCount = 0;
        int failCount = 0;
        long totalTime = 0;
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("                    TEST EXECUTION SUMMARY");
        System.out.println("=".repeat(80));
        System.out.println(String.format("%-50s %-10s %-15s", "TEST CASE", "STATUS", "TIME (ms)"));
        System.out.println("-".repeat(80));
        
        for (TestResult result : results) {
            String statusSymbol = result.getStatus().equals("PASS") ? "✓" : "✗";
            System.out.println(String.format("%-50s %-10s %-15s", 
                result.getTestName(), 
                statusSymbol + " " + result.getStatus(),
                result.getExecutionTime()));
            
            if (result.getStatus().equals("PASS")) {
                passCount++;
            } else {
                failCount++;
                if (result.getErrorMessage() != null && !result.getErrorMessage().isEmpty()) {
                    System.out.println("  Error: " + result.getErrorMessage());
                }
            }
            totalTime += result.getExecutionTime();
        }
        
        System.out.println("-".repeat(80));
        System.out.println(String.format("Total Tests: %d", results.size()));
        System.out.println(String.format("PASSED: %d", passCount));
        System.out.println(String.format("FAILED: %d", failCount));
        System.out.println(String.format("Total Execution Time: %d ms", totalTime));
        System.out.println("=".repeat(80));
        
        // Write to text file
        try {
            FileWriter writer = new FileWriter("test-results.txt");
            writer.write("TEST EXECUTION REPORT\n");
            writer.write("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
            writer.write("=".repeat(80) + "\n\n");
            
            for (TestResult result : results) {
                writer.write(String.format("%-50s %-10s %-15s\n", 
                    result.getTestName(), 
                    result.getStatus(),
                    result.getExecutionTime() + " ms"));
                if (result.getStatus().equals("FAIL") && result.getErrorMessage() != null) {
                    writer.write("  Error: " + result.getErrorMessage() + "\n");
                }
            }
            
            writer.write("\n" + "=".repeat(80) + "\n");
            writer.write(String.format("Total Tests: %d\n", results.size()));
            writer.write(String.format("PASSED: %d\n", passCount));
            writer.write(String.format("FAILED: %d\n", failCount));
            writer.write(String.format("Total Execution Time: %d ms\n", totalTime));
            writer.close();
            
            System.out.println("\nDetailed report saved to: test-results.txt");
        } catch (IOException e) {
            System.err.println("Error writing report file: " + e.getMessage());
        }
        
        // Generate HTML report
        generateHTMLReport(passCount, failCount, totalTime);
    }
    
    private static void generateHTMLReport(int passCount, int failCount, long totalTime) {
        StringBuilder htmlContent = new StringBuilder();
        try {
            FileWriter htmlWriter = new FileWriter("test-results.html");
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            double passPercentage = results.size() > 0 ? (passCount * 100.0 / results.size()) : 0;
            
            // Helper method to write to both file and StringBuilder
            java.util.function.Consumer<String> writeLine = (line) -> {
                try {
                    htmlWriter.write(line + "\n");
                    htmlContent.append(line).append("\n");
                } catch (IOException e) {
                    System.err.println("Error writing HTML: " + e.getMessage());
                }
            };
            
            writeLine.accept("<!DOCTYPE html>");
            writeLine.accept("<html lang='en'>");
            writeLine.accept("<head>");
            writeLine.accept("    <meta charset='UTF-8'>");
            writeLine.accept("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            writeLine.accept("    <title>Selenium Test Results</title>");
            writeLine.accept("    <style>");
            writeLine.accept("        * { margin: 0; padding: 0; box-sizing: border-box; }");
            writeLine.accept("        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 20px; min-height: 100vh; }");
            writeLine.accept("        .container { max-width: 1200px; margin: 0 auto; background: white; border-radius: 15px; box-shadow: 0 10px 40px rgba(0,0,0,0.2); overflow: hidden; }");
            writeLine.accept("        .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; }");
            writeLine.accept("        .header h1 { font-size: 2.5em; margin-bottom: 10px; }");
            writeLine.accept("        .header p { font-size: 1.1em; opacity: 0.9; }");
            writeLine.accept("        .summary { display: flex; justify-content: space-around; padding: 30px; background: #f8f9fa; border-bottom: 2px solid #dee2e6; }");
            writeLine.accept("        .summary-card { text-align: center; padding: 20px; border-radius: 10px; min-width: 200px; }");
            writeLine.accept("        .summary-card.total { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: white; }");
            writeLine.accept("        .summary-card.pass { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: white; }");
            writeLine.accept("        .summary-card.fail { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); color: white; }");
            writeLine.accept("        .summary-card h2 { font-size: 3em; margin-bottom: 10px; }");
            writeLine.accept("        .summary-card p { font-size: 1.2em; font-weight: 600; }");
            writeLine.accept("        .content { padding: 30px; }");
            writeLine.accept("        .test-table { width: 100%; border-collapse: collapse; margin-top: 20px; }");
            writeLine.accept("        .test-table th { background: #343a40; color: white; padding: 15px; text-align: left; font-weight: 600; }");
            writeLine.accept("        .test-table td { padding: 12px 15px; border-bottom: 1px solid #dee2e6; }");
            writeLine.accept("        .test-table tr:hover { background: #f8f9fa; }");
            writeLine.accept("        .status-pass { color: #28a745; font-weight: bold; }");
            writeLine.accept("        .status-fail { color: #dc3545; font-weight: bold; }");
            writeLine.accept("        .status-badge { padding: 5px 15px; border-radius: 20px; display: inline-block; font-size: 0.9em; }");
            writeLine.accept("        .badge-pass { background: #d4edda; color: #155724; }");
            writeLine.accept("        .badge-fail { background: #f8d7da; color: #721c24; }");
            writeLine.accept("        .error-message { color: #dc3545; font-size: 0.9em; margin-top: 5px; padding: 8px; background: #f8d7da; border-left: 4px solid #dc3545; border-radius: 4px; }");
            writeLine.accept("        .footer { background: #343a40; color: white; padding: 20px; text-align: center; }");
            writeLine.accept("        .progress-bar { width: 100%; height: 30px; background: #e9ecef; border-radius: 15px; overflow: hidden; margin: 20px 0; }");
            writeLine.accept("        .progress-fill { height: 100%; background: linear-gradient(90deg, #43e97b 0%, #38f9d7 100%); transition: width 0.3s ease; display: flex; align-items: center; justify-content: center; color: white; font-weight: bold; }");
            writeLine.accept("        .screenshot-thumb { max-width: 150px; max-height: 100px; cursor: pointer; border: 2px solid #ddd; border-radius: 5px; transition: transform 0.2s, box-shadow 0.2s; }");
            writeLine.accept("        .screenshot-thumb:hover { transform: scale(1.1); box-shadow: 0 4px 8px rgba(0,0,0,0.3); }");
            writeLine.accept("        .screenshot-viewer { display: none; position: fixed; z-index: 9999; left: 0; top: 0; width: 100%; height: 100%; background-color: rgba(0,0,0,0.9); }");
            writeLine.accept("        .screenshot-viewer-content { margin: auto; display: block; width: 90%; max-width: 1200px; margin-top: 50px; }");
            writeLine.accept("        .screenshot-viewer-close { position: absolute; top: 15px; right: 35px; color: #f1f1f1; font-size: 40px; font-weight: bold; cursor: pointer; }");
            writeLine.accept("        .screenshot-viewer-close:hover { color: #bbb; }");
            writeLine.accept("        .no-screenshot { color: #999; font-style: italic; }");
            writeLine.accept("        .screenshot-column { display: none; }");
            writeLine.accept("        .screenshot-column.show { display: table-cell; }");
            writeLine.accept("        .btn-screenshot { padding: 12px 30px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border: none; border-radius: 25px; font-size: 1em; font-weight: 600; cursor: pointer; margin: 10px 0 20px 0; transition: all 0.3s ease; box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4); }");
            writeLine.accept("        .btn-screenshot:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6); }");
            writeLine.accept("        .btn-screenshot:active { transform: translateY(0); }");
            writeLine.accept("        .btn-view { padding: 8px 20px; background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); color: white; border: none; border-radius: 20px; font-size: 0.9em; font-weight: 600; cursor: pointer; transition: all 0.3s ease; box-shadow: 0 2px 8px rgba(67, 233, 123, 0.3); }");
            writeLine.accept("        .btn-view:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(67, 233, 123, 0.5); background: linear-gradient(135deg, #38f9d7 0%, #43e97b 100%); }");
            writeLine.accept("        .btn-view:active { transform: translateY(0); }");
            writeLine.accept("        .btn-view:disabled { background: #ccc; cursor: not-allowed; opacity: 0.6; }");
            writeLine.accept("        .controls { display: flex; gap: 15px; margin: 20px 0; flex-wrap: wrap; align-items: center; }");
            writeLine.accept("        .search-box { flex: 1; min-width: 250px; padding: 12px 20px; border: 2px solid #ddd; border-radius: 25px; font-size: 1em; transition: border-color 0.3s; }");
            writeLine.accept("        .search-box:focus { outline: none; border-color: #667eea; }");
            writeLine.accept("        .filter-buttons { display: flex; gap: 10px; }");
            writeLine.accept("        .btn-filter { padding: 10px 20px; border: 2px solid #667eea; background: white; color: #667eea; border-radius: 20px; cursor: pointer; font-weight: 600; transition: all 0.3s; }");
            writeLine.accept("        .btn-filter.active { background: #667eea; color: white; }");
            writeLine.accept("        .btn-filter:hover { transform: translateY(-2px); box-shadow: 0 4px 8px rgba(102, 126, 234, 0.3); }");
            writeLine.accept("        .sort-buttons { display: flex; gap: 10px; }");
            writeLine.accept("        .btn-sort { padding: 10px 15px; border: 2px solid #38f9d7; background: white; color: #38f9d7; border-radius: 20px; cursor: pointer; font-size: 0.9em; transition: all 0.3s; }");
            writeLine.accept("        .btn-sort:hover { background: #38f9d7; color: white; }");
            writeLine.accept("        .btn-export { padding: 10px 20px; background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); color: white; border: none; border-radius: 20px; cursor: pointer; font-weight: 600; transition: all 0.3s; }");
            writeLine.accept("        .btn-export:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(250, 112, 154, 0.4); }");
            writeLine.accept("        .stats-section { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin: 30px 0; }");
            writeLine.accept("        .stats-box { background: #f8f9fa; padding: 20px; border-radius: 10px; border-left: 4px solid #667eea; }");
            writeLine.accept("        .stats-box h3 { margin-bottom: 15px; color: #343a40; }");
            writeLine.accept("        .stats-item { padding: 10px; background: white; margin: 5px 0; border-radius: 5px; display: flex; justify-content: space-between; }");
            writeLine.accept("        .chart-container { background: white; padding: 20px; border-radius: 10px; margin: 20px 0; }");
            writeLine.accept("        .chart { height: 200px; display: flex; align-items: flex-end; justify-content: space-around; gap: 10px; padding: 20px; }");
            writeLine.accept("        .chart-bar { background: linear-gradient(180deg, #667eea 0%, #764ba2 100%); width: 100%; border-radius: 5px 5px 0 0; position: relative; transition: all 0.3s; }");
            writeLine.accept("        .chart-bar:hover { opacity: 0.8; transform: scaleY(1.05); }");
            writeLine.accept("        .chart-label { text-align: center; margin-top: 10px; font-size: 0.85em; color: #666; }");
            writeLine.accept("        .no-results { text-align: center; padding: 40px; color: #999; font-size: 1.2em; }");
            writeLine.accept("        .test-row { cursor: pointer; }");
            writeLine.accept("        .test-details { display: none; background: #f8f9fa; padding: 15px; }");
            writeLine.accept("        .test-details.show { display: block; }");
            writeLine.accept("        .detail-label { font-weight: 600; color: #667eea; }");
            writeLine.accept("        @media (max-width: 768px) { .stats-section { grid-template-columns: 1fr; } .controls { flex-direction: column; } }");
            writeLine.accept("    </style>");
            writeLine.accept("    <script>");
            writeLine.accept("        function toggleScreenshots() {");
            writeLine.accept("            var columns = document.querySelectorAll('.screenshot-column');");
            writeLine.accept("            var btn = document.getElementById('toggleScreenshotBtn');");
            writeLine.accept("            var isVisible = columns[0].classList.contains('show');");
            writeLine.accept("            columns.forEach(function(col) {");
            writeLine.accept("                if (isVisible) {");
            writeLine.accept("                    col.classList.remove('show');");
            writeLine.accept("                } else {");
            writeLine.accept("                    col.classList.add('show');");
            writeLine.accept("                }");
            writeLine.accept("            });");
            writeLine.accept("            if (isVisible) {");
            writeLine.accept("                btn.textContent = ' Show Screenshots';");
            writeLine.accept("            } else {");
            writeLine.accept("                btn.textContent = ' Hide Screenshots';");
            writeLine.accept("            }");
            writeLine.accept("        }");
            writeLine.accept("        function openScreenshot(imgPath) {");
            writeLine.accept("            if (!imgPath) return;");
            writeLine.accept("            var modal = document.getElementById('screenshotModal');");
            writeLine.accept("            var modalImg = document.getElementById('screenshotImg');");
            writeLine.accept("            modal.style.display = 'block';");
            writeLine.accept("            modalImg.src = imgPath;");
            writeLine.accept("        }");
            writeLine.accept("        function closeScreenshot() {");
            writeLine.accept("            document.getElementById('screenshotModal').style.display = 'none';");
            writeLine.accept("        }");
            writeLine.accept("        window.onclick = function(event) {");
            writeLine.accept("            var modal = document.getElementById('screenshotModal');");
            writeLine.accept("            if (event.target == modal) {");
            writeLine.accept("                modal.style.display = 'none';");
            writeLine.accept("            }");
            writeLine.accept("        }");
            writeLine.accept("        var allTests = [];");
            writeLine.accept("        var currentFilter = 'all';");
            writeLine.accept("        var currentSort = { field: null, order: 'asc' };");
            writeLine.accept("        function initTableData() {");
            writeLine.accept("            var rows = document.querySelectorAll('.test-table tbody tr.test-row');");
            writeLine.accept("            allTests = Array.from(rows).map(function(row) {");
            writeLine.accept("                return {");
            writeLine.accept("                    element: row,");
            writeLine.accept("                    name: row.cells[1].textContent.trim(),");
            writeLine.accept("                    status: row.cells[2].textContent.includes('PASS') ? 'PASS' : 'FAIL',");
            writeLine.accept("                    time: parseInt(row.cells[3].textContent) || 0");
            writeLine.accept("                };");
            writeLine.accept("            });");
            writeLine.accept("        }");
            writeLine.accept("        function filterTests() {");
            writeLine.accept("            var searchTerm = document.getElementById('searchBox').value.toLowerCase();");
            writeLine.accept("            var tbody = document.querySelector('.test-table tbody');");
            writeLine.accept("            var visibleCount = 0;");
            writeLine.accept("            allTests.forEach(function(test) {");
            writeLine.accept("                var matchSearch = test.name.toLowerCase().includes(searchTerm);");
            writeLine.accept("                var matchFilter = currentFilter === 'all' || test.status === currentFilter;");
            writeLine.accept("                var shouldShow = matchSearch && matchFilter;");
            writeLine.accept("                test.element.style.display = shouldShow ? '' : 'none';");
            writeLine.accept("                if (shouldShow) visibleCount++;");
            writeLine.accept("            });");
            writeLine.accept("            if (visibleCount === 0) {");
            writeLine.accept("                if (!document.getElementById('noResults')) {");
            writeLine.accept("                    var noResults = document.createElement('tr');");
            writeLine.accept("                    noResults.id = 'noResults';");
            writeLine.accept("                    noResults.innerHTML = '<td colspan=\"5\" class=\"no-results\">No test cases found</td>';");
            writeLine.accept("                    tbody.appendChild(noResults);");
            writeLine.accept("                }");
            writeLine.accept("            } else {");
            writeLine.accept("                var noResults = document.getElementById('noResults');");
            writeLine.accept("                if (noResults) noResults.remove();");
            writeLine.accept("            }");
            writeLine.accept("        }");
            writeLine.accept("        function setFilter(filter, element) {");
            writeLine.accept("            currentFilter = filter;");
            writeLine.accept("            document.querySelectorAll('.btn-filter').forEach(function(btn) {");
            writeLine.accept("                btn.classList.remove('active');");
            writeLine.accept("            });");
            writeLine.accept("            if (element) element.classList.add('active');");
            writeLine.accept("            filterTests();");
            writeLine.accept("        }");
            writeLine.accept("        function sortTests(field) {");
            writeLine.accept("            if (currentSort.field === field) {");
            writeLine.accept("                currentSort.order = currentSort.order === 'asc' ? 'desc' : 'asc';");
            writeLine.accept("            } else {");
            writeLine.accept("                currentSort.field = field;");
            writeLine.accept("                currentSort.order = 'asc';");
            writeLine.accept("            }");
            writeLine.accept("            var tbody = document.querySelector('.test-table tbody');");
            writeLine.accept("            var sortedTests = allTests.slice().sort(function(a, b) {");
            writeLine.accept("                var aVal = a[field];");
            writeLine.accept("                var bVal = b[field];");
            writeLine.accept("                if (typeof aVal === 'string') {");
            writeLine.accept("                    aVal = aVal.toLowerCase();");
            writeLine.accept("                    bVal = bVal.toLowerCase();");
            writeLine.accept("                }");
            writeLine.accept("                if (aVal < bVal) return currentSort.order === 'asc' ? -1 : 1;");
            writeLine.accept("                if (aVal > bVal) return currentSort.order === 'asc' ? 1 : -1;");
            writeLine.accept("                return 0;");
            writeLine.accept("            });");
            writeLine.accept("            sortedTests.forEach(function(test) {");
            writeLine.accept("                tbody.appendChild(test.element);");
            writeLine.accept("            });");
            writeLine.accept("            allTests = sortedTests;");
            writeLine.accept("            filterTests();");
            writeLine.accept("        }");
            writeLine.accept("        function exportToCSV() {");
            writeLine.accept("            var csv = 'Test Case Name,Status,Execution Time (ms),Error Message\\n';");
            writeLine.accept("            allTests.forEach(function(test) {");
            writeLine.accept("                var row = test.element;");
            writeLine.accept("                var name = row.cells[1].textContent.trim();");
            writeLine.accept("                var status = row.cells[2].textContent.trim();");
            writeLine.accept("                var time = row.cells[3].textContent.trim();");
            writeLine.accept("                var error = '';");
            writeLine.accept("                var nextRow = row.nextElementSibling;");
            writeLine.accept("                if (nextRow && nextRow.classList.contains('error-row')) {");
            writeLine.accept("                    error = nextRow.cells[0].textContent.trim();");
            writeLine.accept("                }");
            writeLine.accept("                csv += '\"' + name.replace(/\"/g, '\"\"') + '\",' + status + ',' + time.replace(/[^0-9]/g, '') + ',\"' + error.replace(/\"/g, '\"\"') + '\"\\n';");
            writeLine.accept("            });");
            writeLine.accept("            var blob = new Blob([csv], { type: 'text/csv' });");
            writeLine.accept("            var url = window.URL.createObjectURL(blob);");
            writeLine.accept("            var a = document.createElement('a');");
            writeLine.accept("            a.href = url;");
            writeLine.accept("            a.download = 'test-results-' + new Date().toISOString().split('T')[0] + '.csv';");
            writeLine.accept("            a.click();");
            writeLine.accept("        }");
            writeLine.accept("        function toggleDetails(row) {");
            writeLine.accept("            var detailsRow = row.nextElementSibling;");
            writeLine.accept("            if (detailsRow && detailsRow.classList.contains('test-details')) {");
            writeLine.accept("                detailsRow.classList.toggle('show');");
            writeLine.accept("            } else {");
            writeLine.accept("                var newRow = document.createElement('tr');");
            writeLine.accept("                newRow.className = 'test-details';");
            writeLine.accept("                var cell = document.createElement('td');");
            writeLine.accept("                cell.colSpan = 5;");
            writeLine.accept("                var name = row.cells[1].textContent.trim();");
            writeLine.accept("                var status = row.cells[2].textContent.trim();");
            writeLine.accept("                var time = row.cells[3].textContent.trim();");
            writeLine.accept("                cell.innerHTML = '<div><span class=\"detail-label\">Test Name:</span> ' + name + '</div>' +");
            writeLine.accept("                    '<div style=\"margin-top: 10px;\"><span class=\"detail-label\">Status:</span> ' + status + '</div>' +");
            writeLine.accept("                    '<div style=\"margin-top: 10px;\"><span class=\"detail-label\">Execution Time:</span> ' + time + '</div>';");
            writeLine.accept("                newRow.appendChild(cell);");
            writeLine.accept("                row.parentNode.insertBefore(newRow, row.nextSibling);");
            writeLine.accept("                newRow.classList.add('show');");
            writeLine.accept("            }");
            writeLine.accept("        }");
            writeLine.accept("        window.onload = function() {");
            writeLine.accept("            initTableData();");
            writeLine.accept("            document.getElementById('searchBox').addEventListener('input', filterTests);");
            writeLine.accept("        };");
            writeLine.accept("    </script>");
            writeLine.accept("</head>");
            writeLine.accept("<body>");
            writeLine.accept("    <div class='container'>");
            writeLine.accept("        <div class='header'>");
            writeLine.accept("            <h1>Selenium Test Execution Report</h1>");
            writeLine.accept("            <p>Generated: " + timestamp + "</p>");
            writeLine.accept("        </div>");
            writeLine.accept("        <div class='summary'>");
            writeLine.accept("            <div class='summary-card total'>");
            writeLine.accept("                <h2>" + results.size() + "</h2>");
            writeLine.accept("                <p>Total Tests</p>");
            writeLine.accept("            </div>");
            writeLine.accept("            <div class='summary-card pass'>");
            writeLine.accept("                <h2>" + passCount + "</h2>");
            writeLine.accept("                <p>Passed</p>");
            writeLine.accept("            </div>");
            writeLine.accept("            <div class='summary-card fail'>");
            writeLine.accept("                <h2>" + failCount + "</h2>");
            writeLine.accept("                <p>Failed</p>");
            writeLine.accept("            </div>");
            writeLine.accept("        </div>");
            writeLine.accept("        <div class='content'>");
            writeLine.accept("            <h2 style='margin-bottom: 10px;'>Test Execution Progress</h2>");
            writeLine.accept("            <div class='progress-bar'>");
            writeLine.accept("                <div class='progress-fill' style='width: " + String.format("%.1f", passPercentage) + "%;'>" + String.format("%.1f", passPercentage) + "%</div>");
            writeLine.accept("            </div>");
            writeLine.accept("            <h2 style='margin-top: 30px; margin-bottom: 20px;'>Detailed Test Results</h2>");
            writeLine.accept("            <div class='controls'>");
            writeLine.accept("                <input type='text' id='searchBox' class='search-box' placeholder='🔍 Search test cases...' />");
            writeLine.accept("                <div class='filter-buttons'>");
            writeLine.accept("                    <button class='btn-filter active' onclick='setFilter(\"all\", this)'>All</button>");
            writeLine.accept("                    <button class='btn-filter' onclick='setFilter(\"PASS\", this)'>✅ Pass</button>");
            writeLine.accept("                    <button class='btn-filter' onclick='setFilter(\"FAIL\", this)'>❌ Fail</button>");
            writeLine.accept("                </div>");
            writeLine.accept("                <div class='sort-buttons'>");
            writeLine.accept("                    <button class='btn-sort' onclick='sortTests(\"name\")'>Sort by Name</button>");
            writeLine.accept("                    <button class='btn-sort' onclick='sortTests(\"status\")'>Sort by Status</button>");
            writeLine.accept("                    <button class='btn-sort' onclick='sortTests(\"time\")'>Sort by Time</button>");
            writeLine.accept("                </div>");
            writeLine.accept("                <button class='btn-export' onclick='exportToCSV()'> Export CSV</button>");
            writeLine.accept("            </div>");
            writeLine.accept("            <button id='toggleScreenshotBtn' class='btn-screenshot' onclick='toggleScreenshots()'>📸 Show Screenshots</button>");
            
            // Add statistics section
            long fastestTime = results.isEmpty() ? 0 : results.stream().mapToLong(TestResult::getExecutionTime).min().orElse(0);
            long slowestTime = results.isEmpty() ? 0 : results.stream().mapToLong(TestResult::getExecutionTime).max().orElse(0);
            double avgTime = results.isEmpty() ? 0 : results.stream().mapToLong(TestResult::getExecutionTime).average().orElse(0);
            
            writeLine.accept("            <div class='stats-section'>");
            writeLine.accept("                <div class='stats-box'>");
            writeLine.accept("                    <h3>⏱️ Execution Time Statistics</h3>");
            writeLine.accept("                    <div class='stats-item'><span>Fastest Test:</span> <strong>" + fastestTime + " ms</strong></div>");
            writeLine.accept("                    <div class='stats-item'><span>Slowest Test:</span> <strong>" + slowestTime + " ms</strong></div>");
            writeLine.accept("                    <div class='stats-item'><span>Average Time:</span> <strong>" + String.format("%.2f", avgTime) + " ms</strong></div>");
            writeLine.accept("                    <div class='stats-item'><span>Total Time:</span> <strong>" + totalTime + " ms</strong></div>");
            writeLine.accept("                </div>");
            writeLine.accept("                <div class='stats-box'>");
            writeLine.accept("                    <h3>📊 Test Statistics</h3>");
            writeLine.accept("                    <div class='stats-item'><span>Success Rate:</span> <strong>" + String.format("%.1f", passPercentage) + "%</strong></div>");
            writeLine.accept("                    <div class='stats-item'><span>Total Tests:</span> <strong>" + results.size() + "</strong></div>");
            writeLine.accept("                    <div class='stats-item'><span>Passed:</span> <strong style='color: #28a745;'>" + passCount + "</strong></div>");
            writeLine.accept("                    <div class='stats-item'><span>Failed:</span> <strong style='color: #dc3545;'>" + failCount + "</strong></div>");
            writeLine.accept("                </div>");
            writeLine.accept("            </div>");
            
            // Add chart            
            writeLine.accept("            <table class='test-table'>");
            writeLine.accept("                <thead>");
            writeLine.accept("                    <tr>");
            writeLine.accept("                        <th>S.NO</th>");
            writeLine.accept("                        <th>Test Case Name</th>");
            writeLine.accept("                        <th>Status</th>");
            writeLine.accept("                        <th>Execution Time</th>");
            writeLine.accept("                        <th class='screenshot-column'>Screenshot</th>");
            writeLine.accept("                    </tr>");
            writeLine.accept("                </thead>");
            writeLine.accept("                <tbody>");
            
            int index = 1;
            for (TestResult result : results) {
                String badgeClass = result.getStatus().equals("PASS") ? "badge-pass" : "badge-fail";
                String statusIcon = result.getStatus().equals("PASS") ? "✅" : "❌";
                
                // Handle screenshot display with View button
                String screenshotCell = "";
                if (result.getScreenshotPath() != null && !result.getScreenshotPath().isEmpty()) {
                    // Convert backslash to forward slash for web compatibility
                    String screenshotPath = result.getScreenshotPath().replace("\\", "/");
                    // Escape single quotes in path for JavaScript
                    String escapedPath = screenshotPath.replace("'", "\\'");
                    screenshotCell = "<button class='btn-view' onclick='event.stopPropagation(); openScreenshot(\"" + escapedPath + "\")' title='Click to view screenshot'>👁️ View</button>";
                } else {
                    screenshotCell = "<button class='btn-view' disabled title='No screenshot available'>👁️ View</button>";
                }
                
                writeLine.accept("                    <tr class='test-row' onclick='toggleDetails(this)'>");
                writeLine.accept("                        <td>" + index++ + "</td>");
                writeLine.accept("                        <td>" + escapeHtml(result.getTestName()) + "</td>");
                writeLine.accept("                        <td><span class='status-badge " + badgeClass + "'>" + statusIcon + " " + result.getStatus() + "</span></td>");
                writeLine.accept("                        <td>" + result.getExecutionTime() + " ms</td>");
                writeLine.accept("                        <td class='screenshot-column'>" + screenshotCell + "</td>");
                writeLine.accept("                    </tr>");
                
                if (result.getStatus().equals("FAIL") && result.getErrorMessage() != null && !result.getErrorMessage().isEmpty()) {
                    writeLine.accept("                    <tr class='error-row'>");
                    writeLine.accept("                        <td colspan='5'>");
                    writeLine.accept("                            <div class='error-message'><strong>Error:</strong> " + escapeHtml(result.getErrorMessage()) + "</div>");
                    writeLine.accept("                        </td>");
                    writeLine.accept("                    </tr>");
                }
            }
            
            writeLine.accept("                </tbody>");
            writeLine.accept("            </table>");
            writeLine.accept("        </div>");
            writeLine.accept("        <div class='footer'>");
            writeLine.accept("            <p><strong>Total Execution Time:</strong> " + totalTime + " ms (" + String.format("%.2f", totalTime / 1000.0) + " seconds)</p>");
            writeLine.accept("            <p style='margin-top: 10px; opacity: 0.8;'>Selenium Test Automation Suite</p>");
            writeLine.accept("        </div>");
            writeLine.accept("    </div>");
            writeLine.accept("    <!-- Screenshot Viewer Modal -->");
            writeLine.accept("    <div id='screenshotModal' class='screenshot-viewer'>");
            writeLine.accept("        <span class='screenshot-viewer-close' onclick='closeScreenshot()'>&times;</span>");
            writeLine.accept("        <img class='screenshot-viewer-content' id='screenshotImg' />");
            writeLine.accept("    </div>");
            writeLine.accept("</body>");
            writeLine.accept("</html>");
            
            htmlWriter.close();
            
            String filePath = new java.io.File("test-results.html").getAbsolutePath();
            System.out.println("HTML report saved to: test-results.html");
            System.out.println("📄 Full path: " + filePath);
            System.out.println("🌐 Open in browser: file:///" + filePath.replace("\\", "/"));
            
            // Save to database
            try {
                // Prepare test case data for database
                java.util.List<DatabaseService.TestCaseData> testCases = new java.util.ArrayList<>();
                for (TestResult result : results) {
                    testCases.add(new DatabaseService.TestCaseData(
                        result.getTestName(),
                        result.getStatus(),
                        result.getExecutionTime(),
                        result.getErrorMessage()
                    ));
                }
                
                DatabaseService.saveTestResult(
                    htmlContent.toString(),
                    results.size(),
                    passCount,
                    failCount,
                    totalTime,
                    testCases
                );
            } catch (Exception e) {
                System.err.println("⚠️  Warning: Failed to save test results to database: " + e.getMessage());
                e.printStackTrace();
                // Continue execution even if database save fails
            }
            
        } catch (IOException e) {
            System.err.println("Error writing HTML report file: " + e.getMessage());
        }
    }
    
    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    
    public static void clearResults() {
        results.clear();
    }
}
