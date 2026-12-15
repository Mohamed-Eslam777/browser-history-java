package browserhistory;

public class Check {
    private static int passed = 0;
    private static int failed = 0;

    public static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    public static void checkInt(String name, int expected, int actual) {
        check(name + " (expected " + expected + ", got " + actual + ")", expected == actual);
    }

    public static void checkText(String name, String expected, String actual) {
        String shownExpected = expected.replace("\n", "\\n");
        String shownActual = actual.replace("\n", "\\n");
        check(name + " (expected \"" + shownExpected + "\", got \"" + shownActual + "\")", expected.equals(actual));
    }

    public static void finish() {
        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
