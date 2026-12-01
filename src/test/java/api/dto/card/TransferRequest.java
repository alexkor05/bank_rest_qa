package api.dto.card;

import java.math.BigDecimal;

public class TransferRequest {
    private Long fromCardId;
    private Long toCardId;
    private BigDecimal amount;

    public TransferRequest(Long fromCardId, Long toCardId, BigDecimal amount) {
        this.fromCardId = fromCardId;
        this.toCardId = toCardId;
        this.amount = amount;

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

    @Override
    public String toString() {
        return "TransferRequest{" +
                "fromCardId=" + fromCardId +
                ", toCardId=" + toCardId +
                ", amount=" + amount +
                '}';
    }
}
