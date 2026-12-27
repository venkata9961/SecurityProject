package com.example.security;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

public class SecurityRegressionTests {

    private static final String BASE = "http://127.0.0.1:8086";
    private static final String XSS = "<script>alert(1)</script>";

    @Test
    public void ownerCanReadOwnOrder() {
        given().baseUri(BASE).header("X-User", "alice")
        .when().get("/api/safe/orders/1")
        .then().statusCode(200).body("owner", equalTo("alice"));
    }

    @DataProvider(name = "orderEndpoints")
    public Object[][] orderEndpoints() {
        return new Object[][]{{"/api/orders/3"}, {"/api/safe/orders/3"}};
    }

    // Security expectation: alice must NOT read bob's order
    @Test(dataProvider = "orderEndpoints")
    public void otherUsersOrderIsForbidden(String path) {
        given().baseUri(BASE).header("X-User", "alice")
        .when().get(path)
        .then().statusCode(403);
    }

    @Test
    public void missingIdentityIsUnauthorized() {
        given().baseUri(BASE)
        .when().get("/api/safe/orders/1")
        .then().statusCode(401);
    }

    @DataProvider(name = "pages")
    public Object[][] pages() {
        return new Object[][]{{"/search"}, {"/safe-search"}};
    }

    // Security expectation: a script payload must never come back unescaped
    @Test(dataProvider = "pages")
    public void scriptPayloadIsNotReflectedRaw(String path) {
        given().baseUri(BASE).queryParam("q", XSS)
        .when().get(path)
        .then().statusCode(200).body(not(containsString(XSS)));
    }

    // Security expectation: protective headers are present
    @Test(dataProvider = "pages")
    public void securityHeadersArePresent(String path) {
        given().baseUri(BASE).queryParam("q", "hello")
        .when().get(path)
        .then()
                .header("X-Content-Type-Options", "nosniff")
                .header("X-Frame-Options", "DENY")
                .header("Content-Security-Policy", notNullValue());
    }
}
