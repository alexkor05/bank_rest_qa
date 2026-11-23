package api.test;

import api.config.Config;
import api.extension.AdminExtension;
import api.extension.CleanExtension;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.RegisterExtension;

public abstract class BaseApiTest {
    private static final long ADMIN_ID = Long.parseLong(Config.get("admin.testId"));

    @RegisterExtension
    private static AdminExtension adminExtension = new AdminExtension();

    @RegisterExtension
    protected CleanExtension cleanExtension = new CleanExtension();

    @BeforeAll
    static void configure() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    public String getAccessToken() {
        return adminExtension.getAccessToken();
    }
//
//    public long getAdminId() {
//        return adminExtension.getAdminId();
//    }
}
