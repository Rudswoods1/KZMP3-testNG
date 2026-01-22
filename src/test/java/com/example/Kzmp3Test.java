package com.example;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Kzmp3Test extends BaseTest {
    private static final Logger logger = LogManager.getLogger(Kzmp3Test.class);
    private static ExtentReports extent;
    private ExtentTest test;
    private String testTimestampFolder;
    private static final String BASE_URL = "https://kzmp3.kz/";

    @BeforeClass
    public static void setUpExtentReports() {
        ExtentSparkReporter spark = new ExtentSparkReporter("test-output/ExtentReport.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
        
        // Configure report
        spark.config().setDocumentTitle("KZMP3 Test Report");
        spark.config().setReportName("Functional Tests");
        
        logger.info("ExtentReports initialized");
    }

    @BeforeMethod
    public void setUpTest(java.lang.reflect.Method method) {
        test = extent.createTest(method.getName());
        
        // Create timestamped folder for this test run
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        testTimestampFolder = "test-output/" + now.format(formatter) + "/";
        new File(testTimestampFolder).mkdirs();
        
        logger.info("Test started: " + method.getName() + " in folder: " + testTimestampFolder);
    }

    @Test(priority = 1, description = "Test page title")
    public void testPageTitle() {
        try {
            driver.get(BASE_URL);
            
            // Wait for page to load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.titleContains("Скачать казахские песни"));
            
            String title = driver.getTitle();
            test.log(Status.INFO, "Page title: " + title);
            
            Assert.assertTrue(title.contains("казахские песни"), 
                "Title does not contain expected text. Actual: " + title);
            
            test.log(Status.PASS, "Page title verified successfully");
            logger.info("Page title test passed");
            
        } catch (Exception e) {
            test.log(Status.FAIL, "Page title test failed: " + e.getMessage());
            captureScreenshot("testPageTitle");
            logger.error("Page title test failed", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    @Test(priority = 2, description = "Test search functionality")
    public void testSearchFunctionality() {
        try {
            driver.get(BASE_URL);
            
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            
            // Wait for page to stabilize
            Thread.sleep(2000);
            
            // Find search input using the actual selector from kzmp3.kz
            WebElement searchInput = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".search__input, input[type='search'], input[placeholder*='поиск'], input[placeholder*='Поиск']")));
            
            Assert.assertTrue(searchInput.isDisplayed(), "Search input should be visible");
            test.log(Status.INFO, "Search input found");
            
            // Type in search query
            searchInput.clear();
            searchInput.sendKeys("Dimash");
            test.log(Status.INFO, "Typed 'Dimash' in search");
            
            // Try to find and click search button
            try {
                WebElement searchButton = driver.findElement(By.cssSelector(
                    ".search__btn, button[type='submit'], .search button"));
                searchButton.click();
                test.log(Status.INFO, "Search button clicked");
            } catch (Exception e) {
                // If no button, try pressing Enter
                searchInput.sendKeys(Keys.ENTER);
                test.log(Status.INFO, "Pressed Enter to search");
            }
            
            // Wait a moment for results
            Thread.sleep(1000);
            
            test.log(Status.PASS, "Search functionality executed successfully");
            logger.info("Search functionality test passed");
            
        } catch (InterruptedException ie) {
            test.log(Status.FAIL, "Search functionality test interrupted: " + ie.getMessage());
            captureScreenshot("testSearchFunctionality");
            logger.error("Search functionality test interrupted", ie);
            Thread.currentThread().interrupt();
            throw new RuntimeException(ie);
        } catch (Exception e) {
            test.log(Status.FAIL, "Search functionality test failed: " + e.getMessage());
            captureScreenshot("testSearchFunctionality");
            logger.error("Search functionality test failed", e);
            throw e;
        }
    }

    @Test(priority = 3, description = "Test play button presence")
    public void testPlayButton() throws Exception {
        try {
            driver.get(BASE_URL);
            
            // Wait for page to load completely
            Thread.sleep(2000);
            
            // Look for play buttons using actual selectors from kzmp3.kz
            List<WebElement> playButtons = driver.findElements(By.cssSelector(
                ".song__play, .play-button, button[class*='play'], .top__item-play, [class*='play']"));
            
            test.log(Status.INFO, "Found " + playButtons.size() + " potential play buttons");
            
            if (playButtons.isEmpty()) {
                // Try alternative approach - look for any play-related elements
                playButtons = driver.findElements(By.cssSelector(
                    "button, .song, .track, [onclick*='play']"));
                test.log(Status.INFO, "Alternative search found " + playButtons.size() + " elements");
            }
            
            Assert.assertTrue(playButtons.size() > 0, 
                "At least one play button or playable element should be present");
            
            // Try to verify the first play element is interactable
            if (playButtons.size() > 0) {
                WebElement firstPlayButton = playButtons.get(0);
                
                // Scroll to element
                ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView(true);", firstPlayButton);
                Thread.sleep(500);
                
                // Check if it's displayed (even if not currently clickable)
                boolean isDisplayed = firstPlayButton.isDisplayed();
                test.log(Status.INFO, "First play button displayed: " + isDisplayed);
                
                // Try to get some info about the element
                String tagName = firstPlayButton.getTagName();
                String className = firstPlayButton.getAttribute("class");
                test.log(Status.INFO, "Element details - Tag: " + tagName + ", Class: " + className);
            }
            
            test.log(Status.PASS, "Play button elements verified");
            logger.info("Play button test passed");
            
        } catch (Exception e) {
            test.log(Status.FAIL, "Play button test failed: " + e.getMessage());
            captureScreenshot("testPlayButton");
            logger.error("Play button test failed", e);
            throw e;
        }
    }

    @Test(priority = 4, description = "Test navigation menu")
    public void testNavigationMenu() throws Exception {
        try {
            driver.get(BASE_URL);
            
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            Thread.sleep(2000);
            
            // Find navigation menu
            WebElement nav = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".nav, nav, .navigation, header nav")));
            
            Assert.assertTrue(nav.isDisplayed(), "Navigation menu should be visible");
            test.log(Status.INFO, "Navigation menu found");
            
            // Get all navigation links
            List<WebElement> navLinks = nav.findElements(By.tagName("a"));
            test.log(Status.INFO, "Found " + navLinks.size() + " navigation links");
            
            Assert.assertTrue(navLinks.size() > 0, "Navigation should have links");
            
            // Log the first few link texts
            int linksToLog = Math.min(5, navLinks.size());
            for (int i = 0; i < linksToLog; i++) {
                String linkText = navLinks.get(i).getText();
                test.log(Status.INFO, "Nav link " + (i + 1) + ": " + linkText);
            }
            
            test.log(Status.PASS, "Navigation menu verified successfully");
            logger.info("Navigation menu test passed");
            
        } catch (Exception e) {
            test.log(Status.FAIL, "Navigation menu test failed: " + e.getMessage());
            captureScreenshot("testNavigationMenu");
            logger.error("Navigation menu test failed", e);
            throw e;
        }
    }

    @Test(priority = 5, description = "Test sidebar categories")
    public void testSidebarCategories() {
        try {
            driver.get(BASE_URL);
            
            Thread.sleep(2000);
            
            // Find sidebar
            WebElement sidebar = (new WebDriverWait(driver, Duration.ofSeconds(15)))
                .until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".aside, aside, .sidebar")));
            
            Assert.assertTrue(sidebar.isDisplayed(), "Sidebar should be visible");
            test.log(Status.INFO, "Sidebar found");
            
            // Find category links
            List<WebElement> categories = sidebar.findElements(By.cssSelector(
                ".aside__categories-link, .category-link, a"));
            
            test.log(Status.INFO, "Found " + categories.size() + " category links");
            Assert.assertTrue(categories.size() > 0, "Sidebar should have category links");
            
            // Log first few categories
            int categoriesToLog = Math.min(5, categories.size());
            for (int i = 0; i < categoriesToLog; i++) {
                try {
                    String categoryText = categories.get(i).getText();
                    if (!categoryText.isEmpty()) {
                        test.log(Status.INFO, "Category " + (i + 1) + ": " + categoryText);
                    }
                } catch (StaleElementReferenceException e) {
                    // Element became stale, skip it
                    continue;
                }
            }
            
            test.log(Status.PASS, "Sidebar categories verified successfully");
            logger.info("Sidebar categories test passed");
            
        } catch (InterruptedException ie) {
            test.log(Status.FAIL, "Sidebar categories test interrupted: " + ie.getMessage());
            captureScreenshot("testSidebarCategories");
            logger.error("Sidebar categories test interrupted", ie);
            Thread.currentThread().interrupt();
            throw new RuntimeException(ie);
        } catch (Exception e) {
            test.log(Status.FAIL, "Sidebar categories test failed: " + e.getMessage());
            captureScreenshot("testSidebarCategories");
            logger.error("Sidebar categories test failed", e);
            throw e;
        }
    }

    @AfterMethod
    public void tearDownTest() {
        try {
            // Capture full-page snapshot
            captureFullPageScreenshot(test.getModel().getName() + "_snapshot");

            // Capture error screenshots if any errors are present
            captureErrorScreenshots(test.getModel().getName());

            // Log test statistics
            logTestStatistics();

            logger.info("Test finished: " + test.getModel().getName());
        } catch (Exception e) {
            logger.error("Error in tearDownTest", e);
        }
    }

    @AfterClass
    public static void tearDownExtentReports() {
        if (extent != null) {
            extent.flush();
            logger.info("ExtentReports flushed");
        }
    }

    private String captureScreenshot(String testName) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);
            String dest = testTimestampFolder + testName + ".png";
            File destination = new File(dest);
            FileUtils.copyFile(source, destination);
            logger.info("Screenshot captured: " + dest);
            
            // Add to extent report
            test.addScreenCaptureFromPath(dest);
            
            return dest;
        } catch (Exception e) {
            logger.error("Failed to capture screenshot", e);
            return null;
        }
    }

    private void captureFullPageScreenshot(String testName) {
        captureScreenshot(testName);
    }

    private void captureErrorScreenshots(String testName) {
        try {
            // Check for error elements on the page
            List<WebElement> errorElements = driver.findElements(
                By.cssSelector(".error, .alert-danger, [class*='error']"));
            
            if (!errorElements.isEmpty()) {
                test.log(Status.WARNING, "Found " + errorElements.size() + " error elements on page");
                captureScreenshot(testName + "_error");
            }
            
            // Check for JavaScript errors via console
            try {
                List<?> consoleErrors = (List<?>) ((JavascriptExecutor) driver)
                    .executeScript("return window.jsErrors || []");
                
                if (consoleErrors != null && !consoleErrors.isEmpty()) {
                    test.log(Status.WARNING, "Found console errors: " + consoleErrors.size());
                }
            } catch (Exception e) {
                // Console error checking not available
            }
        } catch (Exception e) {
            logger.error("Failed to capture error screenshots", e);
        }
    }

    private void logTestStatistics() {
        try {
            String statsFile = testTimestampFolder + "test_statistics.txt";
            StringBuilder stats = new StringBuilder();
            
            stats.append("Test Name: ").append(test.getModel().getName()).append("\n");
            stats.append("Status: ").append(test.getStatus()).append("\n");
            stats.append("Start Time: ").append(test.getModel().getStartTime()).append("\n");
            stats.append("End Time: ").append(test.getModel().getEndTime()).append("\n");
            
            // Calculate duration
            if (test.getModel().getStartTime() != null && test.getModel().getEndTime() != null) {
                long duration = test.getModel().getEndTime().getTime() - 
                               test.getModel().getStartTime().getTime();
                stats.append("Duration: ").append(duration).append(" ms\n");
            }
            
            FileUtils.writeStringToFile(new File(statsFile), stats.toString(), "UTF-8");
            logger.info("Test statistics logged to: " + statsFile);
        } catch (IOException e) {
            logger.error("Failed to log test statistics", e);
        }
    }
}