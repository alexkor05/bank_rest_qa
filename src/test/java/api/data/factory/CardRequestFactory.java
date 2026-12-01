package api.data.factory;

import api.dto.card.request.CardRequestInfo;
import api.dto.card.RequestType;

public class CardRequestFactory {

    public static CardRequestInfo createBlockCardRequest(long userId) {
        return new CardRequestInfo(userId, RequestType.BLOCK);
    }
    public static CardRequestInfo createActivateCardRequest(long userId) {
        return new CardRequestInfo(userId, RequestType.ACTIVATE);
    }
}
