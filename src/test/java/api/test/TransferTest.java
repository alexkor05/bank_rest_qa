package api.test;


import api.client.CardClient;
import api.client.Specs;
import api.data.factory.CardFactory;
import api.data.factory.UserFactory;
import api.data.fixture.CardFixture;
import api.data.fixture.UserFixture;
import api.dto.*;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.stream.Stream;


import static org.junit.jupiter.api.Assertions.*;

public class TransferTest extends BaseApiTest{
    private static CardFixture cardFixture;
    private UserFixture userFixture= new UserFixture();

    private static CardClient cardClient = new CardClient();

    private long fromCardId;
    private long toCardId;
    private long anotherUserCardId;



    @BeforeAll
    static void init() {
        cardFixture = new CardFixture(getAccessToken());
    }

    @BeforeEach
    public void beforeEach() {
        fromCardId = cardFixture.createCard(CardFactory.validAdminCard());
        cleanExtension.addCardToDelete(fromCardId);

        toCardId = cardFixture.createCard(CardFactory.validAdminCard());
        cleanExtension.addCardToDelete(toCardId);

        long anotherUser = userFixture.createUser(UserFactory.validUser());
        cleanExtension.addUserToDelete(anotherUser);

        anotherUserCardId = cardFixture.createCard(CardFactory.card().userId(anotherUser).build());
        cleanExtension.addCardToDelete(anotherUserCardId);


    }

    private BigDecimal getBalance(String token, long id) {
        return cardClient.getCard(token, id)
                .then()
                .spec(Specs.spec(200))
                .extract().jsonPath().getObject("balance", BigDecimal.class);
    }


    @Test
    public void shouldTransferMoneyBetweenCards() {
        BigDecimal amount = BigDecimal.valueOf(100);
        BigDecimal senderBalanceBeforeTransfer = getBalance(getAccessToken(), fromCardId);
        BigDecimal recipientBalanceBeforeTransfer = getBalance(getAccessToken(), toCardId);

        cardClient.makeTransfer(getAccessToken(), new TransferRequest(fromCardId, toCardId, amount))
                .then()
                .spec(Specs.spec(204));

        BigDecimal senderBalanceAfterTransfer = getBalance(getAccessToken(), fromCardId);
        BigDecimal recipientBalanceAfterTransfer = getBalance(getAccessToken(), toCardId);

        assertEquals(0, senderBalanceBeforeTransfer.subtract(amount).compareTo(senderBalanceAfterTransfer));
        assertEquals(0, recipientBalanceBeforeTransfer.add(amount).compareTo(recipientBalanceAfterTransfer));
    }

    @Test
    public void shouldRejectTransferWhenInsufficientFunds() {
        BigDecimal amount = BigDecimal.valueOf(2000000);

        cardClient.makeTransfer(getAccessToken(), new TransferRequest(fromCardId, toCardId, amount))
                .then()
                .spec(Specs.spec(400))
                .body("title", Matchers.equalTo("Insufficient funds"));
    }

    @Test
    public void shouldReturn403WhenTransferWithoutToken() {

        cardClient.makeTransferWithoutAuth(new TransferRequest(fromCardId, toCardId, BigDecimal.valueOf(100)))
                .then()
                .spec(Specs.spec(403));
    }

    @Test
    public void shouldReturn403WhenTransferToAnotherUsersCard() {
        cardClient.makeTransfer(getAccessToken(), new TransferRequest(fromCardId, anotherUserCardId, BigDecimal.valueOf(100)))
                .then()
                .spec(Specs.spec(403))
                .body("title", Matchers.equalTo("User not owner provided card"));
    }

    @Test
    public void shouldReturn404WhenTransferToNonExistingCard() {
        long deletedCardId = cardFixture.createCard(CardFactory.validAdminCard());
        cleanExtension.addCardToDelete(deletedCardId);

        cardClient.deleteCard(getAccessToken(), deletedCardId)
                .then()
                .statusCode(204);



        cardClient.makeTransfer(getAccessToken(), new TransferRequest(fromCardId, deletedCardId, BigDecimal.valueOf(100)))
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

        long senderCardId = cardFixture.createCard(CardFactory.card().status(fromCardStatus).build());
        cleanExtension.addCardToDelete(senderCardId);
        long recipientCardId = cardFixture.createCard(CardFactory.card().status(toCardStatus).build());
        cleanExtension.addCardToDelete(recipientCardId);

        cardClient.makeTransfer(getAccessToken(), new TransferRequest(senderCardId, recipientCardId, BigDecimal.valueOf(100)))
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
                Arguments.of("Перевод с карты, срок действия которой истек",
                        Status.EXPIRED,
                        Status.ACTIVE,
                        "The card is EXPIRED"
                ),
                Arguments.of("Перевод на карту, срок действия которой истек",
                        Status.ACTIVE,
                        Status.EXPIRED,
                        "The card is EXPIRED"
                )
        );
    }



}
