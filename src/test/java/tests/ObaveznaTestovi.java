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
                    type(By.name("firstName"), TestData.FIRST_NAME);
                    type(By.name("lastName"), TestData.LAST_NAME);
                    type(By.name("email"), TestData.EMAIL);
                    type(By.name("phone"), TestData.PHONE);
                    type(By.name("address1"), TestData.ADDRESS1);
                    type(By.name("address2"), TestData.ADDRESS2);
                    type(By.name("city"), TestData.CITY);
                    type(By.name("state"), TestData.STATE);
                    type(By.name("zip"), TestData.ZIP);
                    type(By.name("country"), TestData.COUNTRY);
                    new Select(driver.findElement(By.name("languagePreference")))
                            .selectByVisibleText(TestData.LANGUAGE);
                    new Select(driver.findElement(By.name("favouriteCategoryId")))
                            .selectByVisibleText(TestData.FAVOURITE_CATEGORY);
                    click(By.name("newAccount"));

                    // uspeh: korisnik je vracen na katalog i forma vise nije prikazana
                    wait.until(ExpectedConditions.urlMatches(".*/catalog/?$"));
                    Assert.assertTrue(driver.findElements(By.name("newAccount")).isEmpty(),
                            "Forma za registraciju je i dalje prikazana (nalog nije sacuvan).");
                    TestExecutor.detail("Kreiran nalog: " + TestData.USERNAME);
                });
    }

    @Test(priority = 2, dependsOnMethods = "registracijaKorisnika")
    public void prijavaKorisnika() {
        TestExecutor.run("Prijava korisnika",
                "Prijavljuje se sa registrovanim podacima; test prolazi ako se pojavi link Sign Out.",
                () -> {
                    signOutIfNeeded();
                    signIn(TestData.USERNAME, TestData.PASSWORD);

                    WebElement signOut = wait.until(ExpectedConditions.visibilityOfElementLocated(SIGN_OUT_LINK));
                    Assert.assertTrue(signOut.isDisplayed(), "Korisnik nije prijavljen.");
                    TestExecutor.detail("Prijavljen korisnik: " + TestData.USERNAME);
                });
    }

    @Test(priority = 3, dependsOnMethods = "prijavaKorisnika")
    public void podaciNaProfilu() {
        TestExecutor.run("Provera podataka na profilu",
                "Otvara My Account i poredi sve podatke sa onima unetim pri registraciji.",
                () -> {
                    click(MY_ACCOUNT_LINK);
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("firstName")));

                    Assert.assertTrue(driver.findElement(By.tagName("body")).getText().contains(TestData.USERNAME),
                            "User ID na profilu se razlikuje.");
                    Assert.assertEquals(vrednost("firstName"), TestData.FIRST_NAME, "Ime se razlikuje.");
                    Assert.assertEquals(vrednost("lastName"), TestData.LAST_NAME, "Prezime se razlikuje.");
                    Assert.assertEquals(vrednost("email"), TestData.EMAIL, "Email se razlikuje.");
                    Assert.assertEquals(vrednost("phone"), TestData.PHONE, "Telefon se razlikuje.");
                    Assert.assertEquals(vrednost("address1"), TestData.ADDRESS1, "Adresa 1 se razlikuje.");
                    Assert.assertEquals(vrednost("address2"), TestData.ADDRESS2, "Adresa 2 se razlikuje.");
                    Assert.assertEquals(vrednost("city"), TestData.CITY, "Grad se razlikuje.");
                    Assert.assertEquals(vrednost("state"), TestData.STATE, "Drzava/oblast se razlikuje.");
                    Assert.assertEquals(vrednost("zip"), TestData.ZIP, "Postanski broj se razlikuje.");
                    Assert.assertEquals(vrednost("country"), TestData.COUNTRY, "Zemlja se razlikuje.");
                    Assert.assertEquals(
                            new Select(driver.findElement(By.name("languagePreference")))
                                    .getFirstSelectedOption().getText(),
                            TestData.LANGUAGE, "Jezik se razlikuje.");
                    Assert.assertEquals(
                            new Select(driver.findElement(By.name("favouriteCategoryId")))
                                    .getFirstSelectedOption().getText(),
                            TestData.FAVOURITE_CATEGORY, "Omiljena kategorija se razlikuje.");
                });
    }
}
