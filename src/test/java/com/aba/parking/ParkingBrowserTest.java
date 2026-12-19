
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
    private static String applicationUrl;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeSuite
    public void startWebApplication() {

        application = SpringApplication.run(
                SmartParkingApplication.class,
                "--server.port=0",
                "--spring.main.banner-mode=off"
        );

        String port = application.getEnvironment()
                .getProperty("local.server.port");

        applicationUrl = "http://localhost:" + port;
    }

    @BeforeMethod
    public void openBrowser() {

        ChromeOptions options = new ChromeOptions();

        options.addArguments(
                "--headless=new",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1400,1000"
        );

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get(applicationUrl);
    }

    @Test(priority = 1)
    public void parkingDashboardShouldShowTwelveSlots() {

        Assert.assertTrue(
                driver.getTitle().contains("Smart Parking"),
                "Dashboard title is incorrect"
        );

        wait.until(
                ExpectedConditions.textToBe(
                        By.id("availableCount"), "12"
                )
        );

        Assert.assertEquals(
                driver.findElements(By.cssSelector(".slot")).size(),
                12,
                "Dashboard should display 12 parking slots"
        );
    }

    @Test(priority = 2)
    public void userCanBookAvailableSlot() {

        driver.findElement(By.id("ownerName"))
                .sendKeys("Test User");

        driver.findElement(By.id("vehicleNumber"))
                .sendKeys("KA09AB1234");

        driver.findElement(By.id("bookButton"))
                .click();

        wait.until(
                ExpectedConditions.textToBe(
                        By.id("availableCount"), "11"
                )
        );

        WebElement occupied = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//article[contains(@class,'occupied') and .//strong[normalize-space()='P-01']]"
                        )
                )
        );

        Assert.assertTrue(
                occupied.getText().contains("KA09AB1234"),
                "Vehicle number should appear in the booked slot"
        );

        Assert.assertTrue(
                driver.findElement(By.id("message"))
                        .getText().contains("P-01"),
                "Booking confirmation should mention P-01"
        );
    }

    @Test(priority = 3, dependsOnMethods = "userCanBookAvailableSlot")
    public void userCanReleaseBookedSlot() {

        WebElement release = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[data-release]")
                )
        );

        release.click();

        wait.until(
                ExpectedConditions.textToBe(
                        By.id("availableCount"), "12"
                )
        );

        WebElement available = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//article[.//strong[normalize-space()='P-01'] and .//span[normalize-space()='Available']]"
                        )
                )
        );

        Assert.assertTrue(
                available.isDisplayed(),
                "Released slot should become available again"
        );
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
