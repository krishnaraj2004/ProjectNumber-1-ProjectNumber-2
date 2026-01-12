package com.selenium.base;

import com.selenium.utils.DriverManager;
import com.selenium.utils.TestResultReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BaseTest {
    protected WebDriver driver;
    protected long startTime;
    private static final String SCREENSHOTS_DIR = "test-screenshots";
    
    @BeforeMethod
    public void setUp() {
        driver = DriverManager.getDriver();
        startTime = System.currentTimeMillis();
        
        // Create screenshots directory if it doesn't exist
        createScreenshotsDirectory();
    }
    
    @AfterMethod
    public void tearDown(org.testng.ITestResult result) {
        long executionTime = System.currentTimeMillis() - startTime;
        String testName = result.getMethod().getMethodName();
        String status = result.isSuccess() ? "PASS" : "FAIL";
        String errorMessage = result.getThrowable() != null ? result.getThrowable().getMessage() : "";
        
        // Capture screenshot
        String screenshotPath = captureScreenshot(testName);
        
        TestResultReporter.addResult(testName, status, errorMessage, executionTime, screenshotPath);
    }
    
    @AfterSuite
    public void tearDownSuite() {
        DriverManager.quitDriver();
    }
    
    /**
     * Create screenshots directory if it doesn't exist
     */
    private void createScreenshotsDirectory() {
        try {
            Path screenshotsPath = Paths.get(SCREENSHOTS_DIR);
            if (!Files.exists(screenshotsPath)) {
                Files.createDirectories(screenshotsPath);
            }
        } catch (IOException e) {
            System.err.println("Error creating screenshots directory: " + e.getMessage());
        }
    }
    
    /**
     * Capture screenshot for the test case
     */
    private String captureScreenshot(String testName) {
        try {
            if (driver != null && driver instanceof TakesScreenshot) {
                TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
                byte[] screenshot = takesScreenshot.getScreenshotAs(OutputType.BYTES);
                
                // Generate filename with timestamp to avoid conflicts
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String fileName = testName + "_" + timestamp + ".png";
                String filePath = SCREENSHOTS_DIR + File.separator + fileName;
                
                // Save screenshot to file
                Path screenshotPath = Paths.get(filePath);
                Files.write(screenshotPath, screenshot);
                
                return filePath;
            }
        } catch (Exception e) {
            System.err.println("Error capturing screenshot for test: " + testName + " - " + e.getMessage());
        }
        return null;
    }
}

