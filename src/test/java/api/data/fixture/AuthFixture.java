package api.data.fixture;

import api.client.AuthClient;
import dto.auth.AuthResponse;
import dto.auth.LoginRequest;
import io.qameta.allure.Step;

public class AuthFixture {
    private AuthClient authClient = new AuthClient();

    @Step("Фикстура: авторизовать {login}")
    public AuthResponse auth(String login, String password) {
        return authClient.auth(new LoginRequest(login, password))
                .then()
                .statusCode(200)
                .extract().as(AuthResponse.class);
    }
}
