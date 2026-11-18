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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;


import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {
    private CardClient cardClient = new CardClient();
    private AuthClient authClient = new AuthClient();
    private UserClient userClient = new UserClient();
    private Faker faker = new Faker();
    private long adminId;
    private long fromCardId;
    private long toCardId;
    private String adminToken;


    @BeforeEach
    public void beforeEach() {
        RestAssured.baseURI = "http://localhost:8080";

        CreateUserRequest createUserRequest = new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.ofInstant(faker.date().birthday().toInstant(), ZoneId.systemDefault()),
                faker.internet().emailAddress(),
                "123",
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

        CreateCardRequest senderCard = new CreateCardRequest(
                faker.finance().creditCard(CreditCardType.JCB).replaceAll("-", ""),
                LocalDate.now().plusYears(3),
                new BigDecimal(10000),
                Status.ACTIVE,
                adminId
        );
        CreateCardRequest recipientCard = new CreateCardRequest(
                faker.finance().creditCard(CreditCardType.JCB).replaceAll("-", ""),
                LocalDate.now().plusYears(3),
                new BigDecimal(5000),
                Status.ACTIVE,
                adminId
        );

        fromCardId = createdCard(adminToken, senderCard);
        toCardId = createdCard(adminToken, recipientCard);

    }

    @AfterEach
    void tearDown() {
        if(adminToken != null) {
            cardClient.deleteCard(adminToken, fromCardId)
                    .then()
                    .spec(Specs.spec(204));
            cardClient.deleteCard(adminToken, toCardId)
                    .then()
                    .spec(Specs.spec(204));
            userClient.deleteUser(adminToken, adminId)
                    .then()
                    .spec(Specs.spec(204));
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
    public void successTransfer() {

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
    public void checkTransferWithoutAuth() {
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




}
