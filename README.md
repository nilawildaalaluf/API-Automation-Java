# QA_Automation - GoRest API Test (Rest Assured + TestNG)

This project contains API automation tests for the GoRest Users endpoint:
`https://gorest.co.in/public/v2/users`

## Tech Stack

- Java 17
- Maven
- Rest Assured
- TestNG
- Extent Reports

## Project Structure

- `pom.xml` - dependencies and build configuration
- `src/test/java/org/example/base/BaseTest.java` - request/response spec setup
- `src/test/java/org/example/config/ConfigManager.java` - test configuration loader
- `src/test/java/org/example/tests/GoRestUserTest.java` - API test cases for Users
- `src/test/java/org/example/listeners/ExtentReportListener.java` - Extent report listener
- `src/test/resources/config.properties` - base URL and API token
- `src/test/resources/testng.xml` - TestNG suite definition

## Prerequisites

1. JDK 17 installed
2. Maven installed (or Maven Wrapper)
3. Internet access to `https://gorest.co.in` and Maven Central
4. A valid GoRest Bearer token

## Setup

### 1) Configure GoRest token

Edit `src/test/resources/config.properties`:

```ini
base.url=https://gorest.co.in/public/v2
auth.token=PASTE_YOUR_TOKEN_HERE
```

### 2) Set `JAVA_HOME` (Windows CMD)

> Update the JDK path based on your local machine.

```bat
setx JAVA_HOME "C:\Program Files\Java\jdk-17"
setx PATH "%PATH%;%JAVA_HOME%\bin"
```

Restart your terminal/IDE after setting environment variables.

## Run Tests

Run from the project root (`C:\Automation\QA_Automation`):

```bat
mvn clean test
```

Or run with the configured TestNG suite in Surefire:

```bat
mvn test
```

## Report Output

After execution, open:

- `test-output/ExtentReport.html`

## Current Test Coverage

`GoRestUserTest` currently includes:

- GET users list
- GET user by id (valid/invalid)
- POST create user (valid/invalid/without token)
- PUT update user
- PATCH partial update
- DELETE user
- Response time validation
- JSON structure validation

## Troubleshooting

### 1) `JAVA_HOME environment variable is not defined correctly`

Set `JAVA_HOME` to the correct JDK folder and restart terminal/IDE.

### 2) `SSLHandshakeException / PKIX path building failed`

Usually caused by TLS certificate trust issues (proxy/corporate CA not trusted by Java).

Possible fixes:

- Use a network without SSL inspection (for quick validation)
- Import corporate CA certificate into Java truststore
- Configure Maven proxy in `~/.m2/settings.xml`

### 3) `Error unmarshaling return header / java.io.EOFException`

Maven local cache may be corrupted. Clear cache and re-download:

```bat
rmdir /s /q "%USERPROFILE%\.m2\repository"
mvn -U clean test
```

### 4) `Cannot resolve symbol ExtentReports`

Reload the Maven project in IDE:

- IntelliJ: right-click `pom.xml` -> **Maven** -> **Reload Project**

If it still fails, refresh dependencies:

```bat
mvn -U dependency:resolve
```

## Notes

- `POST/PUT/PATCH/DELETE` endpoints require an active token.
- If the token is invalid or expired, auth-related tests will fail with `401`.
- Do not commit real tokens to version control.
