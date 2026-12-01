package api.data.factory;

import api.dto.card.CreateUserRequest;
import api.dto.user.Role;
import com.github.javafaker.Faker;

import java.time.LocalDate;

public class UserFactory {
    private static final Faker faker = new Faker();

    public static CreateUserRequest validUser(){
        return user().build();
    }

    public static UserBuilder user(){
        return new UserBuilder();
    }

    public static class  UserBuilder {
        private String firstname = faker.name().firstName();
        private String lastname = faker.name().lastName();
        private LocalDate birthDate = LocalDate.now().minusYears(27);
        private String email = faker.internet().emailAddress();
        private String password = "123";
        private Role role = Role.USER;

        public UserBuilder firstname(String firstname){
            this.firstname = firstname;
            return this;
        }
        public UserBuilder lastname(String lastname){
            this.lastname = lastname;
            return this;
        }

        public UserBuilder birthDate(LocalDate date) {
            this.birthDate = date;
            return this;
        }

        public UserBuilder email(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder password(String password) {
            this.password = password;
            return this;
        }

        public UserBuilder role(Role role) {
            this.role = role;
            return this;
        }


        public CreateUserRequest build() {
            return new CreateUserRequest(
                    firstname,
                    lastname,
                    birthDate,
                    email,
                    password,
                    role
            );
        }
    }
}
