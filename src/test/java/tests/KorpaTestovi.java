package tests;

import java.math.BigDecimal;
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
 * i provera ukupne cene. Korpa u JPetStore-u radi i bez prijave.
 */
public class KorpaTestovi extends BaseTest {

    private static final String[] KATEGORIJE = {"FISH", "DOGS", "CATS"};

    private final List<Artikal> dodati = new ArrayList<>();

    @BeforeClass
    public void startReport() {
        TestLogger.section("TESTOVI KORPE");
    }

    /** Proverava tacan ID artikla u korpi (EST-1 se ne sme poklopiti sa EST-14). */
    private boolean uKorpi(String idArtikla) {
        return !driver.findElements(
                By.xpath("//div[@id='Cart']//td/a[normalize-space()='" + idArtikla + "']")).isEmpty();
    }

    @Test(priority = 1)
    public void dodavanjeProizvodaUKorpu() {
        TestExecutor.run("Dodavanje 3 proizvoda u korpu",
                "Dodaje po jedan artikal iz kategorija Fish, Dogs i Cats i proverava da su sva 3 u korpi.",
                () -> {
                    ocistiKorpu();
                    dodati.clear();
                    for (String kategorija : KATEGORIJE) {
                        Artikal a = dodajPrviArtikalIzKategorije(kategorija);
                        dodati.add(a);
                        TestExecutor.detail(kategorija + ": artikal " + a.id + ", cena $" + a.cena);
                    }

                    open(CART);
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("Cart")));
                    Assert.assertEquals(redoviKorpe().size(), 3, "Broj artikala u korpi nije 3.");

                    for (Artikal a : dodati) {
                        Assert.assertTrue(uKorpi(a.id), "Artikal " + a.id + " nije u korpi.");
                    }
                });
    }

    @Test(priority = 2, dependsOnMethods = "dodavanjeProizvodaUKorpu")
    public void ukupnaCenaUKorpi() {
        TestExecutor.run("Provera ukupne cene u korpi",
                "Proverava da je cena x kolicina = ukupno za svaki artikal i da je Sub Total jednak zbiru cena dodatih artikala.",
                () -> {
                    open(CART);
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("Cart")));

                    BigDecimal zbirStavki = BigDecimal.ZERO.setScale(2);
                    for (WebElement red : redoviKorpe()) {
                        List<BigDecimal> iznosi = sviIznosi(red.getText());
                        BigDecimal cenaStavke = iznosi.get(0);
                        BigDecimal ukupnoStavke = iznosi.get(1);
                        int kolicina = Integer.parseInt(
                                red.findElement(By.cssSelector("input[type='text']")).getAttribute("value").trim());
                        Assert.assertEquals(ukupnoStavke, cenaStavke.multiply(new BigDecimal(kolicina)).setScale(2),
                                "Ukupna cena stavke nije cena x kolicina.");
                        zbirStavki = zbirStavki.add(ukupnoStavke);
                    }

                    BigDecimal ocekivano = BigDecimal.ZERO.setScale(2);
                    for (Artikal a : dodati) {
                        ocekivano = ocekivano.add(a.cena);
                    }
                    BigDecimal subTotal = subTotal();
                    TestExecutor.detail("Zbir stavki: $" + zbirStavki + ", Sub Total: $" + subTotal
                            + ", ocekivano: $" + ocekivano);
                    Assert.assertEquals(zbirStavki, ocekivano, "Zbir stavki se razlikuje od zbira dodatih cena.");
                    Assert.assertEquals(subTotal, ocekivano, "Sub Total u korpi se razlikuje od ocekivanog.");
                });
    }
}
