package utils;

/**
 * Pomocna klasa: izvrsava telo testa i automatski belezi rezultat
 * (naziv, opis, PROSAO/PAO) u test-report.txt preko TestLogger-a.
 */
public class TestExecutor {

    @FunctionalInterface
    public interface TestBody {
        void run() throws Exception;
    }

    private TestExecutor() {
    }

    public static void run(String name, String description, TestBody body) {
        try {
            body.run();
            TestLogger.result(name, description, true);
        } catch (Throwable t) {
            String msg = String.valueOf(t.getMessage()).split("\n")[0];
            TestLogger.result(name, description, false, msg);
            if (t instanceof RuntimeException) {
                throw (RuntimeException) t;
            }
            if (t instanceof Error) {
                throw (Error) t;
            }
            throw new RuntimeException(t);
        }
    }
}
