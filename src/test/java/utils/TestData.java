package utils;

/**
 * Podaci koriscenji pri registraciji. Korisnicko ime je jedinstveno pri svakom
 * pokretanju (JPetStore ne dozvoljava dva naloga sa istim User ID-jem).
 */
public class TestData {

    public static final String USERNAME = "andrija" + (System.currentTimeMillis() % 100000000L);
    public static final String PASSWORD = "Test1234";

    public static final String FIRST_NAME = "Andrija";
    public static final String LAST_NAME = "Bascarevic";
    public static final String EMAIL = USERNAME + "@example.com";
    public static final String PHONE = "0641234567";
    public static final String ADDRESS1 = "Bulevar Kralja Aleksandra 73";
    public static final String ADDRESS2 = "Sprat 2";
    public static final String CITY = "Beograd";
    public static final String STATE = "Srbija";
    public static final String ZIP = "11000";
    public static final String COUNTRY = "Serbia";

    public static final String LANGUAGE = "english";
    public static final String FAVOURITE_CATEGORY = "DOGS";

    private TestData() {
    }
}
