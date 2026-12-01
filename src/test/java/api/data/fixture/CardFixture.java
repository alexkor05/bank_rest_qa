package api.data.fixture;

import api.client.CardClient;
import api.dto.card.CreateCardRequest;
import io.qameta.allure.Step;

public class CardFixture {
    private CardClient cardClient = new CardClient();
    private String accessToken;

    public CardFixture(String accessToken) {
        this.accessToken = accessToken;
    }

    @Step("Фикстура: создать карту")
    public long createCard(CreateCardRequest createCardRequest) {
        return cardClient.createCard(accessToken, createCardRequest)
                .then()
                .statusCode(201)
                .extract().jsonPath().getLong("id");
    }
}
