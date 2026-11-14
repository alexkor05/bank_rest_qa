package api.client;

import api.dto.CreateCardRequest;
import api.dto.TransferRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CardClient {

    public Response makeTransfer(String token, TransferRequest transferRequest) {

        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(transferRequest)
                .when()
                .post("/api/cards/transfer");
    }

    public Response makeTransferWithoutAuth(TransferRequest transferRequest) {
        return given()
                .contentType(ContentType.JSON)
                .body(transferRequest)
                .when()
                .post("/api/cards/transfer");
    }

    public Response getCard(String token, long id) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .when()
                .get("/api/cards/" + id);
    }

    public Response createCard(String token, CreateCardRequest createCardRequest) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(createCardRequest)
                .when()
                .post("/api/cards");
    }

    public Response deleteCard(String token, long id) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .when()
                .delete("/api/cards/" + id);
    }
}
