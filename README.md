# Automation Exercise - Selenium testovi

Seminarski rad iz predmeta Testiranje softvera.

Automatsko testiranje web aplikacije online prodavnice **Automation Exercise** (https://automationexercise.com) upotrebom **Selenium WebDriver**-a, **Jave**, **Maven**-a i **TestNG**-a.

> Prvobitno je bio izabran nopCommerce demo, ali on koristi Cloudflare zastitu od botova koja blokira Selenium, pa je projekat prebacen na Automation Exercise.

## Tehnologije

Java 11+ (testirano sa JDK 17), Selenium 4.27, TestNG 7.10, Maven.

## Struktura

```
testng.xml                      (pokrece sve testove odjednom)
src/test/java/
  utils/  TestLogger, TestExecutor, TestData
  tests/  BaseTest, ObaveznaTestovi, KorpaTestovi, SajtTestovi, DodatniTestovi
```

## Pokretanje

1. Instalirati JDK 17 i Google Chrome.
2. Otvoriti projekat u IntelliJ IDEA (Maven projekat).
3. Desni klik na `testng.xml` -> Run (pokrece sve testove) ili pokrenuti pojedinacnu klasu.
4. Izvestaj se upisuje u `test-report.txt` u korenu projekta.

## Testovi

Obavezni:
- [x] Registracija korisnika
- [x] Prijava korisnika
- [x] Provera podataka na profilu (Checkout / Delivery Address)
- [x] Dodavanje 3 proizvoda iz razlicitih kategorija u korpu
- [x] Provera ukupne cene u korpi
- [x] Performanse otvaranja 6 stranica (prosek)
- [x] Podaci o kompaniji u test-report.txt

Dodatni (`DodatniTestovi`):
- [x] Negativna prijava (pogresni podaci)
- [x] Pretraga proizvoda
- [x] Filtriranje po kategoriji
- [x] Filtriranje po brendu
- [x] Detalji proizvoda
- [x] Promena kolicine proizvoda u korpi
- [x] Uklanjanje proizvoda iz korpe
- [x] Contact Us forma
- [x] Subscription u footer-u
- [x] Registracija sa vec postojecim emailom
- [x] Odjava korisnika
