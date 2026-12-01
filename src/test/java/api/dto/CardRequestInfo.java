package api.dto;

public record CardRequestInfo(
        Long cardId,
        RequestType requestType
) {
}
