package api.test.card;


import api.client.CardClient;
import api.client.Specs;
import api.data.factory.CardFactory;
import api.data.factory.UserFactory;
import api.data.fixture.CardFixture;
import api.data.fixture.UserFixture;
import api.dto.card.Status;
import api.dto.card.TransferRequest;
import api.test.BaseApiTest;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.stream.Stream;

@Epic("Bank REST API")
@Feature("Денежные переводы")
public class TransferTest extends BaseApiTest {
    private static CardFixture cardFixture;
    private UserFixture userFixture= new UserFixture();
    private static CardClient cardClient = new CardClient();

    private long fromCardId;
    private long toCardId;


    @BeforeAll
    static void init() {
        cardFixture = new CardFixture(getAdminAccessToken());
    }

    @BeforeEach
    public void beforeEach() {
        fromCardId = cardFixture.createCard(CardFactory.validCard(getAdminId()));
        cleanExtension.addCardToDelete(fromCardId);

        toCardId = cardFixture.createCard(CardFactory.validCard(getAdminId()));
        cleanExtension.addCardToDelete(toCardId);
    }

    @Step("Получить баланс карты id={id}")
    private BigDecimal getBalance(String token, long id) {
        return cardClient.getCard(token, id)
                .then()
                .spec(Specs.spec(200))
                .extract().jsonPath().getObject("balance", BigDecimal.class);
    }

    @Story("Перевод между своими картами")
    @Severity(SeverityLevel.CRITICAL)
    @Test
    @DisplayName("Успешный перевод между своими картами")
    @Description("Баланс отправителя уменьшается на сумму перевода, баланс получателя увеличивается на неё же")
    public void shouldTransferMoneyBetweenCards() {
        BigDecimal amount = BigDecimal.valueOf(100);
        BigDecimal senderBalanceBeforeTransfer = getBalance(getAdminAccessToken(), fromCardId);
        BigDecimal recipientBalanceBeforeTransfer = getBalance(getAdminAccessToken(), toCardId);

        cardClient.makeTransfer(getAdminAccessToken(), new TransferRequest(fromCardId, toCardId, amount))
                .then()
                .spec(Specs.spec(204));

        BigDecimal senderBalanceAfterTransfer = getBalance(getAdminAccessToken(), fromCardId);
        BigDecimal recipientBalanceAfterTransfer = getBalance(getAdminAccessToken(), toCardId);

        Assertions.assertThat(senderBalanceBeforeTransfer.subtract(amount)).isEqualByComparingTo(senderBalanceAfterTransfer);
        Assertions.assertThat(recipientBalanceBeforeTransfer.add(amount)).isEqualByComparingTo(recipientBalanceAfterTransfer);

    }

    @Story("Перевод между своими картами")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Перевод при недостатке средств")
    @Description("Перевод на сумму больше баланса отклоняется с ошибкой Insufficient funds")
    @Test
    public void shouldRejectTransferWhenInsufficientFunds() {
        BigDecimal amount = BigDecimal.valueOf(2000000);

        cardClient.makeTransfer(getAdminAccessToken(), new TransferRequest(fromCardId, toCardId, amount))
                .then()
                .spec(Specs.spec(400))
                .body("title", Matchers.equalTo("Insufficient funds"));
    }

    @Story("Перевод между своими картами")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Перевод без токена авторизации")
    @Test
    public void shouldReturn403WhenTransferWithoutToken() {

        cardClient.makeTransferWithoutAuth(new TransferRequest(fromCardId, toCardId, BigDecimal.valueOf(100)))
                .then()
                .spec(Specs.spec(403));
    }


    @Story("Права доступа к картам")
    @Severity(SeverityLevel.BLOCKER)
    @Test
    @DisplayName("Перевод на карту другого пользователя")
    @Description("Нельзя перевести деньги на карту, владельцем которой не являешься")
    public void shouldReturn403WhenTransferToAnotherUsersCard() {
        long anotherUser = userFixture.createUser(UserFactory.validUser());
        cleanExtension.addUserToDelete(anotherUser);

        long anotherUserCardId = cardFixture.createCard(CardFactory.cardBuilder(anotherUser).build());
        cleanExtension.addCardToDelete(anotherUserCardId);

        cardClient.makeTransfer(getAdminAccessToken(), new TransferRequest(fromCardId, anotherUserCardId, BigDecimal.valueOf(100)))
                .then()
                .spec(Specs.spec(403))
                .body("title", Matchers.equalTo("User not owner provided card"));
    }

    @Story("Права доступа к картам")
    @Severity(SeverityLevel.MINOR)
    @Test
    @DisplayName("Перевод на несуществующую карту")
    public void shouldReturn404WhenTransferToNonExistingCard() {
        long deletedCardId = cardFixture.createCard(CardFactory.validCard(getAdminId()));
        cleanExtension.addCardToDelete(deletedCardId);

        cardClient.deleteCard(getAdminAccessToken(), deletedCardId)
                .then()
                .statusCode(204);

        cardClient.makeTransfer(getAdminAccessToken(),
                        new TransferRequest(fromCardId, deletedCardId, BigDecimal.valueOf(100)))
                .then()
                .spec(Specs.spec(404))
                .body("title", Matchers.equalTo("Resource not found"));
    }

    @Story("Переводы по неактивным картам")
    @ParameterizedTest(name = "Ошибка при: {0}")
    @MethodSource("notActiveCardData")
    @DisplayName("Перевод по заблокированной или просроченной карте")
    public void shouldRejectTransferWhenCardIsNotActive( @Param(name = "Описание") String description,
                                                        @Param(name = "Статус карты, с котрой переводят") Status fromCardStatus,
                                                        @Param(name = "Статус карты, на которую переводят") Status toCardStatus,
                                                        @Param(name = "Ожидаемая ошибка") String expectedErrorMessage) {

        long senderCardId = cardFixture.createCard(CardFactory.cardBuilder(getAdminId()).status(fromCardStatus).build());
        cleanExtension.addCardToDelete(senderCardId);
        long recipientCardId = cardFixture.createCard(CardFactory.cardBuilder(getAdminId()).status(toCardStatus).build());
        cleanExtension.addCardToDelete(recipientCardId);


        cardClient.makeTransfer(getAdminAccessToken(), new TransferRequest(senderCardId, recipientCardId, BigDecimal.valueOf(100)))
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
