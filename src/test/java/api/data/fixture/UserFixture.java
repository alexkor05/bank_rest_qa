package api.data.fixture;

import api.client.UserClient;
import api.data.factory.UserFactory;
import api.dto.CreateUserRequest;

public class UserFixture {
    private UserClient userClient = new UserClient();

    public long createUser(CreateUserRequest createUserRequest) {
        return userClient.createUser(createUserRequest)
                .then()
                .statusCode(201)
                .extract()
                .jsonPath().getLong("id");
    }


}
