/*
 * @test
 * @summary JLS 13.1 and 12.4.2: a constant variable must always appear to have been
 *          initialized; its default initial value (if different from V) must
 *          never be observed. Reading the fields reflectively during the
 *          class's own static initialization must observe V, not the default.
 * @run main ConstantVariableAppearsInitialized
 */

public class ConstantVariableAppearsInitialized {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        check(observedX == 42, "X appears initialized to 42 during clinit: " + observedX);
        check("hi".equals(observedS), "S appears initialized to hi during clinit: " + observedS);
        check(observedL == 0x1122334455667788L,
                "L appears initialized to V during clinit: " + observedL);
        check(observedZ == 0, "Z appears initialized to 0 during clinit: " + observedZ);
        check(ConstantVariableAppearsInitialized.class.getDeclaredField("X").getInt(null) == 42,
                "X reads as 42 after clinit");
        System.out.println("PASS (" + passed + " assertions)");
    }

    static final int X = 42;
    static final String S = "hi";
    static final long L = 0x1122334455667788L;
    static final int Z = 0;

    static int observedX;
    static String observedS;
    static long observedL;
    static int observedZ;

    static {
        try {
            observedX = ConstantVariableAppearsInitialized.class.getDeclaredField("X").getInt(null);
            observedS = (String) ConstantVariableAppearsInitialized.class.getDeclaredField("S").get(null);
            observedL = ConstantVariableAppearsInitialized.class.getDeclaredField("L").getLong(null);
            observedZ = ConstantVariableAppearsInitialized.class.getDeclaredField("Z").getInt(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
