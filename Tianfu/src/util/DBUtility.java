package util;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * 数据库连接池封装类。
 * 使用 HikariCP 连接池中间件，数据库名为 tianfu。
 */
public final class DBUtility {

	private static final String URL = "jdbc:mysql://localhost:3306/tianfu"
			+ "?useUnicode=true&characterEncoding=UTF-8&useSSL=false"
			+ "&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai";

	private static final String USERNAME = "root";

	private static final String PASSWORD = "cqmmysql";

	private static final HikariDataSource DATA_SOURCE;

	static {
		HikariConfig config = new HikariConfig();
		config.setDriverClassName("com.mysql.cj.jdbc.Driver");
		config.setJdbcUrl(URL);
		config.setUsername(USERNAME);
		config.setPassword(PASSWORD);
		config.setMaximumPoolSize(15);
		config.setMinimumIdle(5);
		config.setConnectionTimeout(5000);
		config.setIdleTimeout(60000);
		config.setMaxLifetime(1800000);
		config.setInitializationFailTimeout(-1);
		config.setPoolName("TianfuPool");
		DATA_SOURCE = new HikariDataSource(config);
	}

	private DBUtility() {
	}

	public static Connection getConnection() throws SQLException {
		return DATA_SOURCE.getConnection();
	}

	public static void close() {
		DATA_SOURCE.close();
	}
}
