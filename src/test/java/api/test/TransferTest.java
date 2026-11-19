package api.test;

import api.client.AuthClient;
import api.client.CardClient;
import api.client.Specs;
import api.client.UserClient;
import api.dto.*;
import com.github.javafaker.CreditCardType;
import com.github.javafaker.Faker;
import io.restassured.RestAssured;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;


import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {
    private final static String ADMIN_EMAIL = "test.admin@test.com";
    private final static String ADMIN_PASSWORD = "123";
    private static CardClient cardClient = new CardClient();
    private static AuthClient authClient = new AuthClient();
    private static UserClient userClient = new UserClient();
    private static Faker faker = new Faker();
    private static long adminId;
    private long fromCardId;
    private long toCardId;
    private static String adminToken;
    private List<Long> cardsToDelete;

    @BeforeAll
    static void init() {
        RestAssured.baseURI = "http://localhost:8080";
        CreateUserRequest createUserRequest = new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.ofInstant(faker.date().birthday().toInstant(), ZoneId.systemDefault()),
                ADMIN_EMAIL,
                ADMIN_PASSWORD,
                Role.ADMIN
        );

        adminId = userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(201))
                .extract().jsonPath().getLong("id");

        adminToken = authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(200))
                .extract().as(AuthResponse.class).getAccessToken();

    }

    @BeforeEach
    public void beforeEach() {
        cardsToDelete = new ArrayList<>();

        CreateCardRequest fromCardCreateCardRequest = new CreateCardRequest(
                faker.finance().creditCard(CreditCardType.JCB).replaceAll("-", ""),
                LocalDate.now().plusYears(3),
                new BigDecimal(10000),
                Status.ACTIVE,
                adminId
        );
        CreateCardRequest toCardCreateCardRequest = new CreateCardRequest(
                faker.finance().creditCard(CreditCardType.JCB).replaceAll("-", ""),
                LocalDate.now().plusYears(3),
                new BigDecimal(5000),
                Status.ACTIVE,
                adminId
        );

        fromCardId = createdCard(adminToken, fromCardCreateCardRequest);
        toCardId = createdCard(adminToken, toCardCreateCardRequest);

        cardsToDelete.add(fromCardId);
        cardsToDelete.add(toCardId);

    }

    @AfterEach
    void tearDown() {
        if(adminToken != null) {
            for (Long id : cardsToDelete) {
                cardClient.deleteCard(adminToken, id);
            }
        }
    }

    @AfterAll
    static void deleteAdmin() {
        if(adminId != 0 && adminToken != null) {
            userClient.deleteUser(adminToken, adminId);
        }
    }

    private long createdCard(String token, CreateCardRequest createCardRequest) {
        return cardClient.createCard(token, createCardRequest)
                .then()
                .spec(Specs.spec(201))
                .extract().jsonPath().getLong("id");
    }

    private BigDecimal getBalance(String token, long id) {
        return cardClient.getCard(token, id)
                .then()
                .spec(Specs.spec(200))
                .extract().jsonPath().getObject("balance", BigDecimal.class);
    }




    @Test
    public void shouldTransferMoneyBetweenCards() {
        BigDecimal amount = new BigDecimal(100);



        BigDecimal senderBalanceBeforeTransfer = getBalance(adminToken, fromCardId);
        BigDecimal recipientBalanceBeforeTransfer = getBalance(adminToken, toCardId);

        cardClient.makeTransfer(adminToken, new TransferRequest(fromCardId, toCardId, amount))
                .then()
                .spec(Specs.spec(204));


        BigDecimal senderBalanceAfterTransfer = getBalance(adminToken, fromCardId);
        BigDecimal recipientBalanceAfterTransfer = getBalance(adminToken, toCardId);

        assertEquals(0, senderBalanceBeforeTransfer.subtract(amount).compareTo(senderBalanceAfterTransfer));
        assertEquals(0, recipientBalanceBeforeTransfer.add(amount).compareTo(recipientBalanceAfterTransfer));
    }

    @Test
    public void shouldRejectTransferWhenInsufficientFunds() {
        BigDecimal amount = new BigDecimal(2000000);

        cardClient.makeTransfer(adminToken, new TransferRequest(fromCardId, toCardId, amount))
                .then()
                .spec(Specs.spec(400))
                .body("title", Matchers.equalTo("Insufficient funds"));

    }

    @Test
    public void shouldReturn403WhenTransferWithoutToken() {
        BigDecimal amount = new BigDecimal(100);

        cardClient.makeTransferWithoutAuth(new TransferRequest(fromCardId, toCardId, amount))
                .then()
                .spec(Specs.spec(403));
    }

    @Test
    public void shouldReturn403WhenGetAnotherUsersCard() {
        long anotherCardId = 4L;

        cardClient.makeTransfer(adminToken, new TransferRequest(fromCardId, anotherCardId, new BigDecimal(100)))
                .then()
                .spec(Specs.spec(403))
                .body("title", Matchers.equalTo("User not owner provided card"));
    }

    @Test
    public void shouldReturn404WhenTransferToNonExistingCard() {
        long notExistsCardId = 1L;

        cardClient.makeTransfer(adminToken, new TransferRequest(fromCardId, notExistsCardId, new BigDecimal(100)))
                .then()
                .spec(Specs.spec(404))
                .body("title", Matchers.equalTo("Resource not found"));
    }

    @ParameterizedTest(name = "Ошибка при: {0}")
    @MethodSource("notActiveCardData")
    public void shouldRejectTransferWhenCardIsNotActive(String description,
                                                        Status fromCardStatus,
                                                        Status toCardStatus,
                                                        String expectedErrorMessage) {

        CreateCardRequest fromCardCreateCardRequest = new CreateCardRequest(
                faker.finance().creditCard(CreditCardType.JCB).replaceAll("-", ""),
                LocalDate.now().plusYears(3),
                new BigDecimal(10000),
                fromCardStatus,
                adminId
        );
        CreateCardRequest toCardCreateCardRequest = new CreateCardRequest(
                faker.finance().creditCard(CreditCardType.JCB).replaceAll("-", ""),
                LocalDate.now().plusYears(3),
                new BigDecimal(5000),
                toCardStatus,
                adminId
        );

        long senderCardId = createdCard(adminToken, fromCardCreateCardRequest);
        long recipientCardId = createdCard(adminToken, toCardCreateCardRequest);
        cardsToDelete.add(senderCardId);
        cardsToDelete.add(recipientCardId);

        cardClient.makeTransfer(adminToken, new TransferRequest(senderCardId, recipientCardId, new BigDecimal(100)))
                .then()
                .spec(Specs.spec(400))
                .body("title", Matchers.equalTo("Card is not active"))
                .body("detail", Matchers.equalTo(expectedErrorMessage));
    }

    private static Stream<Arguments> notActiveCardData() {
        return Stream.of(
                Arguments.of("Перевод с заблокированной карты",
                        Status.BLOCKED,
                        Status.ACTIVE,
                        "The card is BLOCKED"
                        ),
                Arguments.of("Перевод на заблокированную карту",
                        Status.ACTIVE,
                        Status.BLOCKED,
                        "The card is BLOCKED"
                ),
                Arguments.of("Перевод с заблокированной карты",
                        Status.EXPIRED,
                        Status.ACTIVE,
                        "The card is EXPIRED"
                ),
                Arguments.of("Перевод на заблокированную карту",
                        Status.ACTIVE,
                        Status.EXPIRED,
                        "The card is EXPIRED"
                )
        );
    }



}
