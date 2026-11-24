package api.client;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.ResponseSpecification;


public class Specs {

    public static ResponseSpecification spec(int statusCode) {
        return new ResponseSpecBuilder()
//                .log(LogDetail.ALL)
                .expectStatusCode(statusCode)
                .build();
    }
}
