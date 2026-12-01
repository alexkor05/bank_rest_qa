package api.data.factory;


import api.dto.card.CreateCardRequest;
import api.dto.card.Status;
import com.github.javafaker.Faker;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CardFactory {
    private static final Faker faker = new Faker();

    public static CreateCardRequest validCard(long userId){
        return cardBuilder(userId).build();
    }

    public static CardBuilder cardBuilder(long userId) {
        return new CardBuilder(userId);
    }

    public static class CardBuilder {
        private String cardNumber = faker.number().digits(16);
        private LocalDate expiryDate = LocalDate.now().plusYears(4);
        private BigDecimal balance = BigDecimal.valueOf(1000.02);
        private Status status = Status.ACTIVE;
        private long userId;

        public CardBuilder(long userId) {
            this.userId = userId;
        }

        public CardBuilder cardNumber(String cardNumber) {
            this.cardNumber = cardNumber;
            return this;
        }

        public CardBuilder expiryDate(LocalDate expireDate) {
            this.expiryDate = expireDate;
            return this;
        }

        public CardBuilder balance(BigDecimal balance) {
            this.balance = balance;
            return this;
        }

        public CardBuilder status(Status status) {
            this.status = status;
            return this;
        }

        public CreateCardRequest build() {
            return new CreateCardRequest(
                    cardNumber,
                    expiryDate,
                    balance,
                    status,
                    userId
            );
        }



    }


}
