package api.test.auth;

import api.client.AuthClient;
import api.client.Specs;
import api.data.factory.UserFactory;
import api.data.fixture.UserFixture;
import api.dto.auth.AuthResponse;
import api.dto.card.CreateUserRequest;
import api.dto.auth.LoginRequest;
import api.test.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

@Epic("Bank REST API")
@Feature("Аутентификация")
public class LoginTest extends BaseApiTest {
    private UserFixture userFixture = new UserFixture();
    private AuthClient authClient = new AuthClient();


    @Story("Вход пользователя с корректными данными")
    @Test
    void shouldReturn200AndTokensWhenCredentialsValid(){
        CreateUserRequest createUserRequest = UserFactory.validUser();
        long userId = userFixture.createUser(createUserRequest);
        cleanExtension.addUserToDelete(userId);

        AuthResponse authResponse = authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(200))
                .extract().as(AuthResponse.class);

        Assertions.assertThat(authResponse.getAccessToken()).isNotNull();
        Assertions.assertThat(authResponse.getRefreshToken()).isNotNull();
    }

    @Story("Вход пользователя с неверным паролем")
    @Test
    @DisplayName("401 если пароль не верный")
    void shouldReturn401WhenPasswordIsWrong() {

        CreateUserRequest createUserRequest = UserFactory.validUser();
        long userId = userFixture.createUser(createUserRequest);
        cleanExtension.addUserToDelete(userId);

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), "wrongpass"))
                .then()
                .spec(Specs.spec(401));
    }

    @Story("Вход не зарегистрированного пользователя")
    @Test
    @DisplayName("403 если емейл не зарегистрирован")
    void shouldReturn403WhenEmailNotRegistered() {
        authClient.auth(new LoginRequest("test_email" + UUID.randomUUID().toString() + "@test.com", "pass"))
                .then()
                .spec(Specs.spec(403));
    }
}
