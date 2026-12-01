# Automation Exercise - Selenium testovi

Seminarski rad iz predmeta Testiranje softvera.

Automatsko testiranje web aplikacije online prodavnice **Automation Exercise** (https://automationexercise.com) upotrebom **Selenium WebDriver**-a, **Jave**, **Maven**-a i **TestNG**-a.

> Prvobitno je bio izabran nopCommerce demo, ali on koristi Cloudflare zastitu od botova koja blokira Selenium, pa je projekat prebacen na Automation Exercise.

## Tehnologije

Java 11+ (testirano sa JDK 17), Selenium 4.27, TestNG 7.10, Maven.

## Struktura

```
src/test/java/
  utils/  TestLogger, TestExecutor, TestData
  tests/  BaseTest, ObaveznaTestovi
```

## Pokretanje

1. Instalirati JDK 17 i Google Chrome.
2. Otvoriti projekat u IntelliJ IDEA (Maven projekat).
3. Pokrenuti klasu `tests.ObaveznaTestovi` (Run).
4. Izvestaj se upisuje u `test-report.txt` u korenu projekta.

## Testovi

Obavezni:
- [x] Registracija korisnika
- [x] Prijava korisnika
- [x] Provera podataka na profilu (Checkout / Delivery Address)
- [ ] Dodavanje 3 proizvoda iz razlicitih kategorija u korpu
- [ ] Provera ukupne cene u korpi
- [ ] Performanse otvaranja 5 stranica (prosek)
- [ ] Podaci o kompaniji u test-report.txt

Dodatni testovi: u izradi.
