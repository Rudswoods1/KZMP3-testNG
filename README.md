# TestNG Assignment

This project demonstrates the implementation of TestNG annotations, Log4j logging, and Extent Reports with screenshots for testing the kzmp3.kz website.

## Features Implemented

1. **TestNG Annotations**: Used @BeforeClass, @BeforeMethod, @Test, @AfterMethod, @AfterClass
2. **Logging with Log4j**: Configured Log4j2 for logging test activities
3. **Extent Reports**: Generated HTML reports with test results
4. **Screenshots**: Captured screenshots on test failures

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher

## Running the Tests

1. Navigate to the project directory:
   ```
   cd testng-assignment
   ```

2. Install dependencies:
   ```
   mvn clean install
   ```

3. Run the tests:
   ```
   mvn test
   ```

4. Or run with TestNG:
   ```
   mvn test -DsuiteXmlFile=testng.xml
   ```

## Test Results

- Extent Report: `test-output/ExtentReport.html`
- Screenshots: `test-output/screenshots/`
- Logs: `logs/testng.log`

## Test Cases

1. **testPageTitle**: Verifies the page title contains expected text
2. **testSearchFunctionality**: Tests the search input functionality
3. **testPlayButton**: Tests clicking the play button

## Configuration

- Log4j configuration: `src/main/resources/log4j2.xml`
- TestNG configuration: `testng.xml`
- Maven dependencies: `pom.xml`
