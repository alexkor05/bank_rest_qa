package api.client;

import api.dto.card.CreateUserRequest;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserClient {

    @Step("POST /api/users — создать пользователя")
    public Response createUser(CreateUserRequest createUserRequest) {
        return given()
                .contentType(ContentType.JSON)
                .body(createUserRequest)
                .when()
                .post("/api/users");
    }

    @Step("GET /api/users/{id} — получить пользователя {id}")
    public Response getUserById(String token, long id) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/users/" + id);
    }

    @Step("DELETE /api/users/{id} — удалить пользователя {id}")
    public Response deleteUser(String token, long id) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/api/users/" + id);
    }
}
