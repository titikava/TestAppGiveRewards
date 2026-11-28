package tests.fixture;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.assertj.core.api.Assertions;
import tests.pg.UserRepository;

public class UserCleanup {
    private UserRepository userRepository;

    public UserCleanup(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Step("Очистить данные пользователя после теста")
    public void cleanupUser(String email) {
        if (email == null) {
            Allure.addAttachment("Пропустили очистку - пустота одна вокруг", "text/plain", "Очистка пропущена: email не задан");
            return;
        }
        int deletedRows = userRepository.deleteByEmail(email);
        Assertions.assertThat(deletedRows).isIn(0, 1);
        Allure.addAttachment("Удалено строк - ", "text/plain", String.valueOf(deletedRows));
    }
}
