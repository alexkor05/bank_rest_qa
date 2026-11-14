package api.test;

import api.client.AuthClient;
import api.client.Specs;
import api.client.UserClient;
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


public class UserTest {
    private final static String ADMIN_EMAIL = "test.admin@test.com";
    private final static String ADMIN_PASSWORD = "123";

    private final static UserClient userClient = new UserClient();
    private final static AuthClient authClient = new AuthClient();
    private final static Faker faker = new Faker();

    private static String adminToken;
    private static long adminId;

    private List<Long> usersToDelete;

    @BeforeAll
    static void beforeAll() {
        RestAssured.baseURI = "http://localhost:8080";
        CreateUserRequest createUserRequest = new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.now().minusYears(50),
                ADMIN_EMAIL,
                ADMIN_PASSWORD,
                Role.ADMIN
        );
        adminId = userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(201))
                .extract().jsonPath().getLong("id");
        adminToken = authClient.auth(new LoginRequest(ADMIN_EMAIL, ADMIN_PASSWORD))
                .then()
                .spec(Specs.spec(200))
                .extract().jsonPath().getString("accessToken");
    }

    @BeforeEach
    void beforeEach() {
        usersToDelete = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        for (Long id : usersToDelete) {
            userClient.deleteUser(adminToken, id);
        }
    }

    @AfterAll
    static void deleteAdmin() {
        if(adminId != 0 && adminToken != null) {
            userClient.deleteUser(adminToken, adminId);
        }
    }


//    String admin() {
//        if(adminToken == null ) {
//            adminToken = authClient.auth(new LoginRequest(ADMIN_EMAIL, ADMIN_PASSWORD))
//                    .then()
//                    .spec(Specs.spec(200))
//                    .extract().jsonPath().getString("accessToken");
//        }
//        return adminToken;
//    }

    @Test
    void shouldCreateUserWhenDataIsValid() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.now().minusYears(27),
                faker.internet().emailAddress(),
                "123",
                Role.USER
        );

        long userId = userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(201))
                .body("firstname", equalTo(createUserRequest.getFirstname()))
                .body("lastname", equalTo(createUserRequest.getLastname()))
                .body("email", equalTo(createUserRequest.getEmail()))
                .extract().jsonPath().getLong("id");

        usersToDelete.add(userId);

    }

//    @Test
//    public void shouldReturnExistsUser (){
//        LoginRequest loginRequest = new LoginRequest("js1@gmail.com", "123");
//        long userId = 1L;
//
//        AuthResponse authResponse = authClient.auth(loginRequest)
//                .then()
//                .statusCode(200)
//                .log().all()
//                .extract().as(AuthResponse.class);
//
//        userClient.getUserById(authResponse.getAccessToken(), userId)
//                .then()
//                .log().all()
//                .spec(Specs.spec(200))
//                .body("firstname", equalTo("Jonh"))
//                .body("lastname", equalTo("Smith"));
//
//    }

    @Test
    void shouldReturnErrorWhenEmailAlreadyExists() {

        String email = faker.internet().emailAddress();

        CreateUserRequest createUserRequest = new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.now().minusYears(24),
                email,
                "123",
                Role.USER
        );

        long userId = userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(201))
                .extract().jsonPath().getLong("id");

        userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(400))
                .body("title", equalTo("Email already exists"))
                .body("email", equalTo(email));

        AuthResponse authResponse = authClient.auth(new LoginRequest(email, "123"))
                .then()
                .spec(Specs.spec(200))
                .extract().as(AuthResponse.class);

        usersToDelete.add(userId);

    }

    @Test
    void shouldNotLoginAfterUserDeleted() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.now().minusYears(27),
                faker.internet().emailAddress(),
                "123",
                Role.USER
        );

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


        userClient.deleteUser(adminToken, userId)
                .then()
                .spec(Specs.spec(204));

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(403));
    }

}
