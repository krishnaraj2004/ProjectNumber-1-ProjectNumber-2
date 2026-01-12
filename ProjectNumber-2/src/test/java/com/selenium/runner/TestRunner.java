package com.selenium.runner;

import com.selenium.utils.TestResultReporter;
import org.testng.TestNG;
import org.testng.xml.XmlClass;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TestRunner {

    public static void main(String[] args) {

        // Clear old results
        TestResultReporter.clearResults();

        TestNG testNG = new TestNG();

        XmlSuite suite = new XmlSuite();
        suite.setName("PROJECTNUMBER-1 Test Suite");
        suite.setParallel(XmlSuite.ParallelMode.NONE);

        XmlTest test = new XmlTest(suite);
        test.setName("ProjectNumberOne Tests");

        List<XmlClass> classes = new ArrayList<>();
        classes.add(new XmlClass(com.selenium.tests.ProjectNumberOneTestSuite.class));
        test.setClasses(classes);

        List<XmlSuite> suites = new ArrayList<>();
        suites.add(suite);
        testNG.setXmlSuites(suites);

        // ▶ RUN TESTS
        testNG.run();

        // 🐢 SLOW DOWN (2 seconds)
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Generate report
        TestResultReporter.generateReport();

        // 🐢 SLOW DOWN BEFORE OPENING REPORT
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Open report
        openReportInBrowser();

        System.exit(testNG.getStatus());
    }

    private static void openReportInBrowser() {
        try {
            File htmlFile = new File("test-results.html");

            if (htmlFile.exists()) {

                String filePath = htmlFile.getAbsolutePath();
                String fileUrl = "file:///" + filePath.replace("\\", "/");

                String os = System.getProperty("os.name").toLowerCase();
                ProcessBuilder processBuilder;

                if (os.contains("win")) {
                    // Open in Edge (Windows)
                    processBuilder = new ProcessBuilder(
                            "cmd", "/c", "start", "msedge", fileUrl
                    );
                } else if (os.contains("mac")) {
                    processBuilder = new ProcessBuilder("open", fileUrl);
                } else {
                    processBuilder = new ProcessBuilder("xdg-open", fileUrl);
                }

                try {
                    processBuilder.start();
                    System.out.println("\n✅ Report opened in browser");
                    System.out.println("📄 File: " + filePath);
                } catch (Exception e) {
                    // fallback
                    Desktop.getDesktop().browse(htmlFile.toURI());
                }

            } else {
                System.out.println("⚠ test-results.html not found");
            }

        } catch (Exception e) {
            System.err.println("❌ Error opening report: " + e.getMessage());
        }
    }
}    
