package utils;

/**
 * Pomocna klasa: izvrsava telo testa i automatski belezi rezultat
 * (naziv, opis, PROSAO/PAO) u test-report.txt preko TestLogger-a.
 * Preko detail(...) test moze da doda dodatne redove (merenja, prikupljeni podaci)
 * koji se ispisuju u izvestaju ispod rezultata.
 */
public class TestExecutor {

    private static final String INDENT = "              ";
    private static final StringBuilder DETAILS = new StringBuilder();

    @FunctionalInterface
    public interface TestBody {
        void run() throws Exception;
    }

    private TestExecutor() {
    }

    /** Dodaje jedan red detalja trenutnom testu. */
    public static void detail(String line) {
        if (DETAILS.length() > 0) {
            DETAILS.append(System.lineSeparator()).append(INDENT);
        }
        DETAILS.append(line);
    }

    public static void run(String name, String description, TestBody body) {
        DETAILS.setLength(0);
        try {
            body.run();
            log(name, description, true, null);
        } catch (Throwable t) {
            String msg = String.valueOf(t.getMessage()).split("\n")[0];
            log(name, description, false, msg);
            if (t instanceof RuntimeException) {
                throw (RuntimeException) t;
            }
            if (t instanceof Error) {
                throw (Error) t;
            }
            throw new RuntimeException(t);
        }
    }

    private static void log(String name, String description, boolean passed, String failMessage) {
        String details = DETAILS.toString();
        if (failMessage != null) {
            String error = "Greska: " + failMessage;
            details = details.isEmpty() ? error : details + System.lineSeparator() + INDENT + error;
        }
        if (details.isEmpty()) {
            TestLogger.result(name, description, passed);
        } else {
            TestLogger.result(name, description, passed, details);
        }
    }
}
