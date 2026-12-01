package tests;

import java.util.ArrayList;
import java.util.List;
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
 * podataka o kompaniji (upisuju se u test-report.txt).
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
                            {"/products", "Proizvodi"},
                            {"/login", "Signup / Login"},
                            {"/view_cart", "Korpa"},
                            {"/contact_us", "Contact Us"},
                            {"/test_cases", "Test Cases"}
                    };

                    long zbir = 0;
                    for (String[] stranica : stranice) {
                        long start = System.nanoTime();
                        driver.get(BASE_URL + stranica[0]);
                        long ms = (System.nanoTime() - start) / 1_000_000;

                        Assert.assertFalse(driver.getTitle().trim().isEmpty(),
                                "Stranica " + stranica[0] + " se nije ucitala.");
                        TestExecutor.detail(String.format("%-16s (%s): %d ms", stranica[1], stranica[0], ms));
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
                "Prikuplja podatke o kompaniji sa pocetne stranice, footer-a i Contact Us stranice i upisuje ih u izvestaj.",
                () -> {
                    open("/");
                    String naslov = driver.getTitle().trim();
                    String meni = lista(By.cssSelector("ul.navbar-nav li a"));
                    String kategorije = lista(By.cssSelector(".category-products .panel-title a"));
                    String brendovi = lista(By.cssSelector(".brands_products li a"));
                    String slogan = tekst(By.cssSelector("#slider-carousel .item.active p"));
                    String footer = tekst(By.cssSelector("footer .footer-bottom"));
                    String pretplata = tekst(By.cssSelector("footer .single-widget h2"));

                    open("/products");
                    int brojProizvoda = driver.findElements(By.cssSelector(".features_items .product-image-wrapper")).size();

                    open("/contact_us");
                    String kontaktNaslov = tekst(By.cssSelector(".contact-form h2"));
                    String emailovi = emailAdrese(driver.getPageSource());

                    TestExecutor.detail("PODACI O KOMPANIJI");
                    TestExecutor.detail("Naziv sajta (title)   : " + naslov);
                    TestExecutor.detail("Slogan                : " + slogan);
                    TestExecutor.detail("Web adresa            : " + BASE_URL);
                    TestExecutor.detail("Meni                  : " + meni);
                    TestExecutor.detail("Kategorije            : " + kategorije);
                    TestExecutor.detail("Brendovi              : " + brendovi);
                    TestExecutor.detail("Broj proizvoda        : " + brojProizvoda);
                    TestExecutor.detail("Kontakt stranica      : " + kontaktNaslov);
                    TestExecutor.detail("Kontakt email adrese  : " + emailovi);
                    TestExecutor.detail("Footer                : " + footer);
                    TestExecutor.detail("Footer (pretplata)    : " + pretplata);

                    Assert.assertFalse(naslov.isEmpty(), "Naziv sajta nije pronadjen.");
                    Assert.assertNotEquals(meni, NEMA, "Meni sajta nije pronadjen.");
                    Assert.assertNotEquals(footer, NEMA, "Footer nije pronadjen.");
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

    private String emailAdrese(String html) {
        Matcher m = Pattern.compile("[A-Za-z0-9._%+-]+@automationexercise\\.com").matcher(html);
        List<String> pronadjeno = new ArrayList<>();
        while (m.find()) {
            if (!pronadjeno.contains(m.group())) {
                pronadjeno.add(m.group());
            }
        }
        return pronadjeno.isEmpty() ? NEMA : String.join(", ", pronadjeno);
    }
}
