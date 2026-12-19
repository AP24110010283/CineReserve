package util;

import java.io.File;

/**
 * Configuration utility providing environment-independent paths and database settings.
 * Ensures the application is fully portable between macOS, Linux, and Windows without
 * hardcoding paths or usernames.
 */
public class ConfigUtil {

    private static final String DEFAULT_DB_NAME = "cineseat.db";

    public static String getDatabasePath() {
        String customPath = System.getProperty("cineseat.db.path");
        if (customPath != null && !customPath.trim().isEmpty()) {
            return customPath.trim();
        }
        return DEFAULT_DB_NAME;
    }

    public static String getDatabaseUrl() {
        return "jdbc:sqlite:" + getDatabasePath();
    }

    public static String getResourcePath(String relativePath) {
        return System.getProperty("user.dir") + File.separator + relativePath.replace('/', File.separatorChar);
    }
}

