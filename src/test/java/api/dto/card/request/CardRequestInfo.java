package api.dto.card.request;

import api.dto.card.RequestType;

public record CardRequestInfo(
        Long cardId,
        RequestType requestType
) {
}
