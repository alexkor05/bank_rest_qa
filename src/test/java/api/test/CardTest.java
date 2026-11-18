package api.test;

import api.client.AuthClient;
import api.client.CardClient;
import api.client.Specs;
import api.client.UserClient;
import api.dto.*;
import com.github.javafaker.Faker;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CardTest {

    private final static String ADMIN_EMAIL = "test.admin@test.com";
    private final static String ADMIN_PASSWORD = "123";

    private final static UserClient userClient = new UserClient();
    private final static AuthClient authClient = new AuthClient();
    private final static CardClient cardClient = new CardClient();
    private final static Faker faker = new Faker();

    private static String adminToken;
    private static long adminId;

    private List<Long> usersToDelete;

    private List<Long> cardsToDelete;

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
        cardsToDelete = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        if(adminToken != null) {
            for (Long id : cardsToDelete) {
                cardClient.deleteCard(adminToken, id);
            }
            for (Long id : usersToDelete) {
                userClient.deleteUser(adminToken, id);
            }
        }
    }

    @AfterAll
    static void deleteAdmin() {
        if(adminId != 0 && adminToken != null) {
            userClient.deleteUser(adminToken, adminId);
        }
    }

    @Test
    void shouldCreateCardWhenDataIsValid() {
        CreateCardRequest createCardRequest = new CreateCardRequest(
                "1234123412341212",
                LocalDate.now().plusYears(4),
                new BigDecimal(1000),
                Status.ACTIVE,
                adminId
        );

        long cardId = cardClient.createCard(adminToken, createCardRequest)
                .then()
                .spec(Specs.spec(201))
                .body("cardNumber", equalTo("**** **** **** 1212"))
                .body("balance", equalTo(1000))
                .body("userId", equalTo(createCardRequest.getUserId()))
                .extract().jsonPath().getLong("id");
        cardsToDelete.add(cardId);
    }

//    @Test
//    void shouldReturn() {
//        CreateCardRequest createCardRequest = new CreateCardRequest(
//                "123",
//                LocalDate.now().plusYears(4),
//                null,
//                Status.ACTIVE,
//                adminId
//        );
//
//        cardsClient.createCard(adminToken, createCardRequest)
//                .then()
//                .log().all();
//
//    }

    @ParameterizedTest(name = "Ошибка при: {0}")
    @MethodSource("invalidCardData")
    void shouldReturn400WhenCardDataIsInvalid(String description, CreateCardRequest createCardRequest, String expectedErrorMessage) {

        cardClient.createCard(adminToken, createCardRequest)
                .then()
                .spec(Specs.spec(400))
                .body("title", equalTo("Invalid payload request"))
                .body("errors[0].message", equalTo(expectedErrorMessage));
        ;

    }

    private static Stream<Arguments> invalidCardData() {
        return Stream.of(
                Arguments.of(
                        "Номер карты меньше 16 символов",
                        new CreateCardRequest(
                                "123",
                                LocalDate.now().plusYears(4),
                                new BigDecimal(1000),
                                Status.ACTIVE,
                                adminId
                        ),
                        "размер должен находиться в диапазоне от 16 до 16"
                ),
                Arguments.of(
                        "Дата истечения срока карты в прошлом",
                        new CreateCardRequest(
                                "1234123412341212",
                                LocalDate.of(2020, 10, 10),
                                new BigDecimal(1000),
                                Status.ACTIVE,
                                adminId
                        ),
                        "должно содержать дату, которая еще не наступила"
                ),
                Arguments.of(
                        "Баланс равен null",
                        new CreateCardRequest(
                                "1234123412341212",
                                LocalDate.now().plusYears(4),
                                null,
                                Status.ACTIVE,
                                adminId
                        ),
                        "не должно равняться null"
                )

        );
    }

}
