/*
 * @test
 * @summary JVMS 4.10.1.9: the verifier enforces the array element types of
 *          baload/bastore (byte[]/boolean[] only), caload/castore (char[]),
 *          saload/sastore (short[]), faload/fastore (float[]), daload/dastore
 *          (double[]), laload/lastore (long[]) and aaload/aastore (reference
 *          arrays).  Mismatched array kinds are rejected with VerifyError;
 *          accepted kinds load and execute.
 * @compile ArrayTypeVerifyRules.jasm
 * @run main ArrayTypeVerifyRulesTest
 */

public class ArrayTypeVerifyRulesTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectVerifyError(String name) {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError e) {
            passed++;
        } catch (Throwable t) {
            throw new AssertionError(name + ": expected VerifyError but got "
                    + t.getClass().getName() + ": " + t.getMessage(), t);
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerifyError("CaloadOnByteArray");
        expectVerifyError("SaloadOnCharArray");
        expectVerifyError("BaloadOnIntArray");
        expectVerifyError("BaloadOnCharArray");
        expectVerifyError("BastoreOnIntArray");
        expectVerifyError("FastoreOnIntArray");
        expectVerifyError("LastoreOnIntArray");
        expectVerifyError("AastoreOnIntArray");
        expectVerifyError("AastoreOnLongArray");

        Class<?> g = Class.forName("ArrayTypeGood");
        byte[] ba = new byte[2];
        g.getMethod("storeByte", byte[].class, int.class, int.class)
         .invoke(null, ba, 1, 0x1FF);
        check((Integer) g.getMethod("loadByte", byte[].class, int.class)
                .invoke(null, ba, 1) == -1, "baload/bastore on byte[]");

        boolean[] za = new boolean[2];
        g.getMethod("storeBool", boolean[].class, int.class, int.class)
         .invoke(null, za, 0, 1);
        check((Integer) g.getMethod("loadBool", boolean[].class, int.class)
                .invoke(null, za, 0) == 1, "baload/bastore on boolean[]");

        char[] ca = new char[2];
        g.getMethod("storeChar", char[].class, int.class, int.class)
         .invoke(null, ca, 0, 0xFFFF);
        check((Integer) g.getMethod("loadChar", char[].class, int.class)
                .invoke(null, ca, 0) == 0xFFFF, "caload/castore on char[]");

        String[] sa = new String[2];
        g.getMethod("storeRef", String[].class, int.class, String.class)
         .invoke(null, sa, 0, "ok");
        check("ok".equals(sa[0]), "aastore on String[]");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
