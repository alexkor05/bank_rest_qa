package api.test;

import api.config.Config;
import api.extension.AdminExtension;
import api.extension.CleanExtension;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;

import org.junit.jupiter.api.extension.RegisterExtension;

public abstract class BaseApiTest {

    static {
        RestAssured.baseURI = Config.get("baseUri");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.filters(new AllureRestAssured());

    }

    @RegisterExtension
    private static AdminExtension adminExtension = new AdminExtension();

    @RegisterExtension
    protected CleanExtension cleanExtension = new CleanExtension();


    public static String getAdminAccessToken() {
        return adminExtension.getAdminAccessToken();
    }
    public static long getAdminId() {
        return adminExtension.getAdminId();
    }

}
