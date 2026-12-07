package api.test.card.request;

import api.client.CardRequestClient;
import factory.CardFactory;
import factory.CardRequestFactory;
import factory.UserFactory;
import api.data.fixture.AuthFixture;
import api.data.fixture.CardFixture;
import api.data.fixture.CardRequestFixture;
import api.data.fixture.UserFixture;
import dto.card.CreateUserRequest;
import dto.card.RequestType;
import dto.card.Status;
import dto.card.request.CardRequestDto;
import dto.card.request.CardRequestInfo;
import api.test.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.assertj.core.api.SoftAssertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@Epic("Bank REST API")
@Feature("Создание и просмотр заявок пользователем")
public class UserCardRequestTest extends BaseApiTest {
    private final CardFixture cardFixture = new CardFixture(getAdminAccessToken());
    private final static UserFixture userFixture = new UserFixture();
    private final static AuthFixture authFixture = new AuthFixture();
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
    @Story("Создание заявки")
    @DisplayName("Успешное создание заявки на блокировку активной карты")
    void shouldReturn201WhenCreateBlockRequestForActiveCard() {

        CardRequestInfo cardRequestInfo = new CardRequestInfo(activeCardId, RequestType.BLOCK);
        CardRequestDto cardRequestDto = cardRequestClient.createRequest(userAccessToken, cardRequestInfo)
                .then()
                .statusCode(201)
                .extract().as(CardRequestDto.class);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(cardRequestDto.cardId()).isEqualTo(activeCardId);
            softly.assertThat(cardRequestDto.userId()).isEqualTo(userId);
            softly.assertThat(cardRequestDto.type()).isEqualTo(RequestType.BLOCK);
        });

    }

    @Test
    @Story("Создание заявки")
    @DisplayName("Успешное создание заявки на активирование заблоикрованной карты")
    void shouldReturn201WhenCreateActivateRequestForBlockedCard() {
        CardRequestInfo cardRequestInfo = CardRequestFactory.createActivateCardRequest(blockCardId);
        
        CardRequestDto cardRequestDto = cardRequestClient.createRequest(userAccessToken, cardRequestInfo)
                .then()
                .statusCode(201)
                .extract().as(CardRequestDto.class);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(cardRequestDto.cardId()).isEqualTo(blockCardId);
            softly.assertThat(cardRequestDto.userId()).isEqualTo(userId);
            softly.assertThat(cardRequestDto.type()).isEqualTo(RequestType.ACTIVATE);
        });
    }

    @Test
    @Story("Создание заявки")
    @DisplayName("Ошибка 400 при попытке создать заявку на блокировку уже заблоикрованной карты")
    void shouldReturn400WhenTryToBlockAlreadyBlockedCard() {

        CardRequestInfo cardRequestInfo = new CardRequestInfo(blockCardId, RequestType.BLOCK);

        long id = cardRequestClient.createRequest(userAccessToken, cardRequestInfo)
                .then()
                .statusCode(400)
                .body("detail", Matchers.equalTo("You can only block an active card."))
                .extract().jsonPath().getLong("cardId");

        assertThat(id).isEqualTo(blockCardId);
    }

    @Test
    @Story("Создание заявки")
    @DisplayName("Ошибка 400 при попытке создать заявку на активирование уже активированной карты")
    void shouldReturn400WhenTryToActivateAlreadyActiveCard() {
        CardRequestInfo cardRequestInfo = new CardRequestInfo(activeCardId, RequestType.ACTIVATE);

        long id = cardRequestClient.createRequest(userAccessToken, cardRequestInfo)
                .then()
                .statusCode(400)
                .body("detail", Matchers.equalTo("You can only activate a blocked card."))
                .extract().jsonPath().getLong("cardId");

        assertThat(id).isEqualTo(activeCardId);
    }


//    @Test
//    void shouldReturn400WhenPendingRequestAlreadyExists() {
//        long cardId = cardFixture.createCard(CardFactory.cardBuilder(userId).status(Status.ACTIVE).build());
//        cleanExtension.addCardToDelete(cardId);
//        CardRequestInfo cardRequestInfo = new CardRequestInfo(cardId, RequestType.ACTIVATE);
//    }

    @Test
    @Story("Создание заявки")
    @DisplayName("Ошибка 403 при попытке создать заявку без авторизации")
    void shouldReturn403WhenNoAuth() {

        cardRequestClient.createRequest("", CardRequestFactory.createBlockCardRequest(activeCardId))
                .then()
                .statusCode(403);

    }

    @Test
    @Story("Просмотр заявок")
    @DisplayName("Возврщается список заявок пользователя")
    void shouldReturn200WithUserRequests() {
        cardRequestFixture.createRequest(userAccessToken, CardRequestFactory.createBlockCardRequest(activeCardId));

        List<CardRequestDto> requestDtoList = cardRequestClient.findRequestsByUserId(userAccessToken)
                .then()
                .statusCode(200)
                .extract().jsonPath().getList("", CardRequestDto.class);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(requestDtoList).isNotNull();
            softly.assertThat(requestDtoList).hasSize(1);
        });
    }

    @Test
    @Story("Просмотр заявок")
    @DisplayName("Возвращается пустой список, если заявок у пользователя нет")
    void shouldReturnEmptyListWhenNoRequests() {
        List<CardRequestDto> requestDtoList = cardRequestClient.findRequestsByUserId(userAccessToken)
                .then()
                .statusCode(200)
                .extract().jsonPath().getList("", CardRequestDto.class);

        assertThat(requestDtoList).isEmpty();
    }
}
