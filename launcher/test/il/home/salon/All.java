package il.home.salon;

import java.util.Objects;

/** The whole test run: each check counts, a failure prints and the exit code says so. */
final class All {
    private static int passed, failed;
    private static String group = "";

    private All() {}

    static void ok(String what, boolean good) {
        if (good) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL " + group + ": " + what);
        }
    }

    static void eq(String what, Object want, Object got) {
        ok(what + ": wanted " + want + ", got " + got, Objects.equals(want, got));
    }

    static void near(String what, double want, double got, double slack) {
        ok(what + ": wanted " + want + ", got " + got, Math.abs(want - got) <= slack);
    }

    private static void run(String name, Runnable tests) {
        group = name;
        int before = passed, bad = failed;
        try {
            tests.run();
        } catch (RuntimeException e) {
            failed++;
            System.out.println("FAIL " + name + " stopped early");
            e.printStackTrace(System.out);
        }
        System.out.println(name + ": " + (passed - before) + " passed, " + (failed - bad) + " failed");
    }

    public static void main(String[] args) {
        run("Words", WordsTest::run);
        run("Rules", RulesTest::run);
        run("World", WorldTest::run);
        run("Yard", YardTest::run);
        run("Pets", PetsTest::run);
        run("Light", LightTest::run);
        run("Weather", WeatherTest::run);
        run("RowStore", RowStoreTest::run);
        run("Ports", PortsTest::run);
        run("Tour", TourTest::run);
        run("Sheet", SheetTest::run);
        run("Shelf", ShelfTest::run);
        run("Web", WebTest::run);
        run("Ui", UiTest::run);
        run("Guard", GuardTest::run);
        System.out.println("total: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
