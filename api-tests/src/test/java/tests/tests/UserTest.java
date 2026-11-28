package tests.tests;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.http.HttpStatus;
import org.example.rewards.client.api.UsersApi;
import org.example.rewards.client.model.CreateUser;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tests.clients.UsersClient;
import tests.fixture.UserCleanup;
import tests.fixture.UserRequests;
import tests.pg.Database;
import tests.pg.UserRepository;
import tests.steps.UserSteps;
import tests.utils.DataGenerator;

import java.sql.SQLException;
import java.util.stream.Stream;

import static tests.config.TestConstants.ErrorCode.*;

public class UserTest {

    UsersApi usersApi = new UsersClient().asAdmin();
    UserSteps userSteps = new UserSteps(usersApi);
    UserRequests userRequests = new UserRequests();

    private String emailToDelete;

    @AutoClose
    private static HikariDataSource pool;

    @BeforeAll
    public static void checkConnection() throws SQLException {
        pool = new Database().open();
        Database.checkConnection(pool);
    }

    private CreateUser prepareUserForTest() {
        var user = userRequests.validUser();
        emailToDelete = user.getEmail();
        return user;
    }

    @Test
    @DisplayName("Успешное создание юзера")
    public void createUser() {
        var user = prepareUserForTest();
        var response = userSteps.createUser(user);
        userSteps.assertUserCreated(response, user);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("checkPassword")
    @DisplayName("Валидация пароля")
    public void createUserInvalidPassword(String caseName, String password) {
        var user = prepareUserForTest();
        user.setPassword(password);
        var response = userSteps.createUser(user);
        userSteps.assertApiError(response, HttpStatus.SC_BAD_REQUEST, INVALID_REQUEST.toString());
        userSteps.assertMessageContainsWord(response, "password");
    }

    static Stream<Arguments> checkPassword() {
        return Stream.of(
                Arguments.of("Короткий пароль", "1234567"),
                Arguments.of("Длинный пароль", DataGenerator.generateDecimalDigits(130).toString()),
                Arguments.of("Пароль null", null)
        );
    }

    @Test
    @DisplayName("Попытка создания юзера с отсутствующим полем пароль")
    public void createUserWithoutPasswordField() {
        var user = prepareUserForTest();
        var body = userRequests.asJson(user);
        body.remove("password");
        var response = userSteps.createUserRaw(body);
        userSteps.assertApiError(response, HttpStatus.SC_BAD_REQUEST, INVALID_REQUEST.toString());
        userSteps.assertMessageContainsWord(response, "password");
    }

    @Test
    @DisplayName("Попытка создания юзера с паролем типа массив")
    public void createUserInvalidPasswordEqualArray() {
        var user = prepareUserForTest();
        var body = userRequests.asJson(user);
        body.putArray("password").add("arr1");
        var response = userSteps.createUserRaw(body);
        userSteps.assertApiError(response, HttpStatus.SC_BAD_REQUEST, INVALID_REQUEST.toString());
        userSteps.assertMessageContainsWord(response, "JSON");
    }

    @Test
    @DisplayName("Попытка создания юзера с паролем типа boolean")
    public void createUserInvalidPasswordEqualBoolean() {
        var user = prepareUserForTest();
        var body = userRequests.asJson(user);
        body.put("password", true);
        var response = userSteps.createUserRaw(body);
        userSteps.assertApiError(response, HttpStatus.SC_BAD_REQUEST, INVALID_REQUEST.toString());
        userSteps.assertMessageContainsWord(response, "password");
    }

    @Test
    @DisplayName("Попытка создания юзера с существующим email")
    public void createUserWithExistEmail() {
        var user = prepareUserForTest();
        var responseFirst = userSteps.createUser(user);
        userSteps.assertUserCreated(responseFirst, user);
        var secondUser = userRequests.validUser();
        secondUser.setEmail(user.getEmail());
        var responseSecond = userSteps.createUser(secondUser);
        userSteps.assertApiError(responseSecond, HttpStatus.SC_CONFLICT, EMAIL_EXISTS.toString());
        userSteps.assertMessageContainsWord(responseSecond, "Email");
    }

    @AfterEach
    public void deleteUser() {
        var repository = new UserRepository(pool);
        var cleanup = new UserCleanup(repository);
        cleanup.cleanupUser(emailToDelete);
    }
}
