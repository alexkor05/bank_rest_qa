package api.extension;

import api.auth.TokenProvider;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class AdminExtension implements BeforeAllCallback {
    public static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(AdminExtension.class);

    public static final String TOKEN_PROVIDER_KEY = "tokenProvider";

    private TokenProvider tokenProvider;

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        ExtensionContext.Store rootStore = context.getRoot()
                .getStore(NAMESPACE);

        tokenProvider = rootStore.getOrComputeIfAbsent(TOKEN_PROVIDER_KEY, k -> new TokenProvider(), TokenProvider.class);
//        tokenProvider.getAccessToken();
    }


    public String getAccessToken() {
        return tokenProvider.getAccessToken();
    }

}
