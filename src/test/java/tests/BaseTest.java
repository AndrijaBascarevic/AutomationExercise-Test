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

    protected static final String CATALOG = "/actions/Catalog.action";
    protected static final String CART = "/actions/Cart.action?viewCart=";
    protected static final String SIGN_IN = "/actions/Account.action?signonForm=";
    protected static final String REGISTER = "/actions/Account.action?newAccountForm=";
    protected static final String MY_ACCOUNT = "/actions/Account.action?editAccountForm=";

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

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Brise polje i upisuje tekst. */
    protected void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    protected boolean isLoggedIn() {
        return !driver.findElements(By.cssSelector("a[href*='signoff']")).isEmpty();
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
            click(By.cssSelector("a[href*='signoff']"));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a[href*='signonForm']")));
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
        open(CATALOG + "?viewCategory=&categoryId=" + kategorija);
        WebElement proizvod = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.cssSelector("#Catalog a[href*='viewProduct']")));
        driver.get(proizvod.getAttribute("href"));

        WebElement dodaj = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.cssSelector("#Catalog a[href*='addItemToCart']")));
        Matcher m = Pattern.compile("workingItemId=([^&]+)").matcher(dodaj.getAttribute("href"));
        if (!m.find()) {
            throw new IllegalStateException("Ne mogu da procitam ID artikla iz linka.");
        }
        String id = m.group(1);
        BigDecimal cena = novac(dodaj.findElement(By.xpath("./ancestor::tr")).getText());

        dodaj.click();
        wait.until(ExpectedConditions.urlContains("Cart.action"));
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
            List<WebElement> ukloni = driver.findElements(By.cssSelector("a[href*='removeItemFromCart']"));
            if (ukloni.isEmpty()) {
                break;
            }
            WebElement prvi = ukloni.get(0);
            prvi.click();
            wait.until(ExpectedConditions.stalenessOf(prvi));
        }
    }
}
