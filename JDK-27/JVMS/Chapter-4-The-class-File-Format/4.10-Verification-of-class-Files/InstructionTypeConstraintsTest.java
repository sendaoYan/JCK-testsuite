/*
 * @test
 * @summary JVMS 4.10.1.9: checkcast/instanceof require a reference operand and
 *          putfield/putstatic require a value matching the field descriptor;
 *          the valid counterparts verify and execute.
 * @compile InstructionTypeConstraints.jasm
 * @run main InstructionTypeConstraintsTest
 */

public class InstructionTypeConstraintsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String cls) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage() != null && e.getMessage().contains("Bad type on operand stack"),
                    cls + " message, got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("BadCheckcast");
        expectVerify("BadInstanceof");
        expectVerify("BadPutfield");
        expectVerify("BadPutstatic");

        Class<?> c = Class.forName("GoodTypes");
        check(c.getMethod("cast", Object.class).invoke(null, "abc").equals(3),
                "checkcast then invokevirtual returns 3");
        check(c.getMethod("inst", Object.class).invoke(null, "abc").equals(1),
                "instanceof String is 1");
        check(c.getMethod("inst", Object.class).invoke(null, 1).equals(0),
                "instanceof String on Integer is 0");
        Object g = c.getConstructor().newInstance();
        c.getMethod("set", long.class).invoke(g, 42L);
        check(c.getField("f").getLong(g) == 42L, "putfield stores the long value");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
