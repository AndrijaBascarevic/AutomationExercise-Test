package tests;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

/**
 * Osnovna klasa za sve testove: podize i gasi Chrome i sadrzi pomocne metode.
 * Selenium Manager (ugradjen u Selenium 4.6+) sam skida odgovarajuci chromedriver.
 *
 * Testirana aplikacija: Automation Exercise (https://automationexercise.com).
 * Sajt prikazuje reklame i consent prozor koji prekrivaju elemente, pa se klikovi
 * rade preko JavaScript-a, a reklame se uklanjaju iz stranice.
 */
public abstract class BaseTest {

    protected static final String BASE_URL = "https://automationexercise.com";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        // ne ceka da se ucitaju sve reklame i skripte trece strane
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ------------------------------------------------------------------
    // Pomocne metode
    // ------------------------------------------------------------------

    /** Otvara stranicu (npr. "/login") i uklanja reklame. */
    protected void open(String path) {
        driver.get(BASE_URL + path);
        dismissOverlays();
    }

    /** Prihvata consent prozor i uklanja reklame koje prekrivaju stranicu. */
    protected void dismissOverlays() {
        try {
            List<WebElement> consent = driver.findElements(By.cssSelector("button.fc-cta-consent"));
            if (!consent.isEmpty()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", consent.get(0));
            }
            ((JavascriptExecutor) driver).executeScript(
                    "document.querySelectorAll('.fc-consent-root, .fc-dialog-overlay, ins.adsbygoogle, "
                            + "iframe[id^=\"aswift\"], iframe[id^=\"google_ads\"], #ad_position_box, "
                            + "#dismiss-button').forEach(function(e){e.remove();});"
                            + "document.body.style.overflow='auto';");
        } catch (Exception ignored) {
            // reklame nisu kriticne za test
        }
    }

    /** Klik preko JavaScript-a (ne smetaju reklame i prekrivanja). */
    protected void jsClick(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        js.executeScript("arguments[0].click();", element);
    }

    protected void jsClick(By locator) {
        dismissOverlays();
        jsClick(wait.until(ExpectedConditions.presenceOfElementLocated(locator)));
    }

    /** Brise polje i upisuje tekst. */
    protected void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    /** Odjavljuje korisnika ako je prijavljen. */
    protected void logoutIfLoggedIn() {
        if (!driver.findElements(By.cssSelector("a[href='/logout']")).isEmpty()) {
            jsClick(By.cssSelector("a[href='/logout']"));
            wait.until(ExpectedConditions.urlContains("/login"));
        }
    }

    /** Dodaje proizvod (po ID-u) u korpu sa stranice /products i zatvara prozor "Added". */
    protected void addProductToCart(int productId) {
        open("/products");
        jsClick(By.cssSelector("a.add-to-cart[data-product-id='" + productId + "']"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cartModal")));
        jsClick(By.cssSelector("#cartModal button.close-modal"));
    }

    /** Prazni korpu (korpa prijavljenog korisnika se cuva izmedju poseta). */
    protected void clearCart() {
        open("/view_cart");
        while (true) {
            List<WebElement> deleteLinks = driver.findElements(By.cssSelector("a.cart_quantity_delete"));
            if (deleteLinks.isEmpty()) {
                break;
            }
            WebElement first = deleteLinks.get(0);
            jsClick(first);
            wait.until(ExpectedConditions.stalenessOf(first));
        }
    }
}
