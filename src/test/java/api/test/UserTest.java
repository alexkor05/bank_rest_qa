package api.test;

import api.client.AuthClient;
import api.client.Specs;
import api.client.UserClient;
import api.data.factory.UserFactory;
import api.dto.AuthResponse;
import api.dto.CreateUserRequest;
import api.dto.LoginRequest;
import api.dto.Role;
import api.extension.CleanExtension;
import com.github.javafaker.Faker;
import io.restassured.RestAssured;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;


public class UserTest extends BaseApiTest{

    private final UserClient userClient = new UserClient();
    private final AuthClient authClient = new AuthClient();


    @Test
    void shouldCreateUserWhenDataIsValid() {

        CreateUserRequest createUserRequest = UserFactory.validUser();

        long userId = userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(201))
                .body("firstname", equalTo(createUserRequest.getFirstname()))
                .body("lastname", equalTo(createUserRequest.getLastname()))
                .body("email", equalTo(createUserRequest.getEmail()))
                .extract().jsonPath().getLong("id");

        cleanExtension.addUserToDelete(userId);
    }

    @Test
    void shouldReturnErrorWhenEmailAlreadyExists() {

        CreateUserRequest createUserRequest = UserFactory.validUser();
        String email = createUserRequest.getEmail();

        long userId = userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(201))
                .extract().jsonPath().getLong("id");

        userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(400))
                .body("title", equalTo("Email already exists"))
                .body("email", equalTo(email));

        cleanExtension.addUserToDelete(userId);
    }

    @Test
    void shouldNotLoginAfterUserDeleted() {

        CreateUserRequest createUserRequest = UserFactory.validUser();

        long userId = userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(201))
                .body("firstname", equalTo(createUserRequest.getFirstname()))
                .body("lastname", equalTo(createUserRequest.getLastname()))
                .body("email", equalTo(createUserRequest.getEmail()))
                .extract().jsonPath().getLong("id");

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(200));


        userClient.deleteUser(getAccessToken(), userId)
                .then()
                .spec(Specs.spec(204));

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(403));
    }


    @ParameterizedTest(name = "Error in : {0}")
    @MethodSource("invalidUserData")
    void shouldReturn400WhenUserDataIsInvalid(String description, CreateUserRequest createUserRequest, String message) {
        userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(400))
                .body("detail", equalTo("Validation failed"))
                .body("title", equalTo("Invalid payload request"))
                .body("errors[0].message", equalTo(message));
    }

    private static Stream<Arguments> invalidUserData() {
        return Stream.of(
                Arguments.of(
                        "Firstname is blank",
                        UserFactory.user().firstname("").build(),
                        "не должно быть пустым"
                ),
                Arguments.of(
                        "Lastname is blank",
                        UserFactory.user().lastname("").build(),
                        "не должно быть пустым"
                ),
                Arguments.of(
                        "Password is blank",
                        UserFactory.user().password("").build(),
                        "не должно быть пустым"
                ),
                Arguments.of(
                        "Email format is invalid",
                        UserFactory.user().email("email@").build(),
                        "должно иметь формат адреса электронной почты"
                ),
                Arguments.of(
                        "Birthdate in future",
                        UserFactory.user().birthdate(LocalDate.now().plusDays(2)).build(),
                        "должно содержать прошедшую дату"
                ),
                Arguments.of(
                        "Birthdate missing",
                        UserFactory.user().birthdate(null).build(),
                        "не должно равняться null"
                ),
                Arguments.of(
                        "RoleMissing",
                        UserFactory.user().role(null).build(),
                        "не должно равняться null"
                )


        );
    }


}
