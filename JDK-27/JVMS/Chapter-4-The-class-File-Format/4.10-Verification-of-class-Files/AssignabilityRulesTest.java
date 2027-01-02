/*
 * @test
 * @summary JVMS 4.10.1.2: array covariance requires assignable component
 *          types, arrays widen to Object/Cloneable/Serializable, a class
 *          widens to its superinterfaces, and unrelated class/interface types
 *          are not assignable.
 * @compile AssignabilityRules.jasm
 * @run main AssignabilityRulesTest
 */

public class AssignabilityRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void expectVerify(String cls) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage() != null && e.getMessage().contains("Bad return type"),
                    cls + " message, got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        expectVerify("BadArrayElem");
        expectVerify("BadArrayToClass");
        expectVerify("BadListToString");
        expectVerify("BadClassToString");

        Class<?> c = Class.forName("GoodAssign");
        int[] ia = new int[0];
        check(c.getMethod("arrObj", int[].class).invoke(null, (Object) ia) == ia, "int[] widens to Object");
        check(c.getMethod("arrClone", int[].class).invoke(null, (Object) ia) == ia, "int[] widens to Cloneable");
        check(c.getMethod("arrSer", int[].class).invoke(null, (Object) ia) == ia, "int[] widens to Serializable");
        String[] sa = new String[0];
        check(c.getMethod("cov", String[].class).invoke(null, (Object) sa) == sa, "String[] widens to Object[]");
        check(c.getMethod("toIface", String.class).invoke(null, "x").equals("x"),
                "String widens to CharSequence");
        java.util.List<String> l = java.util.List.of();
        check(c.getMethod("listToColl", java.util.List.class).invoke(null, l) == l,
                "List widens to Collection");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
