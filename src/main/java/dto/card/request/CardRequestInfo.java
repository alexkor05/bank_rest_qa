package dto.card.request;

import dto.card.RequestType;

public record CardRequestInfo(
        Long cardId,
        RequestType requestType
) {
}
