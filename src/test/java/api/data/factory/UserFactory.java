package api.data.factory;

import api.config.Config;
import api.dto.CreateUserRequest;
import api.dto.Role;
import com.github.javafaker.Faker;

import java.time.LocalDate;

public class UserFactory {
    private static Faker faker = new Faker();

    public static CreateUserRequest validUser(){
        return new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.now().minusYears(27),
                faker.internet().emailAddress(),
                "123",
                Role.USER
        );
    }

    public static CreateUserRequest admin(){
        return new CreateUserRequest(
                faker.name().firstName(),
                faker.name().lastName(),
                LocalDate.now().minusYears(27),
                Config.get("admin.testEmail"),
                Config.get("admin.testPassword"),
                Role.ADMIN
        );
    }

}
