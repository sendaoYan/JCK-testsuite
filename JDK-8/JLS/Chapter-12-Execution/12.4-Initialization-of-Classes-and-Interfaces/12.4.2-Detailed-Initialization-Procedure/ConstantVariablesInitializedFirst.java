/*
 * @test
 * @summary JLS 12.4.2 (Java SE 8, step 6): during initialization of a class, its static
 *          fields that are constant variables are initialized first, so a static
 *          constant variable must never appear to have its default initial value even
 *          when read reflectively by an earlier initializer.
 * @run main ConstantVariablesInitializedFirst
 */

public class ConstantVariablesInitializedFirst {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final int X = 42;
    static final String S = "hi";
    static final long L = 0x1122334455667788L;

    static int observedX;
    static String observedS;
    static long observedL;

    static {
        try {
            observedX = ConstantVariablesInitializedFirst.class
                    .getDeclaredField("X").getInt(null);
            observedS = (String) ConstantVariablesInitializedFirst.class
                    .getDeclaredField("S").get(null);
            observedL = ConstantVariablesInitializedFirst.class
                    .getDeclaredField("L").getLong(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    public static void main(String[] args) throws Exception {
        check(observedX == 42, "X appears initialized to 42 during clinit: " + observedX);
        check("hi".equals(observedS), "S appears initialized to hi during clinit: " + observedS);
        check(observedL == 0x1122334455667788L,
                "L appears initialized to V during clinit: " + observedL);
        System.out.println("PASS (" + passed + " assertions)");
    }
}
