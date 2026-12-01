package api.data.fixture;

import api.client.CardRequestClient;
import api.dto.card.request.CardRequestDto;
import api.dto.card.request.CardRequestInfo;
import io.qameta.allure.Step;

public class CardRequestFixture {
    private final CardRequestClient cardRequestClient = new CardRequestClient();

    @Step("Фикстура: создать заявку")
    public CardRequestDto createRequest(String token, CardRequestInfo cardRequestInfo){
        return cardRequestClient.createRequest(token, cardRequestInfo)
                .then()
                .statusCode(201)
                .extract().as(CardRequestDto.class);
    }

}
