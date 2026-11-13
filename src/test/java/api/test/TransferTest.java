package api.test;

import api.client.AuthClient;
import api.client.CardClient;
import api.client.SpecBuilder;
import api.dto.AuthResponse;
import api.dto.LoginRequest;
import api.dto.TransferRequest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {
    public CardClient cardClient = new CardClient();
    public AuthClient authClient = new AuthClient();
    public AuthResponse accessKey;

    @BeforeEach
    public void beforeEach() {
        RestAssured.baseURI = "http://localhost:8080";

        LoginRequest loginRequest = new LoginRequest("js1@gmail.com", "123");
        accessKey = authClient.auth(loginRequest)
                .then()
                .spec(SpecBuilder.spec(200))
                .extract().as(AuthResponse.class);
    }

    @Test
    public void successTransfer() {

        long userId = 1L;
        BigDecimal amount = new BigDecimal(100);
        long fromCardId = 4L;
        long toCardId = 5L;

        TransferRequest transferRequest = new TransferRequest(
                fromCardId,
                toCardId,
                amount,
                userId
        );


        BigDecimal senderBalanceBeforeTransfer = cardClient.getCard(accessKey.getAccessToken(), fromCardId)
                .then()
                .spec(SpecBuilder.spec(200))
                .extract().jsonPath().getObject("balance", BigDecimal.class);

        BigDecimal recipientBalanceBeforeTransfer = cardClient.getCard(accessKey.getAccessToken(), toCardId)
                .then()
                .spec(SpecBuilder.spec(200))
                .extract().jsonPath().getObject("balance", BigDecimal.class);



        cardClient.makeTransfer(accessKey.getAccessToken(), transferRequest)
                .then()
                .spec(SpecBuilder.spec(204));


        BigDecimal senderBalanceAfterTransfer = cardClient.getCard(accessKey.getAccessToken(), fromCardId)
                .then()
                .spec(SpecBuilder.spec(200))
                .extract().jsonPath().getObject("balance", BigDecimal.class);

        BigDecimal recipientBalanceAfterTransfer = cardClient.getCard(accessKey.getAccessToken(), toCardId)
                .then()
                .spec(SpecBuilder.spec(200))
                .extract().jsonPath().getObject("balance", BigDecimal.class);

        assertEquals(0, senderBalanceBeforeTransfer.subtract(amount).compareTo(senderBalanceAfterTransfer));
        assertEquals(0, recipientBalanceBeforeTransfer.add(amount).compareTo(recipientBalanceAfterTransfer));



    }

    @Test
    public void shouldRejectTransferWhenInsufficientFunds() {
        long userId = 1L;
        BigDecimal amount = new BigDecimal(2000000);
        long fromCardId = 4L;
        long toCardId = 5L;

        TransferRequest transferRequest = new TransferRequest(
                fromCardId,
                toCardId,
                amount,
                userId
        );


        cardClient.makeTransfer(accessKey.getAccessToken(), transferRequest)
                .then()
                .spec(SpecBuilder.spec(400))
                .body("title", Matchers.equalTo("Insufficient Funds"));

    }

    @Test
    public void checkTransferWithoutAuth() {
        long userId = 1L;
        BigDecimal amount = new BigDecimal(100);
        long fromCardId = 4L;
        long toCardId = 5L;

        TransferRequest transferRequest = new TransferRequest(
                fromCardId,
                toCardId,
                amount,
                userId
        );

        cardClient.makeTransferWithoutAuth(transferRequest)
                .then()
                .spec(SpecBuilder.spec(403));
    }


}
