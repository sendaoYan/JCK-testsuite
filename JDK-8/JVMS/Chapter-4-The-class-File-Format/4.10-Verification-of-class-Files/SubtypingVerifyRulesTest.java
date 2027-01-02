/*
 * @test
 * @summary JVMS 4.10.1.2 verification type subtyping: null is assignable to
 *          class/array/Object; reference arrays are covariant; arrays are
 *          subtypes of Object/Cloneable/Serializable; primitive arrays are
 *          invariant; interfaces are treated like Object; uninitializedThis
 *          is not assignable to Object.  Positive cases execute; negative
 *          cases are rejected with VerifyError.
 * @compile SubtypingHelper.java
 * @compile SubtypingVerifyRules.jasm
 * @run main SubtypingVerifyRulesTest
 */

public class SubtypingVerifyRulesTest {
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
        expectVerifyError("IntArrToLongArr");
        expectVerifyError("IntArrToCloneableArr");
        expectVerifyError("UninitThisAsObject");

        Class<?> g = Class.forName("SubtypingGood");
        check(g.getMethod("nullStringArr").invoke(null) == null, "null as String[]");
        check(g.getMethod("nullCheckcastIntArr").invoke(null) == null, "null checkcast int[]");
        check(g.getMethod("nullObject").invoke(null) == null, "null as Object");
        check((Integer) g.getMethod("stringArrToObjectArr", String[].class)
                .invoke(null, (Object) new String[] { "a", "b" }) == 2,
                "String[] passed as Object[]");
        int[] ia = new int[] { 1, 2, 3 };
        Object s = g.getMethod("intArrAsObject", int[].class).invoke(null, ia);
        check(s instanceof String && ((String) s).startsWith("[I@"),
                "int[] used as Object receiver for toString");
        check((Integer) g.getMethod("intArrAsCloneable", int[].class)
                .invoke(null, ia) == 1, "int[] assignable to Cloneable");
        check((Integer) g.getMethod("intArrAsSerializable", int[].class)
                .invoke(null, ia) == 1, "int[] assignable to Serializable");
        check((Integer) g.getMethod("implAsIface", SubtypingHelper.Impl.class)
                .invoke(null, new SubtypingHelper.Impl()) == 5,
                "class instance assignable to interface local");
        check(g.getMethod("intArrAsObjectLocal", int[].class).invoke(null, ia) == ia,
                "int[] stored in local and returned as Object");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
