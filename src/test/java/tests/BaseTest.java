package tests;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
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
 * Testirana aplikacija: JPetStore (https://petstore.octoperf.com) - online prodavnica
 * kucnih ljubimaca (kategorije Fish, Dogs, Reptiles, Cats, Birds).
 */
public abstract class BaseTest {

    protected static final String BASE_URL = "https://petstore.octoperf.com";

    protected static final String CATALOG = "/catalog";
    protected static final String CART = "/cart";
    protected static final String SIGN_IN = "/account";
    protected static final String REGISTER = "/account/new";

    protected static final By SIGN_IN_LINK = By.xpath("//a[normalize-space()='Sign In']");
    protected static final By SIGN_OUT_LINK =
            By.xpath("//a[contains(translate(.,'SIGNOUT','signout'),'sign out')]");
    protected static final By MY_ACCOUNT_LINK =
            By.xpath("//a[contains(translate(.,'MYACOUNT','myacount'),'my account')]");

    private static final Pattern NOVAC = Pattern.compile("\\$([0-9,]+\\.[0-9]{2})");

    protected WebDriver driver;
    protected WebDriverWait wait;

    /** Artikal dodat u korpu: ID artikla (npr. EST-1) i njegova cena. */
    protected static class Artikal {
        public final String id;
        public final BigDecimal cena;

        public Artikal(String id, BigDecimal cena) {
            this.id = id;
            this.cena = cena;
        }
    }

    @BeforeClass
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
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
    // Opste pomocne metode
    // ------------------------------------------------------------------

    protected void open(String path) {
        driver.get(BASE_URL + path);
    }

    protected static String kategorijaUrl(String kategorija) {
        return CATALOG + "/viewCategory?categoryId=" + kategorija;
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Brise polje i upisuje tekst (forma za prijavu ima unapred popunjene vrednosti). */
    protected void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    protected boolean isLoggedIn() {
        return !driver.findElements(SIGN_OUT_LINK).isEmpty();
    }

    protected void signIn(String username, String password) {
        open(SIGN_IN);
        type(By.name("username"), username);
        type(By.name("password"), password);
        click(By.name("signon"));
    }

    protected void signOutIfNeeded() {
        open(CATALOG);
        if (isLoggedIn()) {
            click(SIGN_OUT_LINK);
            wait.until(ExpectedConditions.presenceOfElementLocated(SIGN_IN_LINK));
        }
    }

    // ------------------------------------------------------------------
    // Novac
    // ------------------------------------------------------------------

    /** "$16.50" -> 16.50 */
    protected static BigDecimal novac(String tekst) {
        List<BigDecimal> iznosi = sviIznosi(tekst);
        if (iznosi.isEmpty()) {
            throw new IllegalArgumentException("Nema iznosa u tekstu: " + tekst);
        }
        return iznosi.get(0);
    }

    /** Svi iznosi ($xx.xx) iz teksta, redom. */
    protected static List<BigDecimal> sviIznosi(String tekst) {
        List<BigDecimal> iznosi = new ArrayList<>();
        Matcher m = NOVAC.matcher(tekst);
        while (m.find()) {
            iznosi.add(new BigDecimal(m.group(1).replace(",", "")).setScale(2));
        }
        return iznosi;
    }

    // ------------------------------------------------------------------
    // Katalog i korpa
    // ------------------------------------------------------------------

    /**
     * Otvara kategoriju (FISH, DOGS, CATS, REPTILES, BIRDS), ulazi u prvi proizvod,
     * dodaje njegov prvi artikal u korpu i vraca ID i cenu tog artikla.
     */
    protected Artikal dodajPrviArtikalIzKategorije(String kategorija) {
        open(kategorijaUrl(kategorija));
        WebElement proizvod = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.cssSelector("#Catalog a[href*='viewProduct']")));
        driver.get(proizvod.getAttribute("href"));

        WebElement dodaj = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.cssSelector("#Catalog a[href*='addItem']")));
        Matcher m = Pattern.compile("workingItemId=([^&]+)").matcher(dodaj.getAttribute("href"));
        if (!m.find()) {
            throw new IllegalStateException("Ne mogu da procitam ID artikla iz linka.");
        }
        String id = m.group(1);
        BigDecimal cena = novac(dodaj.findElement(By.xpath("./ancestor::tr")).getText());

        dodaj.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("Cart")));
        return new Artikal(id, cena);
    }

    /** Redovi korpe (redovi tabele koji imaju polje za kolicinu). */
    protected List<WebElement> redoviKorpe() {
        return driver.findElements(By.xpath("//div[@id='Cart']//tr[.//input[@type='text']]"));
    }

    /** Sub Total iz korpe. */
    protected BigDecimal subTotal() {
        WebElement el = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.xpath("//td[contains(.,'Sub Total')]")));
        return novac(el.getText());
    }

    /** Prazni korpu. */
    protected void ocistiKorpu() {
        open(CART);
        while (true) {
            List<WebElement> ukloni = driver.findElements(By.cssSelector("a[href*='removeItem']"));
            if (ukloni.isEmpty()) {
                break;
            }
            WebElement prvi = ukloni.get(0);
            prvi.click();
            wait.until(ExpectedConditions.stalenessOf(prvi));
        }
    }
}
