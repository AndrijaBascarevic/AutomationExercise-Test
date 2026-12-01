package tests;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import utils.TestData;
import utils.TestExecutor;
import utils.TestLogger;

/**
 * Dodatni testovi (van obaveznih): negativna prijava, pretraga, filtriranje po
 * kategoriji i brendu, detalji proizvoda, kolicina u korpi, uklanjanje iz korpe,
 * Contact Us forma, subscription, postojeci email i odjava.
 *
 * Testovi 9 i 10 koriste nalog napravljen u ObaveznaTestovi, pa se klasa
 * pokrece posle nje (testng.xml).
 */
public class DodatniTestovi extends BaseTest {

    @BeforeClass
    public void startReport() {
        TestLogger.section("DODATNI TESTOVI");
    }

    /** "Rs. 1500" -> 1500 */
    private static int cena(String tekst) {
        return Integer.parseInt(tekst.replaceAll("[^0-9]", ""));
    }

    private int brojProizvoda() {
        return driver.findElements(By.cssSelector(".features_items .product-image-wrapper")).size();
    }

    private void prijaviSe(String email, String lozinka) {
        open("/login");
        type(By.cssSelector("input[data-qa='login-email']"), email);
        type(By.cssSelector("input[data-qa='login-password']"), lozinka);
        jsClick(By.cssSelector("button[data-qa='login-button']"));
    }

    @Test(priority = 1)
    public void negativnaPrijava() {
        TestExecutor.run("Negativna prijava (pogresni podaci)",
                "Pokusava prijavu sa nepostojecim emailom i pogresnom lozinkom; prolazi ako se prikaze poruka o gresci i korisnik nije prijavljen.",
                () -> {
                    prijaviSe("nepostojeci." + System.currentTimeMillis() + "@example.com", "pogresnaLozinka1");
                    WebElement greska = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.xpath("//p[contains(.,'incorrect')]")));
                    TestExecutor.detail("Poruka sajta: " + greska.getText());
                    Assert.assertTrue(driver.findElements(By.cssSelector("a[href='/logout']")).isEmpty(),
                            "Korisnik je prijavljen sa pogresnim podacima.");
                });
    }

    @Test(priority = 2)
    public void pretragaProizvoda() {
        TestExecutor.run("Pretraga proizvoda",
                "Pretrazuje proizvode po reci 'dress' i proverava da su prikazani rezultati pretrage.",
                () -> {
                    open("/products");
                    type(By.id("search_product"), "dress");
                    jsClick(By.id("submit_search"));
                    wait.until(ExpectedConditions.urlContains("search="));

                    WebElement naslov = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.cssSelector(".features_items h2.title")));
                    Assert.assertTrue(naslov.getText().toUpperCase().contains("SEARCHED PRODUCTS"),
                            "Naslov nije 'Searched Products', prikazano: " + naslov.getText());
                    int n = brojProizvoda();
                    TestExecutor.detail("Broj rezultata za 'dress': " + n);
                    Assert.assertTrue(n > 0, "Pretraga nije vratila nijedan proizvod.");
                });
    }

    @Test(priority = 3)
    public void filtriranjePoKategoriji() {
        TestExecutor.run("Filtriranje po kategoriji",
                "Otvara kategoriju Men > Tshirts i proverava naslov i da postoje proizvodi.",
                () -> {
                    open("/category_products/3");
                    WebElement naslov = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.cssSelector(".features_items h2.title")));
                    Assert.assertTrue(naslov.getText().toUpperCase().contains("TSHIRTS"),
                            "Naslov kategorije nije ocekivan: " + naslov.getText());
                    int n = brojProizvoda();
                    TestExecutor.detail("Naslov: " + naslov.getText() + ", broj proizvoda: " + n);
                    Assert.assertTrue(n > 0, "Kategorija nema proizvoda.");
                });
    }

    @Test(priority = 4)
    public void filtriranjePoBrendu() {
        TestExecutor.run("Filtriranje po brendu",
                "Otvara brend Polo i proverava naslov i da postoje proizvodi.",
                () -> {
                    open("/brand_products/Polo");
                    WebElement naslov = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.cssSelector(".features_items h2.title")));
                    Assert.assertTrue(naslov.getText().toUpperCase().contains("POLO"),
                            "Naslov brenda nije ocekivan: " + naslov.getText());
                    int n = brojProizvoda();
                    TestExecutor.detail("Naslov: " + naslov.getText() + ", broj proizvoda: " + n);
                    Assert.assertTrue(n > 0, "Brend nema proizvoda.");
                });
    }

    @Test(priority = 5)
    public void detaljiProizvoda() {
        TestExecutor.run("Detalji proizvoda",
                "Otvara detalje prvog proizvoda sa liste i proverava da se naziv poklapa i da su prikazani cena, dostupnost i brend.",
                () -> {
                    open("/products");
                    WebElement info = wait.until(ExpectedConditions
                            .presenceOfElementLocated(By.cssSelector(".features_items .productinfo")));
                    String ime = info.findElement(By.tagName("p")).getText().trim();
                    String link = driver.findElement(By.cssSelector(".features_items .choose a")).getAttribute("href");

                    driver.get(link);
                    dismissOverlays();
                    WebElement naziv = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.cssSelector(".product-information h2")));
                    Assert.assertEquals(naziv.getText().trim(), ime, "Naziv na detaljima se razlikuje od liste.");

                    String detalji = driver.findElement(By.cssSelector(".product-information")).getText();
                    TestExecutor.detail("Detalji: " + detalji.replaceAll("\\s*\\R\\s*", " | "));
                    Assert.assertTrue(detalji.contains("Rs."), "Cena nije prikazana.");
                    Assert.assertTrue(detalji.contains("Availability"), "Dostupnost nije prikazana.");
                    Assert.assertTrue(detalji.contains("Brand"), "Brend nije prikazan.");
                });
    }

    @Test(priority = 6)
    public void promenaKolicineUKorpi() {
        TestExecutor.run("Promena kolicine proizvoda",
                "Dodaje proizvod u kolicini 3 i proverava da korpa prikazuje kolicinu 3 i ukupnu cenu = cena x 3.",
                () -> {
                    clearCart();
                    open("/product_details/1");
                    WebElement kolicina = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("quantity")));
                    kolicina.clear();
                    kolicina.sendKeys("3");
                    jsClick(By.cssSelector("button.cart"));
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cartModal")));
                    jsClick(By.cssSelector("#cartModal button.close-modal"));

                    open("/view_cart");
                    WebElement red = wait.until(ExpectedConditions
                            .presenceOfElementLocated(By.cssSelector("tr[id^='product-']")));
                    int kolicinaUKorpi = Integer.parseInt(
                            red.findElement(By.cssSelector("td.cart_quantity button")).getText().trim());
                    int cenaStavke = cena(red.findElement(By.cssSelector("td.cart_price p")).getText());
                    int ukupno = cena(red.findElement(By.cssSelector("p.cart_total_price")).getText());
                    TestExecutor.detail("Kolicina: " + kolicinaUKorpi + ", cena: " + cenaStavke + ", ukupno: " + ukupno);
                    Assert.assertEquals(kolicinaUKorpi, 3, "Kolicina u korpi nije 3.");
                    Assert.assertEquals(ukupno, cenaStavke * 3, "Ukupna cena nije cena x 3.");
                });
    }

    @Test(priority = 7)
    public void uklanjanjeIzKorpe() {
        TestExecutor.run("Uklanjanje proizvoda iz korpe",
                "Dodaje 2 proizvoda, uklanja prvi i proverava da je ostao jedan i da je njegova cena ispravna.",
                () -> {
                    clearCart();
                    addProductToCart(1);
                    addProductToCart(2);
                    open("/view_cart");
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("product-2")));
                    Assert.assertEquals(driver.findElements(By.cssSelector("tr[id^='product-']")).size(), 2,
                            "U korpi nisu 2 proizvoda.");

                    jsClick(By.cssSelector("tr#product-1 a.cart_quantity_delete"));
                    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("product-1")));

                    List<WebElement> redovi = driver.findElements(By.cssSelector("tr[id^='product-']"));
                    Assert.assertEquals(redovi.size(), 1, "Posle uklanjanja nije ostao tacno 1 proizvod.");
                    Assert.assertTrue(driver.findElements(By.id("product-1")).isEmpty(),
                            "Uklonjeni proizvod je i dalje u korpi.");

                    WebElement ostao = redovi.get(0);
                    int cenaStavke = cena(ostao.findElement(By.cssSelector("td.cart_price p")).getText());
                    int ukupno = cena(ostao.findElement(By.cssSelector("p.cart_total_price")).getText());
                    TestExecutor.detail("Preostala stavka: cena " + cenaStavke + ", ukupno " + ukupno);
                    Assert.assertEquals(ukupno, cenaStavke, "Ukupna cena preostale stavke nije ispravna.");
                });
    }

    @Test(priority = 8)
    public void contactUsForma() {
        TestExecutor.run("Contact Us forma",
                "Popunjava i salje Contact Us formu, potvrdjuje dijalog i proverava poruku o uspesnom slanju.",
                () -> {
                    open("/contact_us");
                    type(By.cssSelector("input[data-qa='name']"), TestData.NAME);
                    type(By.cssSelector("input[data-qa='email']"), TestData.EMAIL);
                    type(By.cssSelector("input[data-qa='subject']"), "Testiranje softvera");
                    type(By.cssSelector("textarea[data-qa='message']"), "Ovo je automatska poruka iz Selenium testa.");

                    WebElement posalji = wait.until(ExpectedConditions
                            .presenceOfElementLocated(By.cssSelector("input[data-qa='submit-button']")));
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", posalji);
                    dismissOverlays();
                    posalji.click();
                    wait.until(ExpectedConditions.alertIsPresent()).accept();

                    WebElement uspeh = wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[contains(@class,'alert-success') and contains(.,'Success')]")));
                    TestExecutor.detail("Poruka sajta: " + uspeh.getText());
                    Assert.assertTrue(uspeh.getText().contains("Success"), "Poruka o uspehu nije prikazana.");
                });
    }

    @Test(priority = 9)
    public void subscriptionUFooteru() {
        TestExecutor.run("Subscription u footer-u",
                "Upisuje email u Subscription polje u footer-u i proverava poruku o uspesnoj pretplati.",
                () -> {
                    open("/");
                    type(By.id("susbscribe_email"), TestData.EMAIL);
                    jsClick(By.id("subscribe"));
                    WebElement poruka = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.id("success-subscribe")));
                    TestExecutor.detail("Poruka sajta: " + poruka.getText());
                    Assert.assertTrue(poruka.getText().toLowerCase().contains("subscribed"),
                            "Poruka o pretplati nije prikazana.");
                });
    }

    @Test(priority = 10)
    public void registracijaSaPostojecimEmailom() {
        TestExecutor.run("Registracija sa vec postojecim emailom",
                "Pokusava registraciju sa emailom iz ObaveznaTestovi; prolazi ako sajt prikaze da email vec postoji. "
                        + "(Zahteva prethodno pokretanje ObaveznaTestovi.)",
                () -> {
                    open("/login");
                    type(By.cssSelector("input[data-qa='signup-name']"), TestData.NAME);
                    type(By.cssSelector("input[data-qa='signup-email']"), TestData.EMAIL);
                    jsClick(By.cssSelector("button[data-qa='signup-button']"));
                    WebElement greska = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.xpath("//p[contains(.,'already exist')]")));
                    TestExecutor.detail("Poruka sajta: " + greska.getText());
                    Assert.assertTrue(greska.isDisplayed());
                });
    }

    @Test(priority = 11)
    public void odjavaKorisnika() {
        TestExecutor.run("Odjava korisnika",
                "Prijavljuje se, klikne Logout i proverava da je korisnik odjavljen. "
                        + "(Zahteva prethodno pokretanje ObaveznaTestovi.)",
                () -> {
                    prijaviSe(TestData.EMAIL, TestData.PASSWORD);
                    wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.xpath("//a[contains(.,'Logged in as')]")));

                    jsClick(By.cssSelector("a[href='/logout']"));
                    wait.until(ExpectedConditions.urlContains("/login"));
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("input[data-qa='login-email']")));
                    Assert.assertTrue(driver.findElements(By.cssSelector("a[href='/logout']")).isEmpty(),
                            "Link Logout je i dalje prikazan, korisnik nije odjavljen.");
                });
    }
}
