package utils;

/**
 * Podaci koriscenji pri registraciji. Email je jedinstven pri svakom pokretanju
 * (Automation Exercise ne dozvoljava dva naloga sa istim emailom).
 */
public class TestData {

    public static final String TITLE = "Mr.";
    public static final String FIRST_NAME = "Andrija";
    public static final String LAST_NAME = "Bascarevic";
    public static final String NAME = FIRST_NAME + " " + LAST_NAME;
    public static final String EMAIL = "andrija.test." + System.currentTimeMillis() + "@example.com";
    public static final String PASSWORD = "Test1234!";

    public static final String BIRTH_DAY = "15";
    public static final String BIRTH_MONTH = "May";
    public static final String BIRTH_YEAR = "1999";

    public static final String COMPANY = "Testiranje softvera";
    public static final String ADDRESS1 = "Bulevar Kralja Aleksandra 73";
    public static final String ADDRESS2 = "Sprat 2";
    public static final String COUNTRY = "United States";
    public static final String STATE = "California";
    public static final String CITY = "Los Angeles";
    public static final String ZIPCODE = "90001";
    public static final String MOBILE = "0641234567";

    private TestData() {
    }
}
