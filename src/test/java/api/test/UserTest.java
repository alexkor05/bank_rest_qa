package api.test;

import api.client.AuthClient;
import api.client.Specs;
import api.client.UserClient;
import api.data.factory.UserFactory;
import api.dto.AuthResponse;
import api.dto.CreateUserRequest;
import api.dto.LoginRequest;
import api.dto.Role;
import com.github.javafaker.Faker;
import io.restassured.RestAssured;

import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;


public class UserTest extends BaseApiTest{
    private final UserClient userClient = new UserClient();
    private final AuthClient authClient = new AuthClient();

    private List<Long> usersToDelete;

    @BeforeEach
    void beforeEach() {
        usersToDelete = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        for (Long id : usersToDelete) {
            userClient.deleteUser(adminExtension.getAccessToken(), id);
        }
    }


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

        usersToDelete.add(userId);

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

        usersToDelete.add(userId);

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


        userClient.deleteUser(adminExtension.getAccessToken(), userId)
                .then()
                .spec(Specs.spec(204));

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(403));
    }

}
