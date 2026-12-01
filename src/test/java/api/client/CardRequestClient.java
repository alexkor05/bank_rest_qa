package api.client;

import api.dto.card.request.CardRequestInfo;
import api.dto.card.request.ProcessCardRequestDto;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.*;

public class CardRequestClient {

    @Step("POST /api/cards/requests — создание заявки")
    public Response createRequest(String token, CardRequestInfo cardRequestInfo){
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body(cardRequestInfo)
                .when()
                .post("/api/cards/requests");
    }

    @Step("GET /api/cards/requests - получение всех заявок пользователя")
    public Response findRequestsByUserId(String token) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/cards/requests");
    }

    @Step("PUT /api/admin/cards/requests - обработка заявки")
    public Response processRequest(String token, ProcessCardRequestDto processRequestDto) {
        return given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body(processRequestDto)
                .when()
                .put("/api/admin/cards/requests");
    }
}
