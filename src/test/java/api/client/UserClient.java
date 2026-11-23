package api.client;

import api.dto.CreateUserRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserClient {

    public Response createUser(CreateUserRequest createUserRequest) {
        return given()
                .contentType(ContentType.JSON)
                .log().all()
                .body(createUserRequest)
                .when()
                .post("/api/users");
    }

    public Response getUserById(String token, long id) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/users/" + id);
    }

    public Response deleteUser(String token, long id) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/api/users/" + id);
    }
}
