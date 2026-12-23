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
 */
public class ObaveznaTestovi extends BaseTest {

    @BeforeClass
    public void startReport() {
        TestLogger.section("IZVESTAJ O TESTIRANJU - JPetStore (" + BASE_URL + ")");
    }

    private String vrednost(String name) {
        return driver.findElement(By.name(name)).getAttribute("value");
    }

    @Test(priority = 1)
    public void registracijaKorisnika() {
        TestExecutor.run("Registracija korisnika",
                "Popunjava formu za registraciju (Register Now) i proverava da je nalog uspesno sacuvan.",
                () -> {
                    open(REGISTER);
                    type(By.name("username"), TestData.USERNAME);
                    type(By.name("password"), TestData.PASSWORD);
                    type(By.name("repeatedPassword"), TestData.PASSWORD);
                    type(By.name("account.firstName"), TestData.FIRST_NAME);
                    type(By.name("account.lastName"), TestData.LAST_NAME);
                    type(By.name("account.email"), TestData.EMAIL);
                    type(By.name("account.phone"), TestData.PHONE);
                    type(By.name("account.address1"), TestData.ADDRESS1);
                    type(By.name("account.address2"), TestData.ADDRESS2);
                    type(By.name("account.city"), TestData.CITY);
                    type(By.name("account.state"), TestData.STATE);
                    type(By.name("account.zip"), TestData.ZIP);
                    type(By.name("account.country"), TestData.COUNTRY);
                    new Select(driver.findElement(By.name("account.languagePreference")))
                            .selectByVisibleText(TestData.LANGUAGE);
                    new Select(driver.findElement(By.name("account.favouriteCategoryId")))
                            .selectByVisibleText(TestData.FAVOURITE_CATEGORY);
                    click(By.name("newAccount"));

                    // uspeh: forma vise nije prikazana i korisnik je na katalogu
                    wait.until(ExpectedConditions.urlContains("Catalog.action"));
                    Assert.assertTrue(driver.findElements(By.name("newAccount")).isEmpty(),
                            "Forma za registraciju je i dalje prikazana (nalog nije sacuvan).");
                    TestExecutor.detail("Kreiran nalog: " + TestData.USERNAME);
                });
    }

    @Test(priority = 2, dependsOnMethods = "registracijaKorisnika")
    public void prijavaKorisnika() {
        TestExecutor.run("Prijava korisnika",
                "Odjavljuje se, zatim se prijavljuje sa registrovanim podacima; test prolazi ako se pojavi link Sign Out.",
                () -> {
                    signOutIfNeeded();
                    signIn(TestData.USERNAME, TestData.PASSWORD);

                    WebElement signOut = wait.until(ExpectedConditions
                            .visibilityOfElementLocated(By.cssSelector("a[href*='signoff']")));
                    Assert.assertTrue(signOut.isDisplayed(), "Korisnik nije prijavljen.");
                    if (!driver.findElements(By.id("WelcomeContent")).isEmpty()) {
                        TestExecutor.detail("Poruka sajta: " + driver.findElement(By.id("WelcomeContent")).getText());
                    }
                });
    }

    @Test(priority = 3, dependsOnMethods = "prijavaKorisnika")
    public void podaciNaProfilu() {
        TestExecutor.run("Provera podataka na profilu",
                "Otvara My Account i poredi sve podatke sa onima unetim pri registraciji.",
                () -> {
                    click(By.cssSelector("a[href*='editAccountForm']"));
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("account.firstName")));

                    Assert.assertTrue(driver.findElement(By.tagName("body")).getText().contains(TestData.USERNAME),
                            "User ID na profilu se razlikuje.");
                    Assert.assertEquals(vrednost("account.firstName"), TestData.FIRST_NAME, "Ime se razlikuje.");
                    Assert.assertEquals(vrednost("account.lastName"), TestData.LAST_NAME, "Prezime se razlikuje.");
                    Assert.assertEquals(vrednost("account.email"), TestData.EMAIL, "Email se razlikuje.");
                    Assert.assertEquals(vrednost("account.phone"), TestData.PHONE, "Telefon se razlikuje.");
                    Assert.assertEquals(vrednost("account.address1"), TestData.ADDRESS1, "Adresa 1 se razlikuje.");
                    Assert.assertEquals(vrednost("account.address2"), TestData.ADDRESS2, "Adresa 2 se razlikuje.");
                    Assert.assertEquals(vrednost("account.city"), TestData.CITY, "Grad se razlikuje.");
                    Assert.assertEquals(vrednost("account.state"), TestData.STATE, "Drzava/oblast se razlikuje.");
                    Assert.assertEquals(vrednost("account.zip"), TestData.ZIP, "Postanski broj se razlikuje.");
                    Assert.assertEquals(vrednost("account.country"), TestData.COUNTRY, "Zemlja se razlikuje.");
                    Assert.assertEquals(
                            new Select(driver.findElement(By.name("account.languagePreference")))
                                    .getFirstSelectedOption().getText(),
                            TestData.LANGUAGE, "Jezik se razlikuje.");
                    Assert.assertEquals(
                            new Select(driver.findElement(By.name("account.favouriteCategoryId")))
                                    .getFirstSelectedOption().getText(),
                            TestData.FAVOURITE_CATEGORY, "Omiljena kategorija se razlikuje.");
                });
    }
}
