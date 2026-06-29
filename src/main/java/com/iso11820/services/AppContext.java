package com.iso11820.services;

import com.iso11820.data.DbHelper;
import java.io.*;
import java.util.Properties;

/**
 * 全局应用上下文（单例）
 */
public class AppContext {
    private static AppContext instance;

    private Properties config;
    private DbHelper db;
    private TestController testController;
    private DaqWorker daqWorker;
    private ExportService exportService;

    private String currentUsername;
    private String currentUserType;
    private String currentUserId;

    private String currentProductId;
    private String currentTestId;

    private AppContext() {}

    public static synchronized AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    public void initialize() throws IOException {
        // 加载配置
        config = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                config.load(is);
            }
        }

        // 初始化数据库
        String dbPath = config.getProperty("database.sqlitePath", "Data/ISO11820.db");
        // 确保路径相对于工作目录
        File dbFile = new File(dbPath);
        if (!dbFile.isAbsolute()) {
            dbFile = new File(System.getProperty("user.dir"), dbPath);
        }
        if (!dbFile.getParentFile().exists()) {
            dbFile.getParentFile().mkdirs();
        }

        db = new DbHelper(dbFile.getAbsolutePath());
        exportService = new ExportService();
    }

    // Config helpers
    public String getConfig(String key, String defaultValue) {
        return config.getProperty(key, defaultValue);
    }

    public double getConfigDouble(String key, double defaultValue) {
        String val = config.getProperty(key);
        return val != null ? Double.parseDouble(val) : defaultValue;
    }

    public int getConfigInt(String key, int defaultValue) {
        String val = config.getProperty(key);
        return val != null ? Integer.parseInt(val) : defaultValue;
    }

    public boolean getConfigBool(String key, boolean defaultValue) {
        String val = config.getProperty(key);
        return val != null ? Boolean.parseBoolean(val) : defaultValue;
    }

    // Getters and Setters
    public Properties getConfig() { return config; }
    public DbHelper getDb() { return db; }
    public TestController getTestController() { return testController; }
    public void setTestController(TestController testController) { this.testController = testController; }
    public DaqWorker getDaqWorker() { return daqWorker; }
    public void setDaqWorker(DaqWorker daqWorker) { this.daqWorker = daqWorker; }
    public ExportService getExportService() { return exportService; }

    public String getCurrentUsername() { return currentUsername; }
    public void setCurrentUsername(String currentUsername) { this.currentUsername = currentUsername; }
    public String getCurrentUserType() { return currentUserType; }
    public void setCurrentUserType(String currentUserType) { this.currentUserType = currentUserType; }
    public String getCurrentUserId() { return currentUserId; }
    public void setCurrentUserId(String currentUserId) { this.currentUserId = currentUserId; }

    public String getCurrentProductId() { return currentProductId; }
    public void setCurrentProductId(String currentProductId) { this.currentProductId = currentProductId; }
    public String getCurrentTestId() { return currentTestId; }
    public void setCurrentTestId(String currentTestId) { this.currentTestId = currentTestId; }
}