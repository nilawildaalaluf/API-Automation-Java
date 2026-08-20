package org.example.tests;

import io.restassured.response.Response;
import org.example.base.BaseTest;
import org.example.model.User;
import org.example.utils.DataGenerator;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Test Suite untuk API GoRest: /public/v2/users
 *
 * Endpoint:
 * GET    /users           - List all users
 * GET    /users/{id}      - Get user by ID
 * POST   /users           - Create new user (require token)
 * PUT    /users/{id}      - Update user (require token)
 * PATCH  /users/{id}      - Partial update user (require token)
 * DELETE /users/{id}      - Delete user (require token)
 */
public class GoRestUserTest extends BaseTest {

    private static int createdUserId;

    private User createUser(String name, String email, String gender, String status) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setGender(gender);
        user.setStatus(status);
        return user;
    }

    @DataProvider(name = "employeeStatusData")
    public Object[][] employeeStatusData() {
        return new Object[][]{
                {"male", "active"},
                {"female", "inactive"}
        };
    }

    @Test(description = "TC01 - Create new employee entry with name, gender, email, status and verify id is numeric",
          dataProvider = "employeeStatusData")
    public void testCreateEmployeeEntryAndVerifyNumericId(String gender, String status) {
        User newEmployee = createUser(
                DataGenerator.generateName(),
                DataGenerator.generateEmail(),
                gender,
                status
        );

        Response response = given()
                .spec(authRequestSpec)
                .body(newEmployee)
                .when()
                .post("/users")
                .then()
                .spec(responseSpec)
                .statusCode(201)
                .body("name", equalTo(newEmployee.getName()))
                .body("email", equalTo(newEmployee.getEmail()))
                .body("gender", equalTo(gender))
                .body("status", equalTo(status))
                .extract().response();

        Object returnedId = response.jsonPath().get("id");
        Assert.assertTrue(returnedId instanceof Number, "Returned id should be numeric");
        Assert.assertTrue(((Number) returnedId).longValue() > 0, "Returned id should be greater than zero");
    }

    @Test(description = "TC02 - Verify first entry status is either active or inactive")
    public void testFirstEntryStatusIsActiveOrInactive() {
        Response response = given()
            .spec(requestSpec)
            .queryParam("per_page", 1)
        .when()
            .get("/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("$", not(empty()))
            .extract().response();

        String status = response.jsonPath().getString("[0].status");
        Assert.assertTrue(
            "active".equals(status) || "inactive".equals(status),
            "First entry status should be either active or inactive"
        );
    }

    // =====================================================================
    // GET TESTS
    // =====================================================================

    @Test(description = "TC03 - Get all users should return 200 and non-empty list")
    public void testGetAllUsers() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .contentType("application/json")
            .body("$", not(empty()))
            .body("[0].id", notNullValue())
            .body("[0].name", notNullValue())
            .body("[0].email", notNullValue())
            .body("[0].gender", notNullValue())
            .body("[0].status", notNullValue());
    }

    @Test(description = "TC04 - Get users with pagination - page 1 per_page 5")
    public void testGetUsersWithPagination() {
        given()
            .spec(requestSpec)
            .queryParam("page", 1)
            .queryParam("per_page", 5)
        .when()
            .get("/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("size()", lessThanOrEqualTo(5));
    }

    @Test(description = "TC05 - Get users filtered by status active")
    public void testGetUsersByStatusActive() {
        given()
            .spec(requestSpec)
            .queryParam("status", "active")
        .when()
            .get("/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("status", everyItem(equalTo("active")));
    }

    @Test(description = "TC06 - Get users filtered by gender male")
    public void testGetUsersByGenderMale() {
        given()
            .spec(requestSpec)
            .queryParam("gender", "male")
        .when()
            .get("/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("gender", everyItem(equalTo("male")));
    }

    @Test(description = "TC07 - Get user by valid ID should return 200")
    public void testGetUserByValidId() {
        // Ambil ID dari list terlebih dahulu
        Response listResponse = given()
            .spec(requestSpec)
            .queryParam("per_page", 1)
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .extract().response();

        int userId = listResponse.jsonPath().getInt("[0].id");

        given()
            .spec(requestSpec)
        .when()
            .get("/users/" + userId)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("id", equalTo(userId))
            .body("name", notNullValue())
            .body("email", notNullValue())
            .body("gender", anyOf(equalTo("male"), equalTo("female")))
            .body("status", anyOf(equalTo("active"), equalTo("inactive")));
    }

    @Test(description = "TC08 - Get user by invalid ID should return 404")
    public void testGetUserByInvalidId() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users/99999999")
        .then()
            .spec(responseSpec)
            .statusCode(404)
            .body("message", equalTo("Resource not found"));
    }


    // =====================================================================
    // POST TESTS
    // =====================================================================

    @Test(description = "TC09 - Create user with valid data should return 201",
          dependsOnMethods = {})
    public void testCreateUserSuccess() {
        User newUser = createUser(
                DataGenerator.generateName(),
                DataGenerator.generateEmail(),
                "male",
                "active"
        );

        Response response = given()
                .spec(authRequestSpec)
                .body(newUser)
                .when()
                .post("/users")
                .then()
                .spec(responseSpec)
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo(newUser.getName()))
                .body("email", equalTo(newUser.getEmail()))
                .body("gender", equalTo("male"))
                .body("status", equalTo("active"))
                .extract().response();

        createdUserId = response.jsonPath().getInt("id");
        System.out.println(">>> Created User ID: " + createdUserId);
    }

    @Test(description = "TC10 - Create user with missing name should return 422")
    public void testCreateUserMissingName() {
    User invalidUser = createUser(
            null,
            DataGenerator.generateEmail(),
            "male",
            "active"
    );

    given()
        .spec(authRequestSpec)
        .body(invalidUser)
    .when()
        .post("/users")
    .then()
        .spec(responseSpec)
        .statusCode(422)
        .body("[0].field", equalTo("name"))
        .body("[0].message", containsString("blank"));
}

    @Test(description = "TC11 - Create user with missing email should return 422")
   public void testCreateUserMissingEmail() {
    User invalidUser = createUser(
            DataGenerator.generateName(),
            null,
            "female",
            "active"
    );

    given()
        .spec(authRequestSpec)
        .body(invalidUser)
    .when()
        .post("/users")
    .then()
        .spec(responseSpec)
        .statusCode(422)
        .body("[0].field", equalTo("email"))
        .body("[0].message", containsString("blank"));
}

@Test(description = "TC12 - Create user with invalid gender should return 422")
public void testCreateUserInvalidGender() {
    User invalidUser = createUser(
            DataGenerator.generateName(),
            DataGenerator.generateEmail(),
            "unknown",
            "active"
    );

    given()
        .spec(authRequestSpec)
        .body(invalidUser)
    .when()
        .post("/users")
    .then()
        .spec(responseSpec)
        .statusCode(422)
        .body("[0].field", equalTo("gender"))
        .body("[0].message", containsString("can be male or female"));
}

    @Test(description = "TC13 - Create user without auth token should return 401")
    public void testCreateUserWithoutToken() {
    User newUser = createUser(
            DataGenerator.generateName(),
            DataGenerator.generateEmail(),
            "male",
            "active"
    );

    given()
        .spec(requestSpec)
        .body(newUser)
    .when()
        .post("/users")
    .then()
        .spec(responseSpec)
        .statusCode(401)
        .body("message", equalTo("Authentication failed"));
}

    // =====================================================================
    // PUT TESTS (Full Update)
    // =====================================================================

    @Test(description = "TC14 - Update user with valid data should return 200",
          dependsOnMethods = {"testCreateUserSuccess"})
    public void testUpdateUserSuccess() {
       User updatedUser = createUser(
        DataGenerator.generateName(),
        DataGenerator.generateEmail(),
        "female",
        "inactive"
);

        given()
            .spec(authRequestSpec)
            .body(updatedUser)
        .when()
            .put("/users/" + createdUserId)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("id", equalTo(createdUserId))
            .body("name", equalTo(updatedUser.getName()))
            .body("email", equalTo(updatedUser.getEmail()))
            .body("gender", equalTo("female"))
            .body("status", equalTo("inactive"));
    }

    @Test(description = "TC15 - Update non-existent user should return 404",
          dependsOnMethods = {"testCreateUserSuccess"})
    public void testUpdateNonExistentUser() {
      User updatedUser = createUser(
        DataGenerator.generateName(),
        DataGenerator.generateEmail(),
        "male",
        "active"
);

        given()
            .spec(authRequestSpec)
            .body(updatedUser)
        .when()
            .put("/users/99999999")
        .then()
            .spec(responseSpec)
            .statusCode(404)
            .body("message", equalTo("Resource not found"));
    }

    // =====================================================================
    // PATCH TESTS (Partial Update)
    // =====================================================================

    @Test(description = "TC16 - Partial update user status should return 200",
          dependsOnMethods = {"testCreateUserSuccess"})
    public void testPatchUserStatus() {
        given()
            .spec(authRequestSpec)
            .body("{\"status\": \"active\"}")
        .when()
            .patch("/users/" + createdUserId)
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("id", equalTo(createdUserId))
            .body("status", equalTo("active"));
    }

    // =====================================================================
    // DELETE TESTS
    // =====================================================================

    @Test(description = "TC17 - Delete user without token should return 401",
          dependsOnMethods = {"testCreateUserSuccess"})
    public void testDeleteUserWithoutToken() {
        given()
            .spec(requestSpec)
        .when()
            .delete("/users/" + createdUserId)
        .then()
            .spec(responseSpec)
            .statusCode(401)
            .body("message", equalTo("Authentication failed"));
    }

    @Test(description = "TC18 - Delete created user should return 204",
          dependsOnMethods = {"testCreateUserSuccess", "testUpdateUserSuccess", "testPatchUserStatus", "testDeleteUserWithoutToken"})
    public void testDeleteUserSuccess() {
        given()
            .spec(authRequestSpec)
        .when()
            .delete("/users/" + createdUserId)
        .then()
            .spec(responseSpec)
            .statusCode(204);
    }

    @Test(description = "TC19 - Delete already deleted user should return 404",
          dependsOnMethods = {"testDeleteUserSuccess"})
    public void testDeleteAlreadyDeletedUser() {
        given()
            .spec(authRequestSpec)
        .when()
            .delete("/users/" + createdUserId)
        .then()
            .spec(responseSpec)
            .statusCode(404)
            .body("message", equalTo("Resource not found"));
    }

    @Test(description = "TC20 - Verify deleted user is not accessible via GET",
          dependsOnMethods = {"testDeleteUserSuccess"})
    public void testGetDeletedUser() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users/" + createdUserId)
        .then()
            .spec(responseSpec)
            .statusCode(404)
            .body("message", equalTo("Resource not found"));
    }

    // =====================================================================
    // RESPONSE TIME TESTS
    // =====================================================================

    @Test(description = "TC21 - GET all users response time should be less than 3000ms")
    public void testGetUsersResponseTime() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .time(lessThan(3000L));
    }

    @Test(description = "TC22 - Verify JSON structure of user object")
    public void testUserJsonStructure() {
        Response response = given()
            .spec(requestSpec)
            .queryParam("per_page", 1)
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .body("[0]", hasKey("id"))
            .body("[0]", hasKey("name"))
            .body("[0]", hasKey("email"))
            .body("[0]", hasKey("gender"))
            .body("[0]", hasKey("status"))
            .extract().response();

        // Deserialize to User model
        List<User> users = response.jsonPath().getList("$", User.class);
        Assert.assertFalse(users.isEmpty(), "User list should not be empty");

        User firstUser = users.get(0);
        Assert.assertNotNull(firstUser.getId(), "User ID should not be null");
        Assert.assertNotNull(firstUser.getName(), "User name should not be null");
        Assert.assertNotNull(firstUser.getEmail(), "User email should not be null");
        Assert.assertTrue(
            firstUser.getGender().equals("male") || firstUser.getGender().equals("female"),
            "Gender should be male or female"
        );
        Assert.assertTrue(
            firstUser.getStatus().equals("active") || firstUser.getStatus().equals("inactive"),
            "Status should be active or inactive"
        );
    }
}

