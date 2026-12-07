package dto.card.request;

import dto.card.RequestType;

import java.time.LocalDateTime;

public record CardRequestDto(
        Long id,
        Long cardId,
        Long userId,
        RequestType type,
        RequestStatus status,
        LocalDateTime createdAt
) {
}
