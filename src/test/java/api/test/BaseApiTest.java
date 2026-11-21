package api.test;

import api.extension.AdminExtension;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.RegisterExtension;

public abstract class BaseApiTest {
    @RegisterExtension
    protected static AdminExtension adminExtension = new AdminExtension();

    @BeforeAll
    static void configure() {
        RestAssured.baseURI = "http://localhost:8080";
    }
}
