package api.test;

import api.client.AuthClient;
import api.client.SpecBuilder;
import api.client.UserClient;
import api.dto.AuthResponse;
import api.dto.CreateUserRequest;
import api.dto.LoginRequest;
import api.dto.Role;
import com.github.javafaker.Faker;
import io.restassured.RestAssured;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;


public class UserTest {

    private UserClient userClient = new UserClient();
    private AuthClient authClient = new AuthClient();


    @BeforeEach
    public void beforeEach() {
        RestAssured.baseURI = "http://localhost:8080";

    }

    @Test
    public void userCreationSuccessTest() {
        Faker faker = new Faker();

        CreateUserRequest createUserRequest = new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.ofInstant(faker.date().birthday().toInstant(), ZoneId.systemDefault()),
                faker.internet().emailAddress(),
                "123",
                Role.USER
        );

        userClient.createUser(createUserRequest)
                .then()
                .spec(SpecBuilder.spec(201))
                .body("firstname", Matchers.equalTo(createUserRequest.getFirstname()))
                .body("lastname", Matchers.equalTo(createUserRequest.getLastname()))
                .body("email", Matchers.equalTo(createUserRequest.getEmail()));

    }

    @Test
    public void getUser (){
        LoginRequest loginRequest = new LoginRequest("js1@gmail.com", "123");
        long userId = 1L;

        AuthResponse authResponse = authClient.auth(loginRequest)
                .then()
                .statusCode(200)
                .log().all()
                .extract().as(AuthResponse.class);

        userClient.getUserById(authResponse.getAccessToken(), userId)
                .then()
                .log().all()
                .spec(SpecBuilder.spec(200))
                .body("firstname", Matchers.equalTo("Jonh"))
                .body("lastname", Matchers.equalTo("Smith"));

    }
}
