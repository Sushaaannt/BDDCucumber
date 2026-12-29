# 11 · API testing with RestAssured

Your `apiAutomation/Chapter01-05` folders already go deep on the Petstore API. This is the one-page summary to revise from.

## 1. API basics
An **API** lets programs talk to each other over HTTP. You send a **request** and get a **response**.

| Method | Purpose | Example |
|---|---|---|
| GET | read | `GET /pet/10` |
| POST | create | `POST /pet` with a JSON body |
| PUT | replace/update | `PUT /pet` |
| PATCH | partial update | `PATCH /user/1` |
| DELETE | delete | `DELETE /pet/10` |

**Status codes**
| Code | Meaning |
|---|---|
| 200 OK · 201 Created · 204 No Content | success |
| 400 Bad Request · 401 Unauthorized · 403 Forbidden · 404 Not Found | client error (your request is wrong) |
| 500 Internal Server Error · 503 Service Unavailable | server error |

## 2. RestAssured: given / when / then
```java
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

given()
    .baseUri("https://petstore.swagger.io/v2")
    .queryParam("status", "available")
    .header("Accept", "application/json")
.when()
    .get("/pet/findByStatus")
.then()
    .statusCode(200)
    .body("size()", greaterThan(0))
    .body("[0].status", equalTo("available"))
    .time(lessThan(3000L));
```

## 3. POST with a body
```java
String body = """
    { "id": 9911, "name": "Tommy", "status": "available" }
    """;

Response res = given()
        .baseUri("https://petstore.swagger.io/v2")
        .contentType(ContentType.JSON)
        .body(body)
    .when()
        .post("/pet");

res.then().statusCode(200);
long id = res.jsonPath().getLong("id");
String name = res.jsonPath().getString("name");
```

## 4. POJO (serialization)
```java
public class Pet { public long id; public String name; public String status; }

Pet pet = new Pet(); pet.id = 9911; pet.name = "Tommy"; pet.status = "available";
given().contentType(ContentType.JSON).body(pet).post("/pet");        // Java → JSON
Pet back = get("/pet/9911").as(Pet.class);                           // JSON → Java
```
Your `entities/requests` and `entities/responses` packages plus the `builders` follow this pattern.

## 5. Path params, auth, logging
```java
given().pathParam("id", 9911).get("/pet/{id}");
given().auth().basic("user", "pass");
given().auth().oauth2(token);
given().header("Authorization", "Bearer " + token);
given().log().all()  ...  .then().log().ifValidationFails();
```

## 6. JSON schema validation
```java
.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/pet.json"));
```

## 7. Request/response specification (reuse)
```java
RequestSpecification spec = new RequestSpecBuilder()
        .setBaseUri("https://petstore.swagger.io/v2")
        .setContentType(ContentType.JSON)
        .build();
given().spec(spec).get("/pet/1");
```

## 8. API + UI together
A common interview answer: **create test data with the API (fast), then verify it in the UI.**
For example, create a user via `POST /users`, then log in with that user in the browser.

## ✍️ Practice
1. Create a pet (POST), read it back (GET), update its status (PUT), delete it (DELETE), then confirm that GET returns 404.
2. Write a Cucumber feature for the same flow with steps like `When I create a pet named "Tommy"`.
