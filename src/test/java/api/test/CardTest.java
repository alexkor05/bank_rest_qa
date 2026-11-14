package api.test;

import api.client.AuthClient;
import api.client.CardClient;
import api.client.Specs;
import api.dto.AuthResponse;
import api.dto.LoginRequest;
import org.junit.jupiter.api.BeforeEach;

import static io.restassured.RestAssured.given;

public class CardTest {

    public CardClient cardClient = new CardClient();
    public AuthClient authClient = new AuthClient();
    public AuthResponse accessKey;

    @BeforeEach
    public void setup() {

        LoginRequest loginRequest = new LoginRequest("js1@gmail.com", "123");
        accessKey = authClient.auth(loginRequest)
                .then()

                .spec(Specs.spec(200))
                .extract().as(AuthResponse.class);

    }




}
