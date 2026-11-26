package api.test;

import api.config.Config;
import api.extension.AdminExtension;
import api.extension.CleanExtension;
import io.restassured.RestAssured;
import io.restassured.config.JsonConfig;
import io.restassured.path.json.config.JsonPathConfig;

import org.junit.jupiter.api.extension.RegisterExtension;

public abstract class BaseApiTest {
    public static final long ADMIN_ID = Long.parseLong(Config.get("admin.testId"));

    static {
        RestAssured.baseURI = Config.get("baseUri");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
//
//        RestAssured.config = RestAssured.config()
//                .jsonConfig(JsonConfig.jsonConfig()
//                        .numberReturnType(JsonPathConfig.NumberReturnType.BIG_INTEGER));
    }

    @RegisterExtension
    private static AdminExtension adminExtension = new AdminExtension();

    @RegisterExtension
    protected CleanExtension cleanExtension = new CleanExtension();


    public static String getAccessToken() {
        return adminExtension.getAccessToken();
    }

}
