package com.selenium.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class DriverManager {
    private static WebDriver driver;
    
    public static WebDriver getDriver() {
        if (driver == null) {
            String browser = System.getProperty("browser", "chrome").toLowerCase();
            
            switch (browser) {
                case "chrome":
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions chromeOptions = new ChromeOptions();
                    // Chrome will open visibly (not headless) so you can see the tests running
                    // Remove headless mode to see browser during test execution
                    chromeOptions.addArguments("--disable-gpu");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                    driver = new ChromeDriver(chromeOptions);
                    driver.manage().window().maximize();
                    break;
                case "firefox":
                    WebDriverManager.firefoxdriver().setup();
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    // Firefox will open visibly
                    driver = new FirefoxDriver(firefoxOptions);
                    driver.manage().window().maximize();
                    break;
                case "edge":
                    WebDriverManager.edgedriver().setup();
                    EdgeOptions edgeOptions = new EdgeOptions();
                    // Edge will open visibly
                    edgeOptions.addArguments("--disable-gpu");
                    driver = new EdgeDriver(edgeOptions);
                    driver.manage().window().maximize();
                    break;
                default:
                    // Default to Chrome if browser not specified
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions defaultChromeOptions = new ChromeOptions();
                    defaultChromeOptions.addArguments("--disable-gpu");
                    defaultChromeOptions.addArguments("--no-sandbox");
                    defaultChromeOptions.addArguments("--disable-dev-shm-usage");
                    driver = new ChromeDriver(defaultChromeOptions);
                    driver.manage().window().maximize();
                    break;
            }
        }
        return driver;
    }
    
    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}

