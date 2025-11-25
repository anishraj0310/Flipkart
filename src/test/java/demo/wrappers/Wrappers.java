package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class Wrappers {
    private WebDriver driver;
    public WebElement searchBox;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
    }

    /*
     * Write your selenium wrappers here
     */

    public void clickIfPresent(By locator) {
        List<WebElement> list = driver.findElements(locator);
        if (!list.isEmpty()) {
            list.get(0).click();
        }
    }

    public void type(By locator, String text) {
        WebElement element = driver.findElement(locator);
        element.clear();
        element.sendKeys(text + Keys.ENTER);
    }

    public void click(By locator) {
        driver.findElement(locator).click();
    }

    public List<String> getListText(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return elements.stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public List<WebElement> getElements(By locator) {
        return driver.findElements(locator);
    }
}
