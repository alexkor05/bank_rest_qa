package api.test.auth;

import api.client.AuthClient;
import api.client.Specs;
import api.data.factory.UserFactory;
import api.data.fixture.UserFixture;
import api.dto.AuthResponse;
import api.dto.CreateUserRequest;
import api.dto.LoginRequest;
import api.test.BaseApiTest;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

public class LoginTest extends BaseApiTest {
    private UserFixture userFixture = new UserFixture();
    private AuthClient authClient = new AuthClient();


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

    @Test
    void shouldReturn401WhenPasswordIsWrong() {

        CreateUserRequest createUserRequest = UserFactory.validUser();
        long userId = userFixture.createUser(createUserRequest);
        cleanExtension.addUserToDelete(userId);

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), "wrongpass"))
                .then()
                .spec(Specs.spec(401));
    }

    @Test
    void shouldReturn403WhenEmailNotRegistered() {
        authClient.auth(new LoginRequest("test_email" + UUID.randomUUID().toString() + "@test.com", "pass"))
                .then()
                .spec(Specs.spec(403));
    }
}
