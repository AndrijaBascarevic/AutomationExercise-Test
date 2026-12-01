package utils;

/**
 * Podaci koriscenji pri registraciji. Email je jedinstven pri svakom pokretanju
 * (nopCommerce ne dozvoljava dva naloga sa istim emailom).
 */
public class TestData {

    public static final String FIRST_NAME = "Andrija";
    public static final String LAST_NAME = "Bascarevic";
    public static final String BIRTH_DAY = "15";
    public static final String BIRTH_MONTH = "May";
    public static final String BIRTH_YEAR = "1999";
    public static final String COMPANY = "Testiranje softvera";
    public static final String PASSWORD = "Test1234!";
    public static final String EMAIL = "andrija.test." + System.currentTimeMillis() + "@example.com";

    private TestData() {
    }
}
