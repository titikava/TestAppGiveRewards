package tests.pg;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.assertj.core.api.Assertions;

import javax.sql.DataSource;
import java.sql.SQLException;

public class Database {

    public HikariDataSource open() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:postgresql://localhost:5432/rewards");
        hikariConfig.setUsername("rewards");
        hikariConfig.setPassword(System.getenv("DB_PASSWORD"));
        return new HikariDataSource(hikariConfig);
    }

    public static void checkConnection(DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement("SELECT 1");
             var result = statement.executeQuery()) {
            Assertions.assertThat(result.next()).isTrue();
            Assertions.assertThat(result.getInt(1)).isEqualTo(1);
        }
    }
}
