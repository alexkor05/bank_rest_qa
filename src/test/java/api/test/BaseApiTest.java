package api.test;

import api.config.Config;
import api.extension.AdminExtension;
import api.extension.CleanExtension;
import io.restassured.RestAssured;
import io.restassured.config.JsonConfig;
import io.restassured.path.json.config.JsonPathConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.RegisterExtension;

public abstract class BaseApiTest {
    public static final long ADMIN_ID = Long.parseLong(Config.get("admin.testId"));

    @RegisterExtension
    private static AdminExtension adminExtension = new AdminExtension();

    @RegisterExtension
    protected CleanExtension cleanExtension = new CleanExtension();

    @BeforeAll
    static void configure() {
        RestAssured.baseURI = "http://localhost:8080";
//        JsonConfig jsonConfig = JsonConfig.jsonConfig()
//                .numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL)
//                .numberReturnType(JsonPathConfig.NumberReturnType.L);
//
//        RestAssured.config().jsonConfig(jsonConfig);


        RestAssured.config = RestAssured.config()
                .jsonConfig(JsonConfig.jsonConfig()
                        .numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL)
                        .numberReturnType(JsonPathConfig.NumberReturnType.BIG_INTEGER));
    }

    public String getAccessToken() {
        return adminExtension.getAccessToken();
    }

}
