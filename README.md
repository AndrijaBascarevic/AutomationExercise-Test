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

## Testovi

Obavezni:
- [ ] Registracija korisnika
- [ ] Prijava korisnika
- [ ] Provera podataka na profilu (My Account)
- [ ] Dodavanje 3 artikla iz razlicitih kategorija u korpu
- [ ] Provera ukupne cene u korpi
- [ ] Performanse otvaranja 6 stranica (prosek)
- [ ] Podaci o kompaniji u test-report.txt

Dodatni (`DodatniTestovi`):
- [ ] Negativna prijava (pogresni podaci)
- [ ] Pretraga proizvoda
- [ ] Prikaz svih kategorija
- [ ] Detalji artikla
- [ ] Promena kolicine artikla u korpi
- [ ] Uklanjanje artikla iz korpe
- [ ] Izmena podataka naloga
- [ ] Odjava korisnika
- [ ] Checkout bez prijave

(Kvacice se stavljaju kad testovi prodju u punom pokretanju.)
