package tests.pg;

import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

public class UserRepository {

    private final JdbcClient jdbc;

    public UserRepository(DataSource dataSource) {
        jdbc = JdbcClient.create(dataSource);
    }

    public Integer deleteByEmail(String email) {
        return jdbc.sql("DELETE FROM app_user WHERE email = ?").param(email).update();
    }
}
