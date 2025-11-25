package demo;
import demo.wrappers.Wrappers;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    Wrappers wp;
    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

   @Test
    public void testCase01() throws InterruptedException{
        driver.get("https://www.flipkart.com/");
        Thread.sleep(3000);

        wp.searchBox = driver.findElement(By.name("q"));

    // Search Washing Machine
    wp.searchBox.sendKeys("Washing Machine");
    driver.findElement(By.xpath("//button[@type='submit']")).click();
    Thread.sleep(3000);

    // Sort by Popularity
    WebElement popularityOption = driver.findElement(By.xpath("//div[text()='Popularity']"));
    popularityOption.click();

    Thread.sleep(3000);

    // Collect ratings
    List<WebElement> ratingElements = driver.findElements(By.xpath("//div[@class='XQDdHH']"));

    System.out.println("Total rating elements found: " + ratingElements.size());

    int countLessOrEqual4 = 0;

    for (WebElement ratings : ratingElements) {

        String ratingText = ratings.getText();

        if (!ratingText.equals("")) {

            double rating = Double.parseDouble(ratingText);

            if (rating <= 4.0) {
                countLessOrEqual4++;
            }
        }

    }

    System.out.println("Total items with rating ≤ 4 stars: " + countLessOrEqual4);
    }

    @Test
    public void testCase02() throws InterruptedException {
        // Navigate to Flipkart
        driver.get("https://www.flipkart.com/");
        wp.clickIfPresent(By.xpath("//span[text()='✕']"));

        // Search for "iPhone"
        wp.type(By.name("q"), "iPhone");
        Thread.sleep(2500); // allow results to load

        // Optional: ensure results container is visible (if page layout differs)
        // wp.waitForVisible(By.cssSelector("div._1YokD2")); // uncomment if you add wait in wrappers

        // Get product titles and discount nodes as lists of text
        // Title selector for Flipkart search results (mobiles/product listing)
        List<String> titles = wp.getListText(By.xpath("//div[@class='KzDlHZ']"));
        System.out.println("Total titles found: " + titles.size());
        // Discount label (ex: "18% off") selector
        List<String> discounts = wp.getListText(By.xpath("//div[@class='_3Ay6Sb']//span"));
        System.out.println("Total discounts found: " + discounts.size());

        // It's possible discounts list is shorter/longer than titles; iterate over min length
        int items = Math.min(titles.size(), discounts.size());

        System.out.println("Items with discount > 17%:");
        for (int i = 0; i < items; i++) {
            String title = titles.get(i);
            String discountText = discounts.get(i).trim(); // e.g. "18% off" or "16% off"

            if (!discountText.equals("")) {
                // Extract digits from discountText
                String digits = discountText.replaceAll("[^0-9]", ""); // "18"
                if (!digits.equals("")) {
                    int percent = Integer.parseInt(digits);

                    if (percent > 17) {
                        System.out.println(String.format("%s  =>  %d%% off", title, percent));
                    }
                }
            }
        }
    }

    @Test
public void testCase03() throws InterruptedException {

    // 1. Navigate
    driver.get("https://www.flipkart.com/");

    // Close popup if shown
    wp.clickIfPresent(By.xpath("//span[text()='✕']"));

    // 2. Search Coffee Mug
    wp.type(By.name("q"), "Coffee Mug");
    wp.click(By.xpath("//button[@type='submit']"));
    Thread.sleep(2500);

    // 3. Apply "4★ & above" filter
    wp.clickIfPresent(By.xpath("//div[text()='4★ & above']"));
    Thread.sleep(3000);

    // Product containers (Flipkart uses ._1AtVbE for each product tile)
    List<WebElement> products = wp.getElements(By.cssSelector("div._1AtVbE"));

    // Structure to store results
    class MugItem {
        String title;
        String img;
        int reviews;

        MugItem(String t, String i, int r) {
            title = t; img = i; reviews = r;
        }
    }

    List<MugItem> mugList = new java.util.ArrayList<>();

    // 4. Extract title, image, review count
    for (WebElement p : products) {

        List<WebElement> titleEl = p.findElements(By.cssSelector("div._4rR01T, a.s1Q9rs"));
        List<WebElement> imgEl   = p.findElements(By.cssSelector("img._396cs4, img._2r_T1I"));
        List<WebElement> revEl   = p.findElements(By.cssSelector("span._2_R_DZ"));

        if (!titleEl.isEmpty() && !imgEl.isEmpty() && !revEl.isEmpty()) {

            String title = titleEl.get(0).getText().trim();
            String imgUrl = imgEl.get(0).getAttribute("src").trim();

            // Review text format: "(1,242)" or "1,242 Ratings & 128 Reviews"
            String raw = revEl.get(0).getText().trim();

            // extract only the first number inside the reviews block
            String digits = raw.replaceAll("[^0-9]", "");

            if (!digits.equals("")) {
                int reviewCount = Integer.parseInt(digits);

                mugList.add(new MugItem(title, imgUrl, reviewCount));
            }
        }
    }

    // 5. Sort by highest number of reviews
    mugList.sort((a, b) -> Integer.compare(b.reviews, a.reviews));

    // 6. Print top 5 items
    System.out.println("===== Top 5 Coffee Mugs (4★ & above) by Reviews =====");
    int limit = Math.min(5, mugList.size());

    for (int i = 0; i < limit; i++) {
        MugItem m = mugList.get(i);
        System.out.println(
            (i+1) + ". " + m.title +
            " | Reviews: " + m.reviews +
            " | Image: " + m.img
        );
    }
}

    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        wp = new Wrappers(driver);
        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }
}
