package com.habittracker.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.File;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DashboardSeleniumTest {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless", "--no-sandbox", "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    void testDashboardLoads() {
        driver.get("http://localhost:" + port + "/");
        assertEquals("Healthy Habit Tracker - Dashboard", driver.getTitle());
        WebElement heading = driver.findElement(By.cssSelector(".nav-brand h1"));
        assertEquals("Healthy Habit Tracker", heading.getText());
    }

    @Test
    @Order(2)
    void testCreateNewHabit() {
        driver.get("http://localhost:" + port + "/habits/new");

        driver.findElement(By.id("name")).sendKeys("Morning Jog");
        driver.findElement(By.id("description")).sendKeys("30 minute morning jog");
        new Select(driver.findElement(By.id("category"))).selectByValue("EXERCISE");
        new Select(driver.findElement(By.id("frequency"))).selectByValue("DAILY");
        driver.findElement(By.id("targetCount")).clear();
        driver.findElement(By.id("targetCount")).sendKeys("30");

        driver.findElement(By.cssSelector("button[type='submit']")).click();

        wait.until(ExpectedConditions.urlContains("/"));
        String pageSource = driver.getPageSource();
        assertTrue(pageSource.contains("Morning Jog"));
    }

    @Test
    @Order(3)
    void testSearchHabit() {
        // First create a habit
        driver.get("http://localhost:" + port + "/habits/new");
        driver.findElement(By.id("name")).sendKeys("Drink Water");
        new Select(driver.findElement(By.id("category"))).selectByValue("HYDRATION");
        new Select(driver.findElement(By.id("frequency"))).selectByValue("DAILY");
        driver.findElement(By.id("targetCount")).clear();
        driver.findElement(By.id("targetCount")).sendKeys("8");
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/"));

        // Now search
        driver.findElement(By.id("searchInput")).sendKeys("Water");
        driver.findElement(By.cssSelector(".search-form button[type='submit']")).click();

        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("habitsTable")));
        String pageSource = driver.getPageSource();
        assertTrue(pageSource.contains("Drink Water"));
    }

    @Test
    @Order(4)
    void testAlertsPage() {
        driver.get("http://localhost:" + port + "/alerts");
        assertEquals("Healthy Habit Tracker - Alerts", driver.getTitle());
        assertNotNull(driver.findElement(By.cssSelector(".card h2")));
    }

    @Test
    @Order(5)
    void testNavigationLinks() {
        driver.get("http://localhost:" + port + "/");

        driver.findElement(By.linkText("Add Habit")).click();
        wait.until(ExpectedConditions.titleContains("Add/Edit"));
        assertTrue(driver.getCurrentUrl().contains("/habits/new"));

        driver.findElement(By.linkText("Dashboard")).click();
        wait.until(ExpectedConditions.titleContains("Dashboard"));
        assertEquals("http://localhost:" + port + "/", driver.getCurrentUrl());

        driver.findElement(By.linkText("Alerts")).click();
        wait.until(ExpectedConditions.titleContains("Alerts"));
        assertTrue(driver.getCurrentUrl().contains("/alerts"));
    }

    private void takeScreenshot(String testName) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File("target/screenshots/" + testName + ".png");
            dest.getParentFile().mkdirs();
            screenshot.renameTo(dest);
        } catch (Exception e) {
            System.err.println("Screenshot failed: " + e.getMessage());
        }
    }
}
