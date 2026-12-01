package api.extension;

import api.auth.AdminProvider;

import io.qameta.allure.Step;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class AdminExtension implements BeforeAllCallback {
    public static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(AdminExtension.class);

    public static final String ADMIN_PROVIDER_KEY = "adminProvider";

    private AdminProvider adminProvider;

    @Step("Инициализация admin-токена для набора тестов")
    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        ExtensionContext.Store rootStore = context.getRoot()
                .getStore(NAMESPACE);

        adminProvider = rootStore.getOrComputeIfAbsent(ADMIN_PROVIDER_KEY, k -> new AdminProvider(), AdminProvider.class);
        adminProvider.init();
    }

    public String getAdminAccessToken() {
        return adminProvider.getAccessToken();
    }
    public long getAdminId() {
        return adminProvider.getAdminId();
    }

}
