package api.extension;

import api.auth.TokenProvider;
import api.client.UserClient;
import api.config.Config;
import api.data.factory.UserFactory;
import api.data.fixture.AuthFixture;
import api.data.fixture.UserFixture;
import api.dto.AuthResponse;
import api.dto.CreateUserRequest;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class AdminExtension implements BeforeAllCallback {

    private TokenProvider tokenProvider = new TokenProvider();


    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        ExtensionContext.Store rootStore = context.getRoot().getStore(ExtensionContext.Namespace.create(AdminExtension.class));
        tokenProvider = rootStore.computeIfAbsent("tokenProvider", k -> new TokenProvider(), TokenProvider.class);
        tokenProvider.getAccessToken();
    }


    public String getAccessToken() {
        return tokenProvider.getAccessToken();
    }



//    private String accessToken;
//    private long adminId;
//    private AuthFixture authFixture = new AuthFixture();
//    private UserFixture userFixture = new UserFixture();
//    private UserClient userClient = new UserClient();
//
//    @Override
//    public void beforeAll(ExtensionContext context) throws Exception {
//        CreateUserRequest admin = UserFactory.admin();
//        adminId = userFixture.createUser(admin);
//        AuthResponse authResponse = authFixture.auth(admin.getEmail(), admin.getPassword());
//        accessToken = authResponse.getAccessToken();
//
//        accessToken = authFixture.auth(Config.get("admin.testEmail"), Config.get("admin.testPassword")).getAccessToken();
//
//        ExtensionContext.Store store = context.getStore(ExtensionContext.Namespace.create(AdminExtension.class));
//        store.put("accessToken", accessToken);
//        store.put("adminId", adminId);
//    }
//
//    @Override
//    public void afterAll(ExtensionContext context) throws Exception {
//        if(adminId != 0 && accessToken != null) {
//            userClient.deleteUser(accessToken, adminId);
//        }
//    }
//
//    public String getAccessToken() {
//        return accessToken;
//    }
//
//    public Long getAdminId() {
//        return adminId;
//    }
}
