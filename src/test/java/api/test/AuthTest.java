package api.test;

import api.client.AuthClient;
import api.client.Specs;
import api.dto.AuthResponse;
import api.dto.LoginRequest;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class AuthTest {

    private AuthClient authClient = new AuthClient();


    @BeforeEach
    public void beforeEach() {
        RestAssured.baseURI = "http://localhost:8080";

    }

    @Test
    void shouldReturnTokensWhenCredentialsAreValid() {
        LoginRequest loginRequest = new LoginRequest("js1@gmail.com", "123");

        AuthResponse authResponse = authClient.auth(loginRequest)
                .then()
                .statusCode(200)
                .log().all()
                .extract().as(AuthResponse.class);
        Assertions.assertNotNull(authResponse.getAccessToken());
        Assertions.assertNotNull(authResponse.getRefreshToken());
    }

    @Test
    void shouldReturn401WhenPasswordIsWrong() {
        LoginRequest loginRequest = new LoginRequest("js1@gmail.com", "www");

        authClient.auth(loginRequest)
                .then()
                .spec(Specs.spec(401));

    }




}
