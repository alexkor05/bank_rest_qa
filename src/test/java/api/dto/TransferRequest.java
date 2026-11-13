package api.dto;

import java.math.BigDecimal;

public class TransferRequest {
    Long fromCardId;
    Long toCardId;
    BigDecimal amount;
    Long userId;

    public TransferRequest(Long fromCardId, Long toCardId, BigDecimal amount, Long userId) {
        this.fromCardId = fromCardId;
        this.toCardId = toCardId;
        this.amount = amount;
        this.userId = userId;
    }

    public TransferRequest() {
    }

    public Long getFromCardId() {
        return fromCardId;
    }

    public void setFromCardId(Long fromCardId) {
        this.fromCardId = fromCardId;
    }

    public Long getToCardId() {
        return toCardId;
    }

    public void setToCardId(Long toCardId) {
        this.toCardId = toCardId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
