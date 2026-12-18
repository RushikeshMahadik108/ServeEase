package com.serveease.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Provides JDBC connections to MySQL.
 *
 * Configuration lookup order:
 * 1. Environment variables: SERVEEASE_DB_URL, SERVEEASE_DB_USER, SERVEEASE_DB_PASSWORD
 * 2. JVM system properties: serveease.db.url, serveease.db.user, serveease.db.password
 * 3. Optional classpath resource /db.properties (db.url, db.user, db.password)
 * 4. Optional local .env file in working directory
 */
public final class DBConnection {

	private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/serveease_db";
	private static final String DEFAULT_USER = "root";
	private static final String DEFAULT_PASSWORD = "";

	private static final Properties FILE_PROPS = loadPropertiesFile();
	private static final Map<String, String> DOTENV_PROPS = loadDotEnv();

	private DBConnection() {
	}

	public static Connection getConnection() throws SQLException {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new SQLException("MySQL JDBC driver is missing from the application's runtime classpath.", e);
		}

		String url = resolve("SERVEEASE_DB_URL", "serveease.db.url", "db.url", DEFAULT_URL);
		String user = resolve("SERVEEASE_DB_USER", "serveease.db.user", "db.user", DEFAULT_USER);
		String password = resolve("SERVEEASE_DB_PASSWORD", "serveease.db.password", "db.password", DEFAULT_PASSWORD);

		return DriverManager.getConnection(url, user, password);
	}

	private static String resolve(String envKey, String sysKey, String propKey, String fallback) {
		String val = System.getenv(envKey);
		if (val != null && !val.isBlank()) {
			return val.trim();
		}
		val = System.getProperty(sysKey);
		if (val != null && !val.isBlank()) {
			return val.trim();
		}
		val = FILE_PROPS.getProperty(propKey);
		if (val != null && !val.isBlank()) {
			return val.trim();
		}
		val = DOTENV_PROPS.get(envKey);
		if (val != null && !val.isBlank()) {
			return val.trim();
		}
		return fallback;
	}

	private static Properties loadPropertiesFile() {
		Properties props = new Properties();
		try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
			if (in != null) {
				props.load(in);
			}
		} catch (IOException ignored) {
		}
		return props;
	}

	private static Map<String, String> loadDotEnv() {
		Map<String, String> map = new HashMap<>();
		Path dotEnv = Path.of(".env");
		if (!Files.isRegularFile(dotEnv)) {
			return map;
		}
		try {
			for (String rawLine : Files.readAllLines(dotEnv)) {
				String line = rawLine.trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				int eq = line.indexOf('=');
				if (eq > 0) {
					String key = line.substring(0, eq).trim();
					String val = line.substring(eq + 1).trim();
					if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
						val = val.substring(1, val.length() - 1);
					}
					map.put(key, val);
				}
			}
		} catch (IOException ignored) {
		}
		return map;
	}
}
