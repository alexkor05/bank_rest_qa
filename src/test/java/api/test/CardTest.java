package api.test;


import api.client.CardClient;
import api.client.Specs;
import api.data.factory.CardFactory;
import api.dto.*;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;

public class CardTest extends BaseApiTest {

    private final static CardClient cardClient = new CardClient();

    @Test
    void shouldCreateCardWhenDataIsValid() {

        CreateCardRequest createCardRequest = CardFactory.validAdminCard();

        ValidatableResponse response = cardClient.createCard(getAccessToken(), createCardRequest)
                .then()
                .spec(Specs.spec(201));

        long cardId = response.extract().jsonPath().getLong("id");
        cleanExtension.addCardToDelete(cardId);

        response.body("cardNumber", equalTo("**** **** **** " + createCardRequest.getCardNumber().substring(12)))
                .body("balance", equalTo(createCardRequest.getBalance()))
                .body("userId", equalTo(BigInteger.valueOf(createCardRequest.getUserId())));
    }


    @ParameterizedTest(name = "Ошибка при: {0}")
    @MethodSource("invalidCardData")
    void shouldReturn400WhenCardDataIsInvalid(String description, CreateCardRequest createCardRequest, String expectedErrorMessage) {

        cardClient.createCard(getAccessToken(), createCardRequest)
                .then()
                .spec(Specs.spec(400))
                .body("title", equalTo("Invalid payload request"))
                .body("errors[0].message", equalTo(expectedErrorMessage));
    }

    private static Stream<Arguments> invalidCardData() {
        return Stream.of(
                Arguments.of(
                        "Номер карты меньше 16 символов",
                        CardFactory.card().cardNumber("123").build(),
                        "размер должен находиться в диапазоне от 16 до 16"
                ),
                Arguments.of(
                        "Дата истечения срока карты в прошлом",
                        CardFactory.card().expiryDate(LocalDate.now().minusYears(2)).build(),
                        "должно содержать дату, которая еще не наступила"
                ),
                Arguments.of(
                        "Баланс равен null",
                        CardFactory.card().balance(null).build(),
                        "не должно равняться null"
                )

        );
    }

}
