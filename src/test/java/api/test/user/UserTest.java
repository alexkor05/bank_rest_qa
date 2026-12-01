package api.test.user;

import api.client.AuthClient;
import api.client.Specs;
import api.client.UserClient;
import api.data.factory.UserFactory;
import api.data.fixture.UserFixture;
import api.dto.card.CreateUserRequest;
import api.dto.auth.LoginRequest;

import api.dto.user.UserDto;
import api.test.BaseApiTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;

@Epic("Bank REST API")
@Feature("Управление пользователями")
public class UserTest extends BaseApiTest {

    private final UserClient userClient = new UserClient();
    private final AuthClient authClient = new AuthClient();
    private final UserFixture userFixture = new UserFixture();


    @Test
    @Story("Создание пользователя")
    @DisplayName("Успешное создание пользователя")
    void shouldCreateUserWhenDataIsValid() {

        CreateUserRequest createUserRequest = UserFactory.validUser();
        UserDto user = userClient.createUser(createUserRequest)
                .then()
                .statusCode(201)
                .extract().as(UserDto.class);
        cleanExtension.addUserToDelete(user.id());

        SoftAssertions.assertSoftly(
                softly -> {
                    softly.assertThat(user.firstname()).isEqualTo(createUserRequest.getFirstname());
                    softly.assertThat(user.lastname()).isEqualTo(createUserRequest.getLastname());
                    softly.assertThat(user.email()).isEqualTo(createUserRequest.getEmail());
                }
        );
    }

    @Story("Создание пользователя")
    @Test
    @DisplayName("Ошибка при создании пользователя с существующим email")
    void shouldReturnErrorWhenEmailAlreadyExists() {

        CreateUserRequest createUserRequest = UserFactory.validUser();
        long userId = userFixture.createUser(createUserRequest);
        cleanExtension.addUserToDelete(userId);

        userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(400))
                .body("title", equalTo("Email already exists"))
                .body("email", equalTo(createUserRequest.getEmail()));


    }

    @Story("Удаление пользователя")
    @Test
    @DisplayName("Пользователь не может войти после удаления аккаунта")
    void shouldNotLoginAfterUserDeleted() {

        CreateUserRequest createUserRequest = UserFactory.validUser();
        long userId = userFixture.createUser(createUserRequest);
        cleanExtension.addUserToDelete(userId);

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(200));


        userClient.deleteUser(getAdminAccessToken(), userId)
                .then()
                .spec(Specs.spec(204));

        authClient.auth(new LoginRequest(createUserRequest.getEmail(), createUserRequest.getPassword()))
                .then()
                .spec(Specs.spec(403));
    }


    @Story("Валидация данных пользователя")
    @ParameterizedTest(name = "Error in : {0}")
    @MethodSource("invalidUserData")
    @DisplayName("400 при некорректных данных пользователя")
    void shouldReturn400WhenUserDataIsInvalid(String description,
                                              CreateUserRequest createUserRequest,
                                              String expectedErrorField) {
        userClient.createUser(createUserRequest)
                .then()
                .spec(Specs.spec(400))
                .body("detail", equalTo("Validation failed"))
                .body("title", equalTo("Invalid payload request"))
                .body("errors.field", hasItem(expectedErrorField));
    }

    private static Stream<Arguments> invalidUserData() {
        return Stream.of(
                Arguments.of(
                        "Firstname is blank",
                        UserFactory.user().firstname("").build(),
                        "firstname"
                ),
                Arguments.of(
                        "Lastname is blank",
                        UserFactory.user().lastname("").build(),
                        "lastname"
                ),
                Arguments.of(
                        "Password is blank",
                        UserFactory.user().password("").build(),
                        "password"
                ),
                Arguments.of(
                        "Email format is invalid",
                        UserFactory.user().email("email@").build(),
                        "email"
                ),
                Arguments.of(
                        "Birthdate in future",
                        UserFactory.user().birthDate(LocalDate.now().plusDays(2)).build(),
                        "birthDate"
                ),
                Arguments.of(
                        "Birthdate missing",
                        UserFactory.user().birthDate(null).build(),
                        "birthDate"
                ),
                Arguments.of(
                        "Role missing",
                        UserFactory.user().role(null).build(),
                        "role"
                )


        );
    }


}
