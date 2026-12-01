package utils;

import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Logger klasa koja upisuje izvestaj u test-report.txt (i ispisuje na konzolu).
 * Svaki test se belezi sa: nazivom, opisom i rezultatom (PROSAO / PAO).
 */
public class TestLogger {

    public static final String REPORT_FILE = "test-report.txt";
    private static final Logger LOGGER = Logger.getLogger("TestReport");

    static {
        try {
            LOGGER.setUseParentHandlers(false);
            LOGGER.setLevel(Level.ALL);

            Formatter plain = new Formatter() {
                @Override
                public String format(LogRecord record) {
                    return record.getMessage() + System.lineSeparator();
                }
            };

            // false = fajl se prepisuje pri svakom pokretanju
            FileHandler fileHandler = new FileHandler(REPORT_FILE, false);
            fileHandler.setEncoding("UTF-8");
            fileHandler.setFormatter(plain);
            LOGGER.addHandler(fileHandler);

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(plain);
            LOGGER.addHandler(consoleHandler);
        } catch (IOException e) {
            throw new RuntimeException("Ne mogu da kreiram " + REPORT_FILE, e);
        }
    }

    private TestLogger() {
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void section(String title) {
        LOGGER.info("");
        LOGGER.info("==================================================");
        LOGGER.info(title);
        LOGGER.info("==================================================");
    }

    /** Belezi rezultat jednog testa u trazenom formatu. */
    public static void result(String name, String description, boolean passed) {
        LOGGER.info("--------------------------------------------------");
        LOGGER.info("Naziv testa : " + name);
        LOGGER.info("Opis testa  : " + description);
        LOGGER.info("Rezultat    : " + (passed ? "PROSAO" : "PAO"));
    }

    public static void result(String name, String description, boolean passed, String details) {
        result(name, description, passed);
        LOGGER.info("Detalji     : " + details);
    }
}
