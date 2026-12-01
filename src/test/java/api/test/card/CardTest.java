package api.test.card;


import api.client.CardClient;
import api.client.Specs;
import api.data.factory.CardFactory;
import api.dto.card.CardDto;
import api.dto.card.CreateCardRequest;
import api.test.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;

@Epic("Bank REST API")
@Feature("Управление картами")
public class CardTest extends BaseApiTest {

    private final static CardClient cardClient = new CardClient();

    @Test
    @Story("Создание карты")
    @DisplayName("Успешное создание карты")
    void shouldCreateCardWhenDataIsValid() {
        CreateCardRequest createCardRequest = CardFactory.validCard(getAdminId());

        CardDto cardDto = cardClient.createCard(getAdminAccessToken(), createCardRequest)
                .then()
                .statusCode(201)
                .extract().as(CardDto.class);

        cleanExtension.addCardToDelete(cardDto.id());
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(cardDto.cardNumber()).isEqualTo("**** **** **** " + createCardRequest.getCardNumber().substring(12));
            softly.assertThat(cardDto.balance()).isEqualByComparingTo(createCardRequest.getBalance());
            softly.assertThat(cardDto.userId()).isEqualTo(createCardRequest.getUserId());
        });

    }


    @Story("Валидация данных карты")
    @DisplayName("400 при некорректных данных карты")
    @ParameterizedTest(name = "Ошибка при: {0}")
    @MethodSource("invalidCardData")
    void shouldReturn400WhenCardDataIsInvalid(String description,
                                              CreateCardRequest createCardRequest,
                                              String expectedErrorField) {

        cardClient.createCard(getAdminAccessToken(), createCardRequest)
                .then()
                .spec(Specs.spec(400))
                .log().all()
                .body("title", equalTo("Invalid payload request"))
                .body("errors.field", hasItem(expectedErrorField));

    }

    private static Stream<Arguments> invalidCardData() {
        return Stream.of(
                Arguments.of(
                        "Номер карты меньше 16 символов",
                        CardFactory.cardBuilder(getAdminId()).cardNumber("123").build(),
                        "cardNumber"
                ),
                Arguments.of(
                        "Дата истечения срока карты в прошлом",
                        CardFactory.cardBuilder(getAdminId()).expiryDate(LocalDate.now().minusYears(2)).build(),
                        "expiryDate"
                ),
                Arguments.of(
                        "Баланс равен null",
                        CardFactory.cardBuilder(getAdminId()).balance(null).build(),
                        "balance"
                )
        );
    }

}
