package tests;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

/**
 * Pomocni test (nije deo seminarskog rada): proverava koji sajt se otvara
 * u Selenium-ovom Chrome-u bez Cloudflare "Verify you are human" provere.
 * Rezultat se ispisuje u konzolu.
 */
public class ProveraSajta extends BaseTest {

    private static final String[] SAJTOVI = {
            "https://demo.opencart.com/",
            "https://automationexercise.com/",
            "https://demo.nopcommerce.com/"
    };

    @Test
    public void proveriSajtove() {
        for (String url : SAJTOVI) {
            try {
                driver.get(url);
                Thread.sleep(3000);
                String title = driver.getTitle();
                String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
                boolean blokiran = body.contains("verify you are human")
                        || body.contains("just a moment")
                        || title.toLowerCase().contains("just a moment");
                int linkova = driver.findElements(By.tagName("a")).size();
                System.out.println("SAJT: " + url);
                System.out.println("  Naslov : " + title);
                System.out.println("  Linkova: " + linkova);
                System.out.println("  Rezultat: " + (blokiran ? "BLOKIRAN (Cloudflare)" : "OK"));
            } catch (Exception e) {
                System.out.println("SAJT: " + url + "  -> GRESKA: " + e.getMessage());
            }
        }
    }
}
