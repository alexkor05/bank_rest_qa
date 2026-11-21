package api.extension;

import api.client.UserClient;
import api.data.factory.UserFactory;
import api.data.fixture.AuthFixture;
import api.data.fixture.UserFixture;
import api.dto.AuthResponse;
import api.dto.CreateUserRequest;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class AdminExtension implements BeforeAllCallback, AfterAllCallback {
    private String accessToken;
    private Long adminId;
    private AuthFixture authFixture = new AuthFixture();
    private UserFixture userFixture = new UserFixture();
    private UserClient userClient = new UserClient();

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        CreateUserRequest admin = UserFactory.admin();
        adminId = userFixture.createUser(admin);
        AuthResponse authResponse = authFixture.auth(admin.getEmail(), admin.getPassword());
        accessToken = authResponse.getAccessToken();

    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        if(adminId != 0 && accessToken != null) {
            userClient.deleteUser(accessToken, adminId);
        }
        System.out.println("user " + adminId + " удален");
    }

    public String getAccessToken() {
        return accessToken;
    }

    public Long getAdminId() {
        return adminId;
    }
}
