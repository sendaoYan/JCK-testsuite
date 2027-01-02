/*
 * @test
 * @summary JVMS 4.11: the 255 parameter unit limit includes this for instance
 *          methods and counts long/double parameters as two units each.  A
 *          static method with 127 longs + 1 int (255 units) and an instance
 *          method with 254 ints (255 units including this) load; exceeding the
 *          limit throws ClassFormatError.
 * @compile ParamCountLimits.jasm
 * @run main ParamCountLimitsTest
 */

public class ParamCountLimitsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectCfe(String cls) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (ClassFormatError e) {
            check(e.getMessage() != null
                            && e.getMessage().contains("Too many arguments in method signature"),
                    cls + " message, got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        check(Class.forName("Inst254") != null, "instance method with 254 int params loads");
        check(Class.forName("StaticJ127I") != null, "static (J*127, I) loads");
        expectCfe("Inst255");
        expectCfe("StaticJ128");
        expectCfe("InstJ127I");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
