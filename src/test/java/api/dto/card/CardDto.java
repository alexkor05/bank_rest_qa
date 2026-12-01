package api.dto.card;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardDto(
        Long id,
        String cardNumber,
        LocalDate expiryDate,
        BigDecimal balance,
        Status status,
        Long userId
) {
}
