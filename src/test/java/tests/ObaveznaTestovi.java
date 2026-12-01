package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import utils.TestData;
import utils.TestExecutor;
import utils.TestLogger;

/**
 * Obavezni testovi (deo 1): registracija, prijava, provera podataka profila.
 * Testovi se izvrsavaju redom, jer svaki zavisi od prethodnog.
 *
 * Napomena: Automation Exercise nema stranicu "My account", pa se podaci iz
 * registracije proveravaju na stranici Checkout (Delivery Address) i u zaglavlju
 * ("Logged in as ...").
 */
public class ObaveznaTestovi extends BaseTest {

    @BeforeClass
    public void startReport() {
        TestLogger.section("IZVESTAJ O TESTIRANJU - Automation Exercise (" + BASE_URL + ")");
    }

    @Test(priority = 1)
    public void registracijaKorisnika() {
        TestExecutor.run("Registracija korisnika",
                "Popunjava formu za registraciju (Signup) i proverava poruku ACCOUNT CREATED.",
                () -> {
                    open("/login");
                    type(By.cssSelector("input[data-qa='signup-name']"), TestData.NAME);
                    type(By.cssSelector("input[data-qa='signup-email']"), TestData.EMAIL);
                    jsClick(By.cssSelector("button[data-qa='signup-button']"));

                    // druga strana forme: detalji naloga i adresa
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
                    dismissOverlays();
                    jsClick(By.id("id_gender1"));
                    type(By.id("password"), TestData.PASSWORD);
                    new Select(driver.findElement(By.id("days"))).selectByVisibleText(TestData.BIRTH_DAY);
                    new Select(driver.findElement(By.id("months"))).selectByVisibleText(TestData.BIRTH_MONTH);
                    new Select(driver.findElement(By.id("years"))).selectByVisibleText(TestData.BIRTH_YEAR);
                    type(By.id("first_name"), TestData.FIRST_NAME);
                    type(By.id("last_name"), TestData.LAST_NAME);
                    type(By.id("company"), TestData.COMPANY);
                    type(By.id("address1"), TestData.ADDRESS1);
                    type(By.id("address2"), TestData.ADDRESS2);
                    new Select(driver.findElement(By.id("country"))).selectByVisibleText(TestData.COUNTRY);
                    type(By.id("state"), TestData.STATE);
                    type(By.id("city"), TestData.CITY);
                    type(By.id("zipcode"), TestData.ZIPCODE);
                    type(By.id("mobile_number"), TestData.MOBILE);
                    jsClick(By.cssSelector("button[data-qa='create-account']"));

                    WebElement created = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.cssSelector("h2[data-qa='account-created']")));
                    Assert.assertTrue(created.getText().toUpperCase().contains("ACCOUNT CREATED"),
                            "Poruka o kreiranju naloga nije prikazana, prikazano: " + created.getText());
                    jsClick(By.cssSelector("a[data-qa='continue-button']"));
                });
    }

    @Test(priority = 2, dependsOnMethods = "registracijaKorisnika")
    public void prijavaKorisnika() {
        TestExecutor.run("Prijava korisnika",
                "Odjavljuje se, zatim se prijavljuje sa registrovanim podacima; test prolazi ako pise 'Logged in as <ime>'.",
                () -> {
                    open("/login");
                    logoutIfLoggedIn();
                    open("/login");
                    type(By.cssSelector("input[data-qa='login-email']"), TestData.EMAIL);
                    type(By.cssSelector("input[data-qa='login-password']"), TestData.PASSWORD);
                    jsClick(By.cssSelector("button[data-qa='login-button']"));

                    WebElement loggedIn = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.xpath("//a[contains(.,'Logged in as')]")));
                    Assert.assertTrue(loggedIn.getText().contains(TestData.NAME),
                            "Prijavljen pogresan korisnik, prikazano: " + loggedIn.getText());
                });
    }

    @Test(priority = 3, dependsOnMethods = "prijavaKorisnika")
    public void podaciNaProfilu() {
        TestExecutor.run("Provera podataka na profilu",
                "Odlazi na Checkout i poredi Delivery Address sa podacima unetim pri registraciji.",
                () -> {
                    clearCart();
                    addProductToCart(1);
                    open("/view_cart");
                    jsClick(By.cssSelector("a.check_out"));

                    WebElement address = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.id("address_delivery")));
                    String text = address.getText();

                    String[] ocekivano = {
                            TestData.TITLE + " " + TestData.FIRST_NAME + " " + TestData.LAST_NAME,
                            TestData.COMPANY, TestData.ADDRESS1, TestData.ADDRESS2,
                            TestData.CITY, TestData.STATE, TestData.ZIPCODE,
                            TestData.COUNTRY, TestData.MOBILE
                    };
                    for (String vrednost : ocekivano) {
                        Assert.assertTrue(text.contains(vrednost),
                                "Na profilu nema vrednosti '" + vrednost + "'. Prikazano: " + text);
                    }

                    String header = driver.findElement(By.xpath("//a[contains(.,'Logged in as')]")).getText();
                    Assert.assertTrue(header.contains(TestData.NAME),
                            "Ime u zaglavlju se razlikuje: " + header);
                });
    }
}
