/*
 * @test
 * @summary JLS 13.4.9 (Java SE 8): static constant variables must never appear to have
 *          the default initial value for their type; they appear to be initialized
 *          first during class initialization, even when read reflectively by an
 *          earlier initializer.
 * @run main ConstantVariableNeverDefault
 */

public class ConstantVariableNeverDefault {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }


    static final int X = 42;
    static final String S = "hi";

    static int observedX;
    static String observedS;

    static {
        try {
            observedX = ConstantVariableNeverDefault.class
                    .getDeclaredField("X").getInt(null);
            observedS = (String) ConstantVariableNeverDefault.class
                    .getDeclaredField("S").get(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    public static void main(String[] args) throws Exception {
        check(observedX == 42, "constant variable X reads as 42 during clinit: " + observedX);
        check("hi".equals(observedS), "constant variable S reads as hi during clinit: " + observedS);
        check(observedX != 0 && observedS != null,
                "default initial values of constant variables were never observed");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
