package api.data.factory;

import api.config.Config;
import api.dto.CreateUserRequest;
import api.dto.Role;
import com.github.javafaker.Faker;

import java.time.LocalDate;

public class UserFactory {
    private static Faker faker = new Faker();

//    public static CreateUserRequest validUser(){
//        return new CreateUserRequest(
//                faker.name().firstName(),
//                faker.name().lastName(),
//                LocalDate.now().minusYears(27),
//                faker.internet().emailAddress(),
//                "123",
//                Role.USER
//        );
//    }
    public static CreateUserRequest validUser(){
        return user().build();
    }

//    public static CreateUserRequest admin(){
//        return new CreateUserRequest(
//                faker.name().firstName(),
//                faker.name().lastName(),
//                LocalDate.now().minusYears(27),
//                Config.get("admin.testEmail"),
//                Config.get("admin.testPassword"),
//                Role.ADMIN
//        );
//    }
//    public static CreateUserRequest admin(){
//        return user().email(Config.get("admin.testEmail"))
//                .password(Config.get("admin.testPassword"))
//                .role(Role.ADMIN)
//                .build();
//    }

    public static UserBuilder user(){
        return new UserBuilder();
    }

    public static class  UserBuilder {
        private String firstname = faker.name().firstName();
        private String lastname = faker.name().lastName();
        private LocalDate birtdate = LocalDate.now().minusYears(27);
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

        public UserBuilder birthdate(LocalDate date) {
            this.birtdate = date;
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
                    birtdate,
                    email,
                    password,
                    role
            );
        }
    }
}
