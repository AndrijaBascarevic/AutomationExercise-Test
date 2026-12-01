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
        TestLogger.section("IZVESTAJ O TESTIRANJU - nopCommerce (" + BASE_URL + ")");
    }

    private void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    private void logoutIfLoggedIn() {
        if (!driver.findElements(By.cssSelector("a.ico-logout")).isEmpty()) {
            driver.findElement(By.cssSelector("a.ico-logout")).click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a.ico-login")));
        }
    }

    @Test(priority = 1)
    public void registracijaKorisnika() {
        TestExecutor.run("Registracija korisnika",
                "Popunjava formu za registraciju i proverava poruku o uspesnoj registraciji.",
                () -> {
                    driver.get(BASE_URL + "/register?returnUrl=%2F");
                    wait.until(ExpectedConditions.elementToBeClickable(By.id("gender-male"))).click();
                    type(By.id("FirstName"), TestData.FIRST_NAME);
                    type(By.id("LastName"), TestData.LAST_NAME);
                    new Select(driver.findElement(By.name("DateOfBirthDay"))).selectByVisibleText(TestData.BIRTH_DAY);
                    new Select(driver.findElement(By.name("DateOfBirthMonth"))).selectByVisibleText(TestData.BIRTH_MONTH);
                    new Select(driver.findElement(By.name("DateOfBirthYear"))).selectByVisibleText(TestData.BIRTH_YEAR);
                    type(By.id("Email"), TestData.EMAIL);
                    type(By.id("Company"), TestData.COMPANY);
                    type(By.id("Password"), TestData.PASSWORD);
                    type(By.id("ConfirmPassword"), TestData.PASSWORD);
                    driver.findElement(By.id("register-button")).click();

                    WebElement result = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.result")));
                    Assert.assertTrue(result.getText().contains("Your registration completed"),
                            "Poruka o registraciji nije prikazana, prikazano: " + result.getText());
                });
    }

    @Test(priority = 2, dependsOnMethods = "registracijaKorisnika")
    public void prijavaKorisnika() {
        TestExecutor.run("Prijava korisnika",
                "Odjavljuje se, zatim se prijavljuje sa registrovanim podacima; test prolazi ako se pojavi link Log out.",
                () -> {
                    logoutIfLoggedIn();
                    driver.get(BASE_URL + "/login?returnUrl=%2F");
                    type(By.id("Email"), TestData.EMAIL);
                    type(By.id("Password"), TestData.PASSWORD);
                    driver.findElement(By.cssSelector("button.login-button")).click();

                    WebElement logout = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.cssSelector("a.ico-logout")));
                    Assert.assertTrue(logout.isDisplayed(), "Korisnik nije prijavljen.");
                });
    }

    @Test(priority = 3, dependsOnMethods = "prijavaKorisnika")
    public void podaciNaProfilu() {
        TestExecutor.run("Provera podataka na profilu",
                "Otvara My account > Customer info i poredi podatke sa onima unetim pri registraciji.",
                () -> {
                    driver.get(BASE_URL + "/customer/info");
                    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("FirstName")));

                    Assert.assertTrue(driver.findElement(By.id("gender-male")).isSelected(), "Pol se razlikuje.");
                    Assert.assertEquals(driver.findElement(By.id("FirstName")).getAttribute("value"),
                            TestData.FIRST_NAME, "Ime se razlikuje.");
                    Assert.assertEquals(driver.findElement(By.id("LastName")).getAttribute("value"),
                            TestData.LAST_NAME, "Prezime se razlikuje.");
                    Assert.assertEquals(
                            new Select(driver.findElement(By.name("DateOfBirthDay"))).getFirstSelectedOption().getText(),
                            TestData.BIRTH_DAY, "Dan rodjenja se razlikuje.");
                    Assert.assertEquals(
                            new Select(driver.findElement(By.name("DateOfBirthMonth"))).getFirstSelectedOption().getText(),
                            TestData.BIRTH_MONTH, "Mesec rodjenja se razlikuje.");
                    Assert.assertEquals(
                            new Select(driver.findElement(By.name("DateOfBirthYear"))).getFirstSelectedOption().getText(),
                            TestData.BIRTH_YEAR, "Godina rodjenja se razlikuje.");
                    Assert.assertEquals(driver.findElement(By.id("Email")).getAttribute("value"),
                            TestData.EMAIL, "Email se razlikuje.");
                    Assert.assertEquals(driver.findElement(By.id("Company")).getAttribute("value"),
                            TestData.COMPANY, "Kompanija se razlikuje.");
                });
    }
}
