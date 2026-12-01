package api.extension;

import api.auth.AdminProvider;
import api.client.CardClient;
import api.client.UserClient;
import io.qameta.allure.Step;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class CleanExtension implements BeforeEachCallback, AfterEachCallback {
    private List<Long> usersToDelete;
    private List<Long> cardsToDelete;
    private final CardClient cardClient = new CardClient();
    private final UserClient userClient = new UserClient();

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        usersToDelete = new ArrayList<>();
        cardsToDelete = new ArrayList<>();
    }


    @Step("Очистка тестовых данных после теста")
    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        ExtensionContext.Store store = context.getRoot()
                .getStore(AdminExtension.NAMESPACE);

        AdminProvider adminProvider = store.get(AdminExtension.ADMIN_PROVIDER_KEY, AdminProvider.class);


        for (Long id : cardsToDelete) {
            cardClient.deleteCard(adminProvider.getAccessToken(), id)
                    .then()
                    .statusCode(anyOf(is(204), is(404)));
        }
        for (Long id : usersToDelete) {
            userClient.deleteUser(adminProvider.getAccessToken(), id)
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
