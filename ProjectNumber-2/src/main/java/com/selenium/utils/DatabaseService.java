package com.selenium.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Service class for database operations to store test results
 */
public class DatabaseService {
    private static HikariDataSource dataSource;
    private static final String CREATE_TABLE_SQL = 
        "CREATE TABLE IF NOT EXISTS test_results (" +
        "id SERIAL PRIMARY KEY, " +
        "html_content TEXT NOT NULL, " +
        "total_tests INTEGER NOT NULL, " +
        "passed_tests INTEGER NOT NULL, " +
        "failed_tests INTEGER NOT NULL, " +
        "total_execution_time BIGINT NOT NULL, " +
        "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP" +
        ")";
    
    private static final String CREATE_TEST_CASES_TABLE_SQL = 
        "CREATE TABLE IF NOT EXISTS test_cases (" +
        "id SERIAL PRIMARY KEY, " +
        "test_result_id INTEGER NOT NULL, " +
        "test_case_name VARCHAR(500) NOT NULL, " +
        "status VARCHAR(20) NOT NULL, " +
        "execution_time BIGINT NOT NULL, " +
        "error_message TEXT, " +
        "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
        "FOREIGN KEY (test_result_id) REFERENCES test_results(id) ON DELETE CASCADE" +
        ")";
    
    private static final String INSERT_SQL = 
        "INSERT INTO test_results (html_content, total_tests, passed_tests, failed_tests, total_execution_time, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
    
    private static final String INSERT_TEST_CASE_SQL = 
        "INSERT INTO test_cases (test_result_id, test_case_name, status, execution_time, error_message, created_at) " +
        "VALUES (?, ?, ?, ?, ?, ?)";
    
    static {
        initializeDataSource();
        createTableIfNotExists();
    }
    
    /**
     * Initialize database connection pool
     */
    private static void initializeDataSource() {
        try {
            Properties props = loadProperties();
            
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));
            config.setDriverClassName(props.getProperty("db.driver"));
            config.setMaximumPoolSize(5);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            
            dataSource = new HikariDataSource(config);
            System.out.println("✅ Database connection pool initialized successfully");
        } catch (Exception e) {
            System.err.println("❌ Error initializing database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Load database properties from db.properties file
     */
    private static Properties loadProperties() throws IOException {
        Properties props = new Properties();
        InputStream inputStream = DatabaseService.class.getClassLoader()
            .getResourceAsStream("db.properties");
        
        if (inputStream == null) {
            // Fallback to default values if properties file not found
            props.setProperty("db.url", "jdbc:postgresql://localhost:5432/projectnumberone");
            props.setProperty("db.username", "postgres");
            props.setProperty("db.password", "root");
            props.setProperty("db.driver", "org.postgresql.Driver");
            System.out.println("⚠️  db.properties not found, using default database configuration");
        } else {
            props.load(inputStream);
            inputStream.close();
        }
        
        return props;
    }
    
    /**
     * Create test_results and test_cases tables if they don't exist
     */
    private static void createTableIfNotExists() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            statement.executeUpdate(CREATE_TABLE_SQL);
            System.out.println("✅ Test results table ready");
            
            statement.executeUpdate(CREATE_TEST_CASES_TABLE_SQL);
            System.out.println("✅ Test cases table ready");
        } catch (SQLException e) {
            System.err.println("❌ Error creating table: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Test case data structure for database storage
     */
    public static class TestCaseData {
        private String testCaseName;
        private String status;
        private long executionTime;
        private String errorMessage;
        
        public TestCaseData(String testCaseName, String status, long executionTime, String errorMessage) {
            this.testCaseName = testCaseName;
            this.status = status;
            this.executionTime = executionTime;
            this.errorMessage = errorMessage;
        }
        
        public String getTestCaseName() { return testCaseName; }
        public String getStatus() { return status; }
        public long getExecutionTime() { return executionTime; }
        public String getErrorMessage() { return errorMessage; }
    }
    
    /**
     * Save test result HTML content and individual test cases to database
     */
    public static boolean saveTestResult(String htmlContent, int totalTests, 
                                        int passedTests, int failedTests, 
                                        long totalExecutionTime,
                                        java.util.List<TestCaseData> testCases) {
        if (dataSource == null) {
            System.err.println("❌ Database connection not initialized");
            return false;
        }
        
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            connection.setAutoCommit(false); // Start transaction
            
            // Insert test result and get the generated ID
            Long testResultId = null;
            try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
                statement.setString(1, htmlContent);
                statement.setInt(2, totalTests);
                statement.setInt(3, passedTests);
                statement.setInt(4, failedTests);
                statement.setLong(5, totalExecutionTime);
                statement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        testResultId = rs.getLong(1);
                    }
                }
            }
            
            if (testResultId == null) {
                connection.rollback();
                System.err.println("❌ Failed to save test result to database");
                return false;
            }
            
            // Insert individual test cases
            if (testCases != null && !testCases.isEmpty()) {
                try (PreparedStatement caseStatement = connection.prepareStatement(INSERT_TEST_CASE_SQL)) {
                    for (TestCaseData testCase : testCases) {
                        caseStatement.setLong(1, testResultId);
                        caseStatement.setString(2, testCase.getTestCaseName());
                        caseStatement.setString(3, testCase.getStatus());
                        caseStatement.setLong(4, testCase.getExecutionTime());
                        caseStatement.setString(5, testCase.getErrorMessage());
                        caseStatement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                        caseStatement.addBatch();
                    }
                    caseStatement.executeBatch();
                    System.out.println("   ✅ Saved " + testCases.size() + " test cases to database");
                }
            }
            
            connection.commit();
            System.out.println("✅ Test result saved to database successfully");
            System.out.println("   📊 Total Tests: " + totalTests + 
                             " | Passed: " + passedTests + 
                             " | Failed: " + failedTests);
            return true;
            
        } catch (SQLException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("❌ Error during rollback: " + rollbackEx.getMessage());
                }
            }
            System.err.println("❌ Error saving test result to database: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    System.err.println("❌ Error closing connection: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Close database connection pool
     */
    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("✅ Database connection pool closed");
        }
    }
    
    /**
     * Test database connection
     */
    public static boolean testConnection() {
        if (dataSource == null) {
            return false;
        }
        
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(5);
        } catch (SQLException e) {
            System.err.println("❌ Database connection test failed: " + e.getMessage());
            return false;
        }
    }
}

