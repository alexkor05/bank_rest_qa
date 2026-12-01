package api.client;

import api.dto.card.CreateCardRequest;
import api.dto.card.TransferRequest;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CardClient {

    @Step("POST /api/cards/transfer — перевод {transferRequest}")
    public Response makeTransfer(String token, TransferRequest transferRequest) {

        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(transferRequest)
                .when()
                .post("/api/cards/transfer");
    }

    @Step("POST /api/cards/transfer — перевод без авторизации {transferRequest}")
    public Response makeTransferWithoutAuth(TransferRequest transferRequest) {
        return given()
                .contentType(ContentType.JSON)
                .body(transferRequest)
                .when()
                .post("/api/cards/transfer");
    }

    @Step("GET /api/cards/{id} — получить карту {id}")
    public Response getCard(String token, long id) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .when()
                .get("/api/cards/" + id);
    }

    @Step("POST /api/cards — создать карту")
    public Response createCard(String token, CreateCardRequest createCardRequest) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(createCardRequest)
                .when()
                .post("/api/cards");
    }

    @Step("DELETE /api/cards/{id} — удалить карту {id}")
    public Response deleteCard(String token, long id) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .when()
                .delete("/api/cards/" + id);
    }
}
