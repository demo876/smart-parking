package com.aba.parking;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

public class ParkingBrowserTest {
    private static ConfigurableApplicationContext application;
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeSuite
    public void startWebApplication() throws InterruptedException {
        application = SpringApplication.run(SmartParkingApplication.class,
                "--server.port=8080", "--spring.main.banner-mode=off");
        Thread.sleep(2500);
    }

    @BeforeMethod
    public void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox",
                "--disable-dev-shm-usage", "--disable-gpu", "--window-size=1400,1000");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get("http://localhost:8080");
    }

    @Test(priority = 1)
    public void parkingDashboardShouldShowTwelveSlots() {
        Assert.assertTrue(driver.getTitle().contains("Smart Parking"));
        wait.until(ExpectedConditions.textToBe(By.id("availableCount"), "12"));
        Assert.assertEquals(driver.findElements(By.cssSelector(".slot")).size(), 12);
    }

    @Test(priority = 2)
    public void userCanBookAvailableSlot() {
        driver.findElement(By.id("ownerName")).sendKeys("Test User");
        driver.findElement(By.id("vehicleNumber")).sendKeys("KA09AB1234");
        driver.findElement(By.id("bookButton")).click();

        wait.until(ExpectedConditions.textToBe(By.id("availableCount"), "11"));
        WebElement occupied = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//article[contains(@class,'occupied') and .//strong[normalize-space()='P-01']]")));
        Assert.assertTrue(occupied.getText().contains("KA09AB1234"));
        Assert.assertTrue(driver.findElement(By.id("message")).getText().contains("P-01"));
    }

    @Test(priority = 3, dependsOnMethods = "userCanBookAvailableSlot")
    public void userCanReleaseBookedSlot() {
        WebElement release = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-release]")));
        release.click();
        wait.until(ExpectedConditions.textToBe(By.id("availableCount"), "12"));
        WebElement available = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//article[.//strong[normalize-space()='P-01'] and .//span[normalize-space()='Available']]")));
        Assert.assertTrue(available.isDisplayed());
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void stopWebApplication() {
        if (application != null) {
            application.close();
        }
    }
}
