package tests.fixture;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.example.rewards.client.model.CreateUser;
import tests.utils.DataGenerator;

public class UserRequests {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public CreateUser validUser() {
        CreateUser user = new CreateUser();
        String suffix = DataGenerator.randomSuffix();
        user.name("Тестовый пользователь: " + suffix);
        user.email("test_email_" + suffix + "@mail.com");
        user.password("pass_" + suffix);
        return user;
    }

    public ObjectNode asJson (CreateUser user) {
        return MAPPER.valueToTree(user);
    }

}
