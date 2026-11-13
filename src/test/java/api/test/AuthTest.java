package api.test;

import api.dto.AuthResponse;
import api.dto.LoginRequest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class AuthTest {

    @BeforeEach
    public void beforeEach() {
        RestAssured.baseURI = "http://localhost:8080";

    }

    @Test
    public void loginTest() {
        LoginRequest loginRequest = new LoginRequest("js1@gmail.com", "123");

        AuthResponse authResponse = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .log().all()
                .extract().as(AuthResponse.class);



        System.out.println(authResponse);
    }
}
