package api.extension;

import api.auth.TokenProvider;
import api.client.CardClient;
import api.client.UserClient;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;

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
        ExtensionContext.Store store = context.getRoot()
                .getStore(AdminExtension.NAMESPACE);

        TokenProvider tokenProvider = store.get(AdminExtension.TOKEN_PROVIDER_KEY, TokenProvider.class);


        for (Long id : cardsToDelete) {
            cardClient.deleteCard(tokenProvider.getAccessToken(), id)
                    .then()
                    .statusCode(anyOf(is(204), is(404)));
        }
        for (Long id : usersToDelete) {
            userClient.deleteUser(tokenProvider.getAccessToken(), id)
                    .then()
                    .statusCode(anyOf(is(204), is(404)));
        }

    }

    public void addUserToDelete(long id) {
        usersToDelete.add(id);
    }

    public void addCardToDelete(long id) {
        cardsToDelete.add(id);
    }

}
