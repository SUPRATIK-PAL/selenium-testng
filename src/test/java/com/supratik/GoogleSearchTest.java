package com.supratik;
import java.io.File;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.awt.Desktop;
import java.awt.Desktop.Action;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.GooglePage;
import utils.DriverFactory;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class GoogleSearchTest {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();
    public static void apiTest(){
        HashMap<String, String> map = new HashMap<>();
        RestAssured.given().pathParam("username", "").auth().preemptive().basic("", "").queryParams(map).when().get("https://www.example.com/user/{uesrname}").then().assertThat().header("", equalTo(""));
    }

    public static void secondPageActions(WebDriver driver) throws Exception{

        try {
            Set<String> windows = driver.getWindowHandles();
            ArrayList<String> windowsList = new ArrayList<>(windows);
            driver.switchTo().window(windowsList.get(1));
            WebElement smallSize = driver.findElement(By.xpath("//p[text()='S']/.."));
            smallSize.click();
            Thread.sleep(Duration.ofSeconds(3));
            WebElement addToBag = driver.findElement(By.xpath("//div[text()='ADD TO BAG']"));
            addToBag.click();
            Thread.sleep(Duration.ofSeconds(5));
            driver.close();
            Thread.sleep(Duration.ofSeconds(3));
            driver.switchTo().window(windowsList.get(0));
            Thread.sleep(Duration.ofSeconds(3));
            driver.navigate().refresh();
            Thread.sleep(Duration.ofSeconds(3));
        } catch (Exception e) {
            throw new Exception("facing issue while working on product details page " + e);
        }
    }

    @BeforeClass
    public void setupExtent() {
        ExtentSparkReporter spark = new ExtentSparkReporter("ExtentReport.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @Parameters({"browser"})
    @Test()
    public void testSearchPinterest() {
        WebDriver driver = DriverFactory.getDriver();
        SoftAssert softAssert = new SoftAssert();

        // Create a separate ExtentTest per thread
        ExtentTest test = extent.createTest("Google Search Test - " + Thread.currentThread().getName());
        testThread.set(test);

        try {
            GooglePage google = new GooglePage(driver);
            Actions action = new Actions(driver);
            google.open();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            List<WebElement> LevisTshirts = driver.findElements(By.xpath("//h3[text()='Levis']/../.."));
            LevisTshirts.get(0).click();
            secondPageActions(driver);
            List<WebElement> LevisTshirtslist = driver.findElements(By.xpath("//h3[text()='Levis']/../.."));
            LevisTshirtslist.get(1).click();
            Thread.sleep(Duration.ofSeconds(2));
            secondPageActions(driver);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement cart = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Bag']")));
            cart.click();
            //span[text()='Bag']/parent::a
            Thread.sleep(Duration.ofSeconds(3));
            List<WebElement> itemPrices = driver.findElements(By.xpath("//div[contains(@class,'itemComponents-base-price')]//div"));
            String firstPrice = itemPrices.get(0).getText();
            int firstPriceAsInt = Integer.parseInt(firstPrice);
            String secondPrice = itemPrices.get(01).getText();
            int secondPriceAsInt = Integer.parseInt(secondPrice);
            System.out.println("prices below");
            System.out.println(firstPriceAsInt);
            System.out.println(secondPriceAsInt);
            Thread.sleep(Duration.ofSeconds(2));
            List<WebElement> prices = driver.findElements(By.xpath("//span[contains(@class,'priceDetail-base-value')]/span[2]"));
            String wholeActualPrice = prices.get(2).getText();
            String actualPrice = wholeActualPrice.substring(1);
            int sum = firstPriceAsInt + secondPriceAsInt;
            softAssert.assertTrue(Integer.parseInt(actualPrice) > sum, "discount is too much");
            System.out.println(sum);

            // secondTshirt.click();
            // Actions action = new Actions(driver);
            // action.keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL).perform();
            // ele.sendKeys(Keys.CONTROL);
            // action.scrollToElement(driver.findElement(By.xpath("//div[text()='HOTSPOT']"))).perform();
            // testThread.get().info("Searched for hotspot");
            // Thread.sleep(Duration.ofSeconds(3));
            // String title = google.getTitle();
            // testThread.get().info("Page title: " + title);
            // softAssert.assertTrue(title.contains("Tooltip"), "tooltip page is not opened");
            // // api part
            // Select dropdown = new Select(ele);
            // dropdown.selectByVisibleText("india");
            // if (title.toLowerCase().contains("pinterest")) {

            //     testThread.get().pass("Test Passed");
            // } else {
            //     testThread.get().fail("Test Failed");
            // }
        } catch (Exception e) {
            testThread.get().fail("Test failed with exception: " + e.getMessage());
        } finally {
            softAssert.assertAll();
            DriverFactory.quitDriver();
        }
    }

    @AfterClass
    public void tearDownExtent() {
        File reportFile = new File("ExtentReport.html");
        if (reportFile.exists()) {
            reportFile.delete();
        }
        // Flush the report (creates a new one)
        extent.flush();
        // Open automatically in browser
        try {
            if (reportFile.exists()) {
                Desktop.getDesktop().browse(reportFile.toURI());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
