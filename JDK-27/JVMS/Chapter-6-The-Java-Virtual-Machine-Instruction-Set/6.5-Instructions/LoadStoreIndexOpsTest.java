/*
 * @test
 * @summary JVMS 6.5: explicit-index load/store forms operate on locals 4-10;
 *          long/double at index 5 occupy slots 5 and 6 without touching
 *          neighbours at 4 and 7; indexes >= max_locals are rejected with
 *          VerifyError.
 * @compile LoadStoreIndexOps.jasm
 * @run main LoadStoreIndexOpsTest
 */

public class LoadStoreIndexOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) throws Exception {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            check(true, name + ": VerifyError");
        }
    }

    public static void main(String[] args) throws Exception {
        check(LoadStoreIndexOps.intRoundTrip(42) == 42088, "explicit int store/load at index 4, neighbour intact");
        long lv = 1234567890123L;
        check(LoadStoreIndexOps.longRoundTrip(lv) == lv * 1000L + 77L,
              "explicit long store/load at index 5 occupies 5,6, neighbours intact");
        check(LoadStoreIndexOps.floatRoundTrip(1.5f) == 1577.0f,
              "explicit float store/load at index 6, neighbour intact");
        check(LoadStoreIndexOps.doubleRoundTrip(1.5) == 1577.0,
              "explicit double store/load at index 5 occupies 5,6, neighbours intact");
        Object o = new Object();
        check(LoadStoreIndexOps.refRoundTrip(o) == o, "explicit astore/aload at index 8");
        check(LoadStoreIndexOps.refNeighborOk(o) == 1, "explicit astore at 8 leaves index 7 intact");
        check(LoadStoreIndexOps.highIndex(123) == 123, "explicit int store/load at index 10");
        check(LoadStoreIndexOps.highLong(99L) == 99L, "explicit long store/load at index 10");

        expectVerifyError("IloadOutOfRange");
        expectVerifyError("LstoreOutOfRange");
        expectVerifyError("AstoreOutOfRange");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
