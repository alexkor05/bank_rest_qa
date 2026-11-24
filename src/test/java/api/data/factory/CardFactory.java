package api.data.factory;


import api.config.Config;
import api.dto.CreateCardRequest;
import api.dto.Status;
import com.github.javafaker.CreditCardType;
import com.github.javafaker.Faker;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CardFactory {
    private static final Faker FAKER = new Faker();
    private static final long DEFAULT_USER_ID = Long.parseLong(Config.get("admin.testId"));


    public static CreateCardRequest validAdminCard(){
        return card().build();
    }

    public static CardBuilder card() {
        return new CardBuilder();
    }

    public static class CardBuilder {
        private String cardNumber = FAKER.finance().creditCard(CreditCardType.JCB).replaceAll("-", "");
        private LocalDate expiryDate = LocalDate.now().plusYears(4);
        private BigDecimal balance = BigDecimal.valueOf(1000.02);
        private Status status = Status.ACTIVE;
        private long userId = DEFAULT_USER_ID;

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

        public CardBuilder userId(long userId) {
            this.userId = userId;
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
