package tests;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import utils.TestExecutor;
import utils.TestLogger;

/**
 * Obavezni testovi (deo 3): performanse otvaranja stranica i prikupljanje
 * podataka o prodavnici/kompaniji (upisuju se u test-report.txt).
 */
public class SajtTestovi extends BaseTest {

    /** Maksimalno dozvoljeno prosecno vreme otvaranja stranice (ms). */
    private static final long PRAG_PROSEK_MS = 10000;

    private static final String NEMA = "nije pronadjeno";

    @BeforeClass
    public void startReport() {
        TestLogger.section("PERFORMANSE I PODACI O KOMPANIJI");
    }

    @Test(priority = 1)
    public void performanseOtvaranjaStranica() {
        TestExecutor.run("Performanse otvaranja stranica",
                "Meri vreme otvaranja 6 razlicitih stranica i racuna prosek; prolazi ako se sve otvore i prosek je ispod "
                        + PRAG_PROSEK_MS + " ms.",
                () -> {
                    String[][] stranice = {
                            {"/", "Pocetna"},
                            {CATALOG, "Katalog"},
                            {kategorijaUrl("FISH"), "Kategorija Fish"},
                            {kategorijaUrl("DOGS"), "Kategorija Dogs"},
                            {CART, "Korpa"},
                            {SIGN_IN, "Sign In"}
                    };

                    long zbir = 0;
                    for (String[] stranica : stranice) {
                        long start = System.nanoTime();
                        driver.get(BASE_URL + stranica[0]);
                        long ms = (System.nanoTime() - start) / 1_000_000;

                        String naslov = driver.getTitle().trim();
                        Assert.assertFalse(naslov.isEmpty() || naslov.contains("404"),
                                "Stranica " + stranica[0] + " se nije ucitala (naslov: " + naslov + ").");
                        TestExecutor.detail(String.format("%-16s: %d ms", stranica[1], ms));
                        zbir += ms;
                    }

                    long prosek = zbir / stranice.length;
                    TestExecutor.detail("PROSECNO VREME OTVARANJA: " + prosek + " ms");
                    Assert.assertTrue(prosek < PRAG_PROSEK_MS,
                            "Prosecno vreme " + prosek + " ms prelazi prag od " + PRAG_PROSEK_MS + " ms.");
                });
    }

    @Test(priority = 2)
    public void podaciOKompaniji() {
        TestExecutor.run("Prikupljanje podataka o kompaniji",
                "Prikuplja podatke o prodavnici sa pocetne stranice, kataloga i footer-a i upisuje ih u izvestaj.",
                () -> {
                    open("/");
                    String naslov = driver.getTitle().trim();
                    String pocetna = tekst(By.tagName("body"));

                    open(CATALOG);
                    String meni = lista(By.cssSelector("#MenuContent a"));
                    String poruka = tekst(By.id("CTA"));
                    String footer = tekst(By.id("Footer"));
                    String hosting = atribut(By.cssSelector("#PoweredBy a"), "href");
                    List<String> kategorije = idKategorija();

                    TestExecutor.detail("PODACI O KOMPANIJI");
                    TestExecutor.detail("Naziv aplikacije (title): " + naslov);
                    TestExecutor.detail("Web adresa             : " + BASE_URL);
                    TestExecutor.detail("Pocetna stranica       : " + pocetna);
                    TestExecutor.detail("Meni                   : " + meni);
                    TestExecutor.detail("Promotivna poruka      : " + poruka);
                    TestExecutor.detail("Footer                 : " + footer);
                    TestExecutor.detail("Hosting (link)         : " + hosting);
                    TestExecutor.detail("Kategorije             : "
                            + (kategorije.isEmpty() ? NEMA : String.join(", ", kategorije)));

                    int ukupnoProizvoda = 0;
                    for (String kategorija : kategorije) {
                        open(kategorijaUrl(kategorija));
                        List<String> proizvodi = new ArrayList<>();
                        for (WebElement red : driver.findElements(
                                By.xpath("//div[@id='Catalog']//tr[.//a[contains(@href,'viewProduct')]]"))) {
                            proizvodi.add(red.getText().trim().replaceAll("\\s+", " "));
                        }
                        ukupnoProizvoda += proizvodi.size();
                        TestExecutor.detail("  " + kategorija + " (" + proizvodi.size() + " proizvoda): "
                                + String.join("; ", proizvodi));
                    }
                    TestExecutor.detail("Ukupan broj proizvoda  : " + ukupnoProizvoda);

                    Assert.assertFalse(naslov.isEmpty(), "Naziv aplikacije nije pronadjen.");
                    Assert.assertFalse(kategorije.isEmpty(), "Kategorije nisu pronadjene.");
                    Assert.assertTrue(ukupnoProizvoda > 0, "Nije pronadjen nijedan proizvod.");
                });
    }

    // ------------------------------------------------------------------
    // Pomocne metode
    // ------------------------------------------------------------------

    private String tekst(By locator) {
        List<WebElement> elementi = driver.findElements(locator);
        if (elementi.isEmpty()) {
            return NEMA;
        }
        String t = elementi.get(0).getText().trim().replaceAll("\\s*\\R\\s*", " | ");
        return t.isEmpty() ? NEMA : t;
    }

    private String atribut(By locator, String atribut) {
        List<WebElement> elementi = driver.findElements(locator);
        if (elementi.isEmpty()) {
            return NEMA;
        }
        String v = elementi.get(0).getAttribute(atribut);
        return v == null || v.isEmpty() ? NEMA : v;
    }

    private String lista(By locator) {
        List<String> stavke = new ArrayList<>();
        for (WebElement el : driver.findElements(locator)) {
            String t = el.getText().trim().replaceAll("\\s*\\R\\s*", " ");
            if (!t.isEmpty()) {
                stavke.add(t);
            }
        }
        return stavke.isEmpty() ? NEMA : String.join(", ", stavke);
    }

    /** ID-jevi kategorija procitani iz linkova (categoryId=FISH ...). */
    private List<String> idKategorija() {
        Set<String> ids = new LinkedHashSet<>();
        Pattern p = Pattern.compile("categoryId=([A-Za-z]+)");
        for (WebElement link : driver.findElements(By.cssSelector("a[href*='viewCategory']"))) {
            Matcher m = p.matcher(link.getAttribute("href"));
            if (m.find()) {
                ids.add(m.group(1).toUpperCase());
            }
        }
        return new ArrayList<>(ids);
    }
}
