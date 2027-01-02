/*
 * @test
 * @summary JVMS 6.5: checkcast supports null and instanceof returns 0 for
 *          null; array references are instances of Object, Cloneable and
 *          Serializable; array-to-array checks recurse on component types
 *          (String[] is Object[] and CharSequence[], int[] is not long[] or
 *          Object[]); an incompatible cast throws ClassCastException;
 *          a missing class throws NoClassDefFoundError and an inaccessible
 *          class throws IllegalAccessError when resolved at the use site,
 *          while a null operand does not resolve the class.
 * @compile TypeCheckOps.jasm
 * @run main TypeCheckOpsTest
 */

public class TypeCheckOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Throwing { void run() throws Throwable; }

    static Throwable caught(Throwing r) {
        try {
            r.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Throwable {
        check(TypeCheckOps.castNull() == null, "checkcast null returns null");
        check(TypeCheckOps.isNull() == 0, "instanceof null pushes 0");

        int[] ia = new int[1];
        check(TypeCheckOps.intArrIsObject(ia) == 1, "int[] instanceof Object");
        check(TypeCheckOps.intArrIsCloneable(ia) == 1, "int[] instanceof Cloneable");
        check(TypeCheckOps.intArrIsSerializable(ia) == 1, "int[] instanceof Serializable");
        check(TypeCheckOps.intArrIsLongArr(ia) == 0, "int[] instanceof long[] is 0");
        check(TypeCheckOps.intArrIsObjectArr(ia) == 0, "int[] instanceof Object[] is 0");

        String[] sa = new String[1];
        check(TypeCheckOps.strArrIsObjectArr(sa) == 1, "String[] instanceof Object[]");
        check(TypeCheckOps.objIsCharSeqArr(sa) == 1, "String[] instanceof CharSequence[] (recursive)");
        check(TypeCheckOps.castObjToObjectArr(sa) == sa, "String[] checkcast Object[] succeeds");
        check(TypeCheckOps.castObjToCharSeqArr(sa) == sa,
              "String[] checkcast CharSequence[] succeeds (String <: CharSequence)");

        Throwable t = caught(() -> TypeCheckOps.castObjToIntegerArr(new Object[1]));
        check(t instanceof ClassCastException, "Object[] checkcast Integer[] -> CCE, got " + t);

        t = caught(() -> TypeCheckOps.castIntegerArrToStrArr(new Integer[1]));
        check(t instanceof ClassCastException, "Integer[] checkcast String[] -> CCE, got " + t);

        t = caught(() -> TypeCheckOps.castMissing(new Object()));
        check(t instanceof NoClassDefFoundError, "checkcast missing class -> NoClassDefFoundError, got " + t);

        t = caught(() -> TypeCheckOps.instMissing(new Object()));
        check(t instanceof NoClassDefFoundError, "instanceof missing class -> NoClassDefFoundError, got " + t);

        // null operands do not resolve the referenced class.
        check(TypeCheckOps.castMissing(null) == null, "checkcast null with missing class still returns null");
        check(TypeCheckOps.instMissing(null) == 0, "instanceof null with missing class still pushes 0");

        t = caught(() -> TypeCheckOps.castInaccessible(new Object()));
        check(t instanceof IllegalAccessError, "checkcast inaccessible class -> IllegalAccessError, got " + t);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
