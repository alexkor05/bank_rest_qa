package api.auth;

import api.config.Config;
import api.data.factory.UserFactory;
import api.data.fixture.AuthFixture;
import api.data.fixture.UserFixture;
import api.dto.card.CreateUserRequest;
import api.dto.user.Role;
import io.qameta.allure.Step;
import org.junit.jupiter.api.extension.ExtensionContext;

public class AdminProvider implements ExtensionContext.Store.CloseableResource{
    private UserFixture userFixture = new UserFixture();
    private final AuthFixture authFixture = new AuthFixture();
    private String accessToken;
    private Long adminId;

    @Step("Создание и авторизация тестового админа")
    public synchronized void init(){
        if(accessToken != null && adminId != null) {
            return;
        }
        CreateUserRequest createUserRequest = UserFactory.user()
                .firstname("Test")
                .lastname("Admin")
                .email(Config.get("admin.testEmail"))
                .role(Role.ADMIN)
                .password(Config.get("admin.testPassword"))
                .build();
        adminId = userFixture.createUser(createUserRequest);
        accessToken = authFixture.auth(createUserRequest.getEmail(), createUserRequest.getPassword())
                .getAccessToken();
    }

    public String getAccessToken() {
        ensureInitialized();
        return accessToken;
    }

    public long getAdminId() {
        ensureInitialized();
        return adminId;
    }

    private void ensureInitialized() {
        if (adminId == null || accessToken == null) {
            throw new IllegalStateException(
                    "AdminProvider has not been initialized"
            );
        }
    }


    @Override
    public void close() throws Throwable {
        if(adminId != null && accessToken != null) {
            userFixture.deleteUser(accessToken, adminId);
        }
    }
}
