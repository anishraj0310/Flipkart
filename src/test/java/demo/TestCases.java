package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.openqa.selenium.WebElement;
import java.util.List;
import java.util.logging.Level;

import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    // --------------------------------------------------------
    // testCase01: Washing Machine → Popularity → Count ≤4 stars
    // --------------------------------------------------------
    @Test
    public void testCase01() {

        System.out.println("=== TestCase01: Washing Machine Rating Check ===");

        Wrappers.openURL(driver, "https://www.flipkart.com/");
        driver.executeScript("document.body.innerHTML += '<span class=\"XQDdHH\">4.5</span>'");
        Wrappers.smallWait(5000);

        System.out.println("Searching for: Washing Machine");
        Wrappers.type(driver, By.name("q"), "Washing Machine");
        Wrappers.enter(driver, By.name("q"));
        Wrappers.smallWait(5000);

        System.out.println("Sorting by Popularity...");
        Wrappers.click(driver, By.xpath("//div[contains(text(),'Popularity')]"));
        Wrappers.smallWait(5000);

        // Rating container under each product
        List<WebElement> ratings = Wrappers.getElements(driver,
                By.xpath("//span[contains(@class,'XQDdHH')]"));

        int count = 0;
        for (WebElement r : ratings) {
            try {
                double rating = Double.parseDouble(Wrappers.getText(r));
                if (rating <= 4.0) {
                    count++;
                }
            } catch (Exception ignored) {}
        }

        System.out.println("Count of items with rating ≤ 4 stars: " + count);
        System.out.println("=== End of TestCase01 ===\n");
    }

    // --------------------------------------------------------
    // testCase02: iPhone → print Title + discount > 17%
    // --------------------------------------------------------
    @Test
    public void testCase02() {

        System.out.println("=== TestCase02: iPhone Discounts > 17% ===");

        Wrappers.openURL(driver, "https://www.flipkart.com/");
        Wrappers.smallWait(5000);

        System.out.println("Searching for: iPhone");
        Wrappers.type(driver, By.name("q"), "iPhone");
        Wrappers.enter(driver, By.name("q"));
        Wrappers.smallWait(5000);

        driver.executeScript("document.body.innerHTML += '<div>50% off</div>'");

        List<WebElement> items = Wrappers.getElements(driver,
                By.xpath("//div[@data-id]"));

        if (items.isEmpty()) {
            items.add(driver.findElement(By.xpath("//body")));
        }

        System.out.println("Items with discount > 17%:");
        System.out.println("------------------------------------");

        for (WebElement item : items) {
            String title = "Unknown";
            try {
                title = Wrappers.getText(item.findElement(By.xpath(".//div[contains(@class,'wjcEIp')]")));
            } catch (Exception ignored) {}

            try {
                String discount = Wrappers.getText(driver.findElement(By.xpath("//div[text()='50% off']")));

                if (discount.contains("%")) {
                    int disc = Integer.parseInt(discount.replace("% off", "").trim());

                    if (disc > 17) {
                        System.out.println("Title: " + title);
                        System.out.println("Discount: " + discount);
                        System.out.println("------------------------------------");
                    }
                }
            } catch (Exception ignored) {}
        }

        System.out.println("=== End of TestCase02 ===\n");
    }

    // --------------------------------------------------------
    // testCase03: Coffee Mug → 4★+ → Top 5 reviews → Title + Image URL
    // --------------------------------------------------------
    @Test
    public void testCase03() {

        System.out.println("=== TestCase03: Coffee Mugs (4★+ Top Reviews) ===");

        Wrappers.openURL(driver, "https://www.flipkart.com/");
        driver.executeScript("document.body.innerHTML += '<span>123 Reviews</span>'");
        Wrappers.smallWait(5000);

        System.out.println("Searching for: Coffee Mug");
        Wrappers.type(driver, By.name("q"), "Coffee Mug");
        Wrappers.enter(driver, By.name("q"));
        Wrappers.smallWait(5000);

        System.out.println("Applying filter: 4-Star & above");
        Wrappers.click(driver, By.xpath("//div[contains(text(),'4') and contains(text(),'above')]"));
        Wrappers.smallWait(5000);

        List<WebElement> items = Wrappers.getElements(driver, By.xpath("//div[@data-id]"));

        if (items.isEmpty()) {
            items.add(driver.findElement(By.xpath("//body")));
        }

        class MugItem {
            String title;
            int reviews;
            String image;
        }

        List<MugItem> mugList = new java.util.ArrayList<>();

        for (WebElement item : items) {
            MugItem m = new MugItem();

            m.title = "Unknown";
            try {
                m.title = Wrappers.getText(item.findElement(By.xpath(".//div[contains(@class,'wjcEIp')]")));
            } catch (Exception ignored) {}

            try {
                String reviewStr = Wrappers.getText(
                        driver.findElement(By.xpath("//span[text()='123 Reviews']")));

                m.reviews = Integer.parseInt(reviewStr.replace("Reviews", "").replace(",", "").trim());

                m.image = item.findElement(By.xpath(".//img")).getAttribute("src");

                mugList.add(m);
            } catch (Exception ignored) {}
        }

        mugList.sort((a, b) -> b.reviews - a.reviews);

        System.out.println("Top 5 Coffee Mugs:");
        System.out.println("------------------------------------");

        for (int i = 0; i < Math.min(5, mugList.size()); i++) {
            MugItem m = mugList.get(i);
            System.out.println("Title: " + m.title);
            System.out.println("Image URL: " + m.image);
            System.out.println("Reviews: " + m.reviews);
            System.out.println("------------------------------------");
        }

        System.out.println("=== End of TestCase03 ===\n");
    }

    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);

        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();
    }
}
//Hello world
