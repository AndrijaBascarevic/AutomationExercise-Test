package tests;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import utils.TestData;
import utils.TestExecutor;
import utils.TestLogger;

/**
 * Dodatni testovi (van obaveznih): negativna prijava, pretraga, kategorije,
 * detalji artikla, promena kolicine, uklanjanje iz korpe, izmena naloga,
 * odjava i checkout bez prijave.
 *
 * Testovi "izmena naloga" i "odjava" koriste nalog napravljen u ObaveznaTestovi,
 * pa se klasa pokrece posle nje (testng.xml).
 */
public class DodatniTestovi extends BaseTest {

    private static final String[] KATEGORIJE = {"FISH", "DOGS", "CATS", "REPTILES", "BIRDS"};

    @BeforeClass
    public void startReport() {
        TestLogger.section("DODATNI TESTOVI");
    }

    /** Proverava tacan ID artikla u korpi (EST-1 se ne sme poklopiti sa EST-11). */
    private boolean uKorpi(String idArtikla) {
        return !driver.findElements(
                By.xpath("//div[@id='Cart']//td/a[normalize-space()='" + idArtikla + "']")).isEmpty();
    }

    @Test(priority = 1)
    public void negativnaPrijava() {
        TestExecutor.run("Negativna prijava (pogresni podaci)",
                "Pokusava prijavu sa nepostojecim korisnikom i pogresnom lozinkom; prolazi ako se prikaze poruka o gresci, korisnik nije prijavljen i ostaje na stranici za prijavu.",
                () -> {
                    signIn("nepostojeci" + System.currentTimeMillis(), "pogresnaLozinka1");
                    // cekamo samu poruku o gresci (a ne samo formu, koja postoji i pre odgovora sajta)
                    WebElement poruka = wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//*[contains(text(),'Invalid username or password')]")));
                    TestExecutor.detail("Poruka sajta: " + poruka.getText().trim());
                    Assert.assertFalse(isLoggedIn(), "Korisnik je prijavljen sa pogresnim podacima.");
                    Assert.assertFalse(driver.findElements(By.name("signon")).isEmpty(),
                            "Forma za prijavu nije prikazana nakon neuspesne prijave.");
                });
    }

    @Test(priority = 2)
    public void pretragaProizvoda() {
        TestExecutor.run("Pretraga proizvoda",
                "Pretrazuje proizvode po reci 'dog' i proverava da su prikazani rezultati.",
                () -> {
                    open(CATALOG);
                    type(By.name("keyword"), "dog");
                    click(By.name("searchProducts"));
                    wait.until(ExpectedConditions.presenceOfElementLocated(
                            By.cssSelector("#Catalog a[href*='viewProduct']")));
                    int n = driver.findElements(By.cssSelector("#Catalog a[href*='viewProduct']")).size();
                    TestExecutor.detail("Broj rezultata za 'dog': " + n);
                    Assert.assertTrue(n > 0, "Pretraga nije vratila nijedan proizvod.");
                });
    }

    @Test(priority = 3)
    public void prikazSvihKategorija() {
        TestExecutor.run("Prikaz svih kategorija",
                "Otvara svih 5 kategorija (Fish, Dogs, Cats, Reptiles, Birds) i proverava naslov i da imaju proizvode.",
                () -> {
                    for (String kategorija : KATEGORIJE) {
                        open(kategorijaUrl(kategorija));
                        WebElement naslov = wait.until(ExpectedConditions
                                .visibilityOfElementLocated(By.cssSelector("#Catalog h2")));
                        Assert.assertEquals(naslov.getText().trim().toUpperCase(), kategorija,
                                "Kategorija " + kategorija + " nema ocekivani naslov.");
                        int n = driver.findElements(By.cssSelector("#Catalog a[href*='viewProduct']")).size();
                        TestExecutor.detail(kategorija + ": " + n + " proizvoda");
                        Assert.assertTrue(n > 0, "Kategorija " + kategorija + " nema proizvoda.");
                    }
                });
    }

    @Test(priority = 4)
    public void detaljiArtikla() {
        TestExecutor.run("Detalji artikla",
                "Otvara prvi proizvod iz kategorije Reptiles, zatim njegov prvi artikal i proverava da su prikazani cena i dugme Add to Cart.",
                () -> {
                    open(kategorijaUrl("REPTILES"));
                    WebElement proizvod = wait.until(ExpectedConditions
                            .presenceOfElementLocated(By.cssSelector("#Catalog a[href*='viewProduct']")));
                    driver.get(proizvod.getAttribute("href"));

                    WebElement artikal = wait.until(ExpectedConditions
                            .presenceOfElementLocated(By.cssSelector("#Catalog a[href*='viewItem']")));
                    driver.get(artikal.getAttribute("href"));

                    WebElement katalog = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.id("Catalog")));
                    String detalji = katalog.getText().replaceAll("\\s*\\R\\s*", " | ");
                    TestExecutor.detail("Detalji: " + detalji);
                    Assert.assertTrue(detalji.contains("$"), "Cena artikla nije prikazana.");
                    Assert.assertFalse(driver.findElements(By.cssSelector("a[href*='addItem']")).isEmpty(),
                            "Dugme Add to Cart nije prikazano.");
                });
    }

    @Test(priority = 5)
    public void promenaKolicineUKorpi() {
        TestExecutor.run("Promena kolicine artikla u korpi",
                "Dodaje artikal, menja kolicinu na 3, klikne Update Cart i proverava ukupnu cenu i Sub Total.",
                () -> {
                    ocistiKorpu();
                    Artikal a = dodajPrviArtikalIzKategorije("BIRDS");
                    open(CART);

                    WebElement polje = redoviKorpe().get(0).findElement(By.cssSelector("input[type='text']"));
                    polje.clear();
                    polje.sendKeys("3");
                    click(By.name("updateCartQuantities"));
                    wait.until(ExpectedConditions.stalenessOf(polje));

                    WebElement red = redoviKorpe().get(0);
                    int kolicina = Integer.parseInt(
                            red.findElement(By.cssSelector("input[type='text']")).getAttribute("value").trim());
                    List<BigDecimal> iznosi = sviIznosi(red.getText());
                    BigDecimal ocekivano = a.cena.multiply(new BigDecimal(3)).setScale(2);
                    TestExecutor.detail("Kolicina: " + kolicina + ", cena: $" + iznosi.get(0)
                            + ", ukupno: $" + iznosi.get(1) + ", Sub Total: $" + subTotal());
                    Assert.assertEquals(kolicina, 3, "Kolicina u korpi nije 3.");
                    Assert.assertEquals(iznosi.get(1), ocekivano, "Ukupna cena nije cena x 3.");
                    Assert.assertEquals(subTotal(), ocekivano, "Sub Total nije cena x 3.");
                });
    }

    @Test(priority = 6)
    public void uklanjanjeIzKorpe() {
        TestExecutor.run("Uklanjanje artikla iz korpe",
                "Dodaje 2 artikla, uklanja prvi i proverava da je ostao jedan sa ispravnim Sub Total-om, zatim uklanja i drugi i proverava da je korpa prazna.",
                () -> {
                    ocistiKorpu();
                    Artikal prvi = dodajPrviArtikalIzKategorije("FISH");
                    Artikal drugi = dodajPrviArtikalIzKategorije("REPTILES");
                    open(CART);
                    Assert.assertEquals(redoviKorpe().size(), 2, "U korpi nisu 2 artikla.");
                    Assert.assertTrue(uKorpi(prvi.id) && uKorpi(drugi.id), "Oba artikla moraju biti u korpi.");

                    // href zavrsava tacnim ID-jem (EST-1 ne sme da pogodi EST-11)
                    WebElement ukloniPrvi = driver.findElement(By.cssSelector(
                            "a[href*='removeItem'][href$='workingItemId=" + prvi.id + "']"));
                    ukloniPrvi.click();
                    wait.until(ExpectedConditions.stalenessOf(ukloniPrvi));

                    Assert.assertEquals(redoviKorpe().size(), 1, "Posle uklanjanja nije ostao tacno 1 artikal.");
                    Assert.assertFalse(uKorpi(prvi.id), "Uklonjeni artikal je i dalje u korpi.");
                    Assert.assertTrue(uKorpi(drugi.id), "Preostali artikal nije u korpi.");
                    Assert.assertEquals(subTotal(), drugi.cena, "Sub Total nije jednak ceni preostalog artikla.");

                    WebElement ukloniDrugi = driver.findElement(By.cssSelector("a[href*='removeItem']"));
                    ukloniDrugi.click();
                    wait.until(ExpectedConditions.stalenessOf(ukloniDrugi));
                    TestExecutor.detail("Korpa posle uklanjanja svih artikala: "
                            + driver.findElement(By.id("Cart")).getText().replaceAll("\\s*\\R\\s*", " | "));
                    Assert.assertTrue(redoviKorpe().isEmpty(), "Korpa nije prazna.");
                });
    }

    @Test(priority = 7)
    public void izmenaNaloga() {
        TestExecutor.run("Izmena podataka naloga",
                "Prijavljuje se, menja broj telefona u My Account, cuva i proverava da je nova vrednost sacuvana. "
                        + "(Zahteva prethodno pokretanje ObaveznaTestovi.)",
                () -> {
                    signIn(TestData.USERNAME, TestData.PASSWORD);
                    wait.until(ExpectedConditions.presenceOfElementLocated(SIGN_OUT_LINK));

                    click(MY_ACCOUNT_LINK);
                    type(By.name("phone"), "0659999999");
                    click(By.xpath("//div[@id='Content']//input[@type='submit'][1]"));

                    open(CATALOG);
                    click(MY_ACCOUNT_LINK);
                    WebElement telefon = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.name("phone")));
                    Assert.assertEquals(telefon.getAttribute("value"), "0659999999", "Telefon nije izmenjen.");
                });
    }

    @Test(priority = 8)
    public void odjavaKorisnika() {
        TestExecutor.run("Odjava korisnika",
                "Klikne Sign Out i proverava da korisnik vise nije prijavljen (prikazan je Sign In). "
                        + "(Zahteva prethodno pokretanje ObaveznaTestovi.)",
                () -> {
                    open(CATALOG);
                    if (!isLoggedIn()) {
                        signIn(TestData.USERNAME, TestData.PASSWORD);
                        wait.until(ExpectedConditions.presenceOfElementLocated(SIGN_OUT_LINK));
                    }
                    click(SIGN_OUT_LINK);
                    wait.until(ExpectedConditions.presenceOfElementLocated(SIGN_IN_LINK));
                    Assert.assertFalse(isLoggedIn(), "Link Sign Out je i dalje prikazan, korisnik nije odjavljen.");
                });
    }

    @Test(priority = 9, dependsOnMethods = "odjavaKorisnika")
    public void checkoutBezPrijave() {
        TestExecutor.run("Checkout bez prijave",
                "Dodaje artikal u korpu kao neprijavljen korisnik i klikne Proceed to Checkout; prolazi ako sajt trazi prijavu.",
                () -> {
                    ocistiKorpu();
                    dodajPrviArtikalIzKategorije("CATS");
                    open(CART);
                    click(By.xpath("//a[contains(@href,'/order/new')]"));

                    wait.until(ExpectedConditions.presenceOfElementLocated(By.name("signon")));
                    TestExecutor.detail("Prikazana je stranica za prijavu: "
                            + driver.findElement(By.id("Content")).getText().replaceAll("\\s*\\R\\s*", " | "));
                    Assert.assertFalse(isLoggedIn(), "Korisnik je prijavljen, a ne bi trebalo da bude.");
                });
    }
}
