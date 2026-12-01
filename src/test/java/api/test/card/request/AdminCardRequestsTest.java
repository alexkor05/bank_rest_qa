package api.test.card.request;

import api.client.CardClient;
import api.client.CardRequestClient;
import api.data.factory.CardFactory;
import api.data.factory.CardRequestFactory;
import api.data.factory.UserFactory;
import api.data.fixture.AuthFixture;
import api.data.fixture.CardFixture;
import api.data.fixture.CardRequestFixture;
import api.data.fixture.UserFixture;
import api.dto.card.CardDto;
import api.dto.card.CreateUserRequest;
import api.dto.card.RequestType;
import api.dto.card.Status;
import api.dto.card.request.AdminAction;
import api.dto.card.request.CardRequestDto;
import api.dto.card.request.ProcessCardRequestDto;
import api.dto.card.request.RequestStatus;
import api.test.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.assertj.core.api.SoftAssertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;

@Epic("Bank REST API")
@Feature("Обработка заявок")
public class AdminCardRequestsTest extends BaseApiTest {
    private final CardFixture cardFixture = new CardFixture(getAdminAccessToken());
    private final static UserFixture userFixture = new UserFixture();
    private final static AuthFixture authFixture = new AuthFixture();
    private final CardClient cardClient = new CardClient();
    private final CardRequestClient cardRequestClient = new CardRequestClient();
    private final CardRequestFixture cardRequestFixture = new CardRequestFixture();

    private static long userId;
    private static String userAccessToken;

    private long activeCardId;
    private long blockCardId;

    @BeforeAll
    public static void init() {
        CreateUserRequest createUserRequest = UserFactory.validUser();
        userId = userFixture.createUser(createUserRequest);
        userAccessToken = authFixture.auth(createUserRequest.getEmail(), createUserRequest.getPassword()).getAccessToken();
    }

    @BeforeEach
    public void prepareData() {
        activeCardId = cardFixture.createCard(CardFactory.cardBuilder(userId).status(Status.ACTIVE).build());
        cleanExtension.addCardToDelete(activeCardId);

        blockCardId = cardFixture.createCard(CardFactory.cardBuilder(userId).status(Status.BLOCKED).build());
        cleanExtension.addCardToDelete(blockCardId);

    }

    @AfterAll
    public static void clean() {
        userFixture.deleteUser(getAdminAccessToken(), userId);
    }



    @Test
    @Story("Обработка заявки")
    @DisplayName("Одобрение запроса на блокировку активированной карты")
    void shouldReturn200WhenApproveBlockRequest() {
        CardRequestDto blockRequest = cardRequestFixture.createRequest(userAccessToken, CardRequestFactory.createBlockCardRequest(activeCardId));

        ProcessCardRequestDto processCardRequestDto = new ProcessCardRequestDto(blockRequest.id(), AdminAction.APPROVE);

        CardRequestDto cardRequestDto = cardRequestClient.processRequest(getAdminAccessToken(), processCardRequestDto)
                .then()
                .statusCode(200)
                .extract().as(CardRequestDto.class);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(cardRequestDto.id()).isEqualTo(blockRequest.id());
            softly.assertThat(cardRequestDto.status()).isEqualTo(RequestStatus.APPROVED);
            softly.assertThat(cardRequestDto.type()).isEqualTo(RequestType.BLOCK);
        });

    }

    @Test
    @Story("Обработка заявки")
    @DisplayName("Отклонение запроса на блокировку активированной карты")
    void shouldReturn200WhenRejectRequest() {
        CardRequestDto blockRequest = cardRequestFixture.createRequest(userAccessToken, CardRequestFactory.createBlockCardRequest(activeCardId));

        ProcessCardRequestDto processCardRequestDto = new ProcessCardRequestDto(blockRequest.id(), AdminAction.REJECT);

        CardRequestDto cardRequestDto = cardRequestClient.processRequest(getAdminAccessToken(), processCardRequestDto)
                .then()
                .statusCode(200)
                .extract().as(CardRequestDto.class);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(cardRequestDto.id()).isEqualTo(blockRequest.id());
            softly.assertThat(cardRequestDto.status()).isEqualTo(RequestStatus.REJECTED);
            softly.assertThat(cardRequestDto.type()).isEqualTo(RequestType.BLOCK);
        });

    }

    @Test
    @Story("Обработка заявки")
    @DisplayName("Статус карты должен поменяться с ACTIVE на BLOCKED после одобрения заявки на блокировку")
    void shouldChangeCardStatusToBlockedAfterApproveBlock() {
        CardRequestDto blockRequest = cardRequestFixture.createRequest(userAccessToken, CardRequestFactory.createBlockCardRequest(activeCardId));

        ProcessCardRequestDto processCardRequestDto = new ProcessCardRequestDto(blockRequest.id(), AdminAction.APPROVE);

        cardRequestClient.processRequest(getAdminAccessToken(), processCardRequestDto)
                .then()
                .statusCode(200);

        cardClient.getCard(userAccessToken, blockRequest.cardId())
                .then()
                .statusCode(200)
                .body("status", Matchers.equalTo("BLOCKED"));

    }

}
