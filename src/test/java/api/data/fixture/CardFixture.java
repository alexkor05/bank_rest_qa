package api.data.fixture;

import api.client.CardClient;
import api.dto.CreateCardRequest;

public class CardFixture {
    private CardClient cardClient = new CardClient();
    private String accessToken;

    public CardFixture(String accessToken) {
        this.accessToken = accessToken;
    }

    public long createCard(CreateCardRequest createCardRequest) {
        return cardClient.createCard(accessToken, createCardRequest)
                .then()
                .statusCode(201)
                .extract().jsonPath().getLong("id");
    }
}
