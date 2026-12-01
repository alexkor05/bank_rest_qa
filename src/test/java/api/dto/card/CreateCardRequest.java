package api.dto.card;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateCardRequest {
    private String cardNumber;
    private LocalDate expiryDate;
    private BigDecimal balance;
    private Status status;
    private Long userId;

    public CreateCardRequest(String cardNumber, LocalDate expiryDate, BigDecimal balance, Status status, Long userId) {
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
        this.balance = balance;
        this.status = status;
        this.userId = userId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
