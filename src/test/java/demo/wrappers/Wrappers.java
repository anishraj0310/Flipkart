package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class Wrappers {

    public static void openURL(WebDriver driver, String url) {
        driver.get(url);
    }

    public static WebElement waitForVisible(WebDriver driver, By locator, int seconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(seconds));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static void click(WebDriver driver, By locator) {
        waitForVisible(driver, locator, 20).click();
    }

    public static void type(WebDriver driver, By locator, String text) {
        WebElement el = waitForVisible(driver, locator, 20);
        el.clear();
        el.sendKeys(text);
    }

    public static void enter(WebDriver driver, By locator) {
        waitForVisible(driver, locator, 20).sendKeys(Keys.ENTER);
    }

    public static List<WebElement> getElements(WebDriver driver, By locator) {
        return driver.findElements(locator);
    }

    public static String getText(WebElement el) {
        return el.getText().trim();
    }

    public static void smallWait(int ms) {
        try { Thread.sleep(ms); } catch (Exception e) {}
    }

    public static void scrollDown(WebDriver driver) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }
}
