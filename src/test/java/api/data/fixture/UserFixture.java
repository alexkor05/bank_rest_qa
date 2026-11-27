package api.data.fixture;

import api.client.UserClient;
import api.data.factory.UserFactory;
import api.dto.CreateUserRequest;
import io.qameta.allure.Step;

public class UserFixture {
    private UserClient userClient = new UserClient();

    @Step("Фикстура: создать пользователя")
    public long createUser(CreateUserRequest createUserRequest) {
        return userClient.createUser(createUserRequest)
                .then()
                .statusCode(201)
                .extract()
                .jsonPath().getLong("id");
    }

    @Step("Фикстура: удалить пользователя")
    public void deleteUser(String token, long id){
        userClient.deleteUser(token, id)
                .then()
                .statusCode(204);
    }


}
