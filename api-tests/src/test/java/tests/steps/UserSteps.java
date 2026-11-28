package tests.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.example.rewards.client.api.UsersApi;
import org.example.rewards.client.model.CreateUser;

import static tests.assertions.HttpAssertions.assertStatusCode;
import static tests.assertions.JsonAssertions.*;

public class UserSteps {

    private final UsersApi client;

    public UserSteps(UsersApi client) {
        this.client = client;
    }

    @Step("Создать юзера")
    public Response createUser(CreateUser user) {
        Response response = client.createUser().body(user).execute(res -> res);
        response.then().log().body().log().status();
        Allure.addAttachment("Ответ запроса создания юзера", "application/json", response.asString());
        return response;
    }

    @Step("Создать кастомного юзера")
    public Response createUserRaw(ObjectNode body) {
        Response response = client.createUser().reqSpec(spec -> spec.setBody(body.toString()))
                .execute(res -> res);
        response.then().log().body().log().status().log();
        Allure.addAttachment("Ответ запроса создания юзера", "application/json", response.asString());
        return response;
    }

    @Step("Проверить корректное создание юзера")
    public void assertUserCreated(Response response, CreateUser user) {
        assertStatusCode(response, HttpStatus.SC_CREATED);
        assertTextEquals(response, "name", user.getName());
        assertTextEquals(response, "email", user.getEmail());
        assertIntegerInRange(response, "id", 100_000L, 999_999_999_999L);
        assertRootKeyAbsent(response, "password");
    }

    @Step("Проверить ошибку API")
    public void assertApiError(Response response, int status, String expectedCode) {
        assertStatusCode(response, status);
        assertTextEquals(response, "code", expectedCode);
    }

    @Step("Проверить что message включает в себя слово")
    public void assertMessageContainsWord(Response response, String wordInMessage) {
        assertContainsWord(response, "message", wordInMessage);
    }
}
