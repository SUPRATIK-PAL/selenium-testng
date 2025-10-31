package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class GooglePage {
    WebDriver driver;

    By searchBox = By.name("q");

    public GooglePage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.manage().window().maximize();
        driver.get("https://www.myntra.com/men-tshirts");
    }

    public void search(String query) {
        driver.findElement(searchBox).sendKeys(query + "\n");
    }

    public String getTitle() {
        return driver.getTitle();
    }
}
