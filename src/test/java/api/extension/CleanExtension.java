package api.extension;

import api.auth.TokenProvider;
import api.client.CardClient;
import api.client.UserClient;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.ArrayList;
import java.util.List;

public class CleanExtension implements BeforeEachCallback, AfterEachCallback {
    private List<Long> usersToDelete;
    private List<Long> cardsToDelete;
    private CardClient cardClient = new CardClient();
    private UserClient userClient = new UserClient();

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        usersToDelete = new ArrayList<>();
        cardsToDelete = new ArrayList<>();
    }


    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        ExtensionContext.Store store = context.getParent()
                .orElseThrow().getStore(ExtensionContext.Namespace.create(AdminExtension.class));
//        String adminToken = store.get("accessToken", String.class);
        TokenProvider tokenProvider = store.get("tokenProvider", TokenProvider.class);

        if(tokenProvider.getAccessToken() != null) {
            for (Long id : cardsToDelete) {
                cardClient.deleteCard(tokenProvider.getAccessToken(), id);
            }
            for (Long id : usersToDelete) {
                userClient.deleteUser(tokenProvider.getAccessToken(), id);
            }
        }
    }

    public void addUserToDelete(long id) {
        usersToDelete.add(id);
    }

    public void addCardToDelete(long id) {
        cardsToDelete.add(id);
    }
    
}
