package api.data.fixture;

import api.client.AuthClient;
import api.client.Specs;
import api.dto.AuthResponse;
import api.dto.LoginRequest;

public class AuthFixture {
    private AuthClient authClient = new AuthClient();

    public AuthResponse auth(String login, String password) {
        return authClient.auth(new LoginRequest(login, password))
                .then()
                .statusCode(200)
                .extract().as(AuthResponse.class);
    }
}
