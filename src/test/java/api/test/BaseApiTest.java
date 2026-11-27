package api.test;

import api.config.Config;
import api.extension.AdminExtension;
import api.extension.CleanExtension;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.JsonConfig;
import io.restassured.path.json.config.JsonPathConfig;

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


    public static String getAccessToken() {
        return adminExtension.getAccessToken();
    }
    public static long getAdminId() {
        return adminExtension.getAdminId();
    }

}
