package tests;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import utils.TestExecutor;
import utils.TestLogger;

/**
 * Obavezni testovi (deo 2): dodavanje 3 proizvoda iz razlicitih kategorija u korpu
 * i provera ukupne cene. Korpa gosta radi bez prijave.
 */
public class KorpaTestovi extends BaseTest {

    /** Prva podkategorija iz svake glavne kategorije: Women > Dress, Men > Tshirts, Kids > Dress. */
    private static final String[][] KATEGORIJE = {
            {"/category_products/1", "Women > Dress"},
            {"/category_products/3", "Men > Tshirts"},
            {"/category_products/4", "Kids > Dress"}
    };

    private final List<String> imena = new ArrayList<>();
    private final List<Integer> cene = new ArrayList<>();

    @BeforeClass
    public void startReport() {
        TestLogger.section("TESTOVI KORPE");
    }

    /** "Rs. 1500" -> 1500 */
    private static int cena(String tekst) {
        return Integer.parseInt(tekst.replaceAll("[^0-9]", ""));
    }

    /** Otvara kategoriju, pamti ime i cenu prvog proizvoda i dodaje ga u korpu. */
    private void dodajPrviIzKategorije(String putanja) {
        open(putanja);
        WebElement info = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.cssSelector(".features_items .productinfo")));
        imena.add(info.findElement(By.tagName("p")).getText().trim());
        cene.add(cena(info.findElement(By.tagName("h2")).getText()));
        jsClick(info.findElement(By.cssSelector("a.add-to-cart")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cartModal")));
        jsClick(By.cssSelector("#cartModal button.close-modal"));
    }

    @Test(priority = 1)
    public void dodavanjeProizvodaUKorpu() {
        TestExecutor.run("Dodavanje 3 proizvoda u korpu",
                "Dodaje po jedan proizvod iz kategorija Women, Men i Kids i proverava da su sva 3 u korpi.",
                () -> {
                    clearCart();
                    imena.clear();
                    cene.clear();
                    for (String[] kategorija : KATEGORIJE) {
                        dodajPrviIzKategorije(kategorija[0]);
                    }

                    open("/view_cart");
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("tr[id^='product-']")));
                    List<WebElement> redovi = driver.findElements(By.cssSelector("tr[id^='product-']"));
                    Assert.assertEquals(redovi.size(), 3, "Broj proizvoda u korpi nije 3.");

                    String korpa = driver.findElement(By.id("cart_info_table")).getText();
                    for (String ime : imena) {
                        Assert.assertTrue(korpa.contains(ime), "Proizvod '" + ime + "' nije u korpi.");
                    }
                });
    }

    @Test(priority = 2, dependsOnMethods = "dodavanjeProizvodaUKorpu")
    public void ukupnaCenaUKorpi() {
        TestExecutor.run("Provera ukupne cene u korpi",
                "Proverava da je cena x kolicina = ukupno za svaku stavku i da je zbir jednak zbiru cena dodatih proizvoda.",
                () -> {
                    open("/view_cart");
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("tr[id^='product-']")));
                    List<WebElement> redovi = driver.findElements(By.cssSelector("tr[id^='product-']"));

                    int zbirUKorpi = 0;
                    for (WebElement red : redovi) {
                        int cenaStavke = cena(red.findElement(By.cssSelector("td.cart_price p")).getText());
                        int kolicina = Integer.parseInt(
                                red.findElement(By.cssSelector("td.cart_quantity button")).getText().trim());
                        int ukupnoStavke = cena(red.findElement(By.cssSelector("p.cart_total_price")).getText());
                        Assert.assertEquals(ukupnoStavke, cenaStavke * kolicina,
                                "Ukupna cena stavke nije cena x kolicina.");
                        zbirUKorpi += ukupnoStavke;
                    }

                    int ocekivano = 0;
                    for (int c : cene) {
                        ocekivano += c;
                    }
                    Assert.assertEquals(zbirUKorpi, ocekivano,
                            "Zbir u korpi (" + zbirUKorpi + ") se razlikuje od ocekivanog (" + ocekivano + ").");
                });
    }
}
