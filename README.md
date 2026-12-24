# JPetStore - Selenium testovi

Seminarski rad iz predmeta Testiranje softvera.

Automatsko testiranje web aplikacije online prodavnice **JPetStore** (https://petstore.octoperf.com) - prodavnica kucnih ljubimaca (Fish, Dogs, Cats, Reptiles, Birds) - upotrebom **Selenium WebDriver**-a, **Jave**, **Maven**-a i **TestNG**-a.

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

Napomena: testovi "Izmena podataka naloga" i "Odjava korisnika" koriste nalog napravljen u `ObaveznaTestovi`, pa se pokrecu preko `testng.xml`.

## Testovi

Obavezni:
- [x] Registracija korisnika
- [x] Prijava korisnika
- [x] Provera podataka na profilu (My Account)
- [x] Dodavanje 3 artikla iz razlicitih kategorija u korpu
- [x] Provera ukupne cene u korpi
- [x] Performanse otvaranja 6 stranica (prosek)
- [x] Podaci o kompaniji u test-report.txt

Dodatni (`DodatniTestovi`):
- [x] Negativna prijava (pogresni podaci)
- [x] Pretraga proizvoda
- [x] Prikaz svih kategorija
- [x] Detalji artikla
- [x] Promena kolicine artikla u korpi
- [x] Uklanjanje artikla iz korpe
- [x] Izmena podataka naloga
- [x] Odjava korisnika
- [x] Checkout bez prijave

Ukupno 16 testova, svi prolaze.
