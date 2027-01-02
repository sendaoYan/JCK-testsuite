/*
 * @test
 * @summary JVMS 6.5: checkcast/instanceof run-time type rules.  checkcast null
 *          passes and instanceof null is 0; String[] instanceof Object[] is 1;
 *          int[] instanceof Object/Cloneable/Serializable is 1 and instanceof
 *          long[] is 0; an Object holding String[] can be checkcast to
 *          Object[] and to CharSequence[] (recursive component rule: String is
 *          assignable to CharSequence) and instanceof CharSequence[] is 1,
 *          while checkcast Integer[] throws ClassCastException; missing and
 *          inaccessible classes throw NoClassDefFoundError/IllegalAccessError
 *          at the use site, while null operands do not resolve the type.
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
        check(TypeCheckOps.castNull() == null, "checkcast null passes unchanged");
        check(TypeCheckOps.isNull() == 0, "instanceof null pushes 0");

        int[] ia = new int[1];
        check(TypeCheckOps.intArrIsObject(ia) == 1, "int[] instanceof Object");
        check(TypeCheckOps.intArrIsCloneable(ia) == 1, "int[] instanceof Cloneable");
        check(TypeCheckOps.intArrIsSerializable(ia) == 1, "int[] instanceof Serializable");
        check(TypeCheckOps.intArrIsLongArr(ia) == 0, "int[] instanceof long[] is 0");
        check(TypeCheckOps.intArrIsObjectArr(ia) == 0, "int[] instanceof Object[] is 0");

        String[] sa = new String[1];
        check(TypeCheckOps.strArrIsObjectArr(sa) == 1, "String[] instanceof Object[]");
        check(TypeCheckOps.objIsCharSeqArr(sa) == 1, "String[] instanceof CharSequence[]");

        Object o = sa;
        check(TypeCheckOps.castObjToObjectArr(o) == sa, "Object(String[]) checkcast Object[] succeeds");
        // Per JVMS 6.5 checkcast array rule, String[] is castable to
        // CharSequence[] because String is castable to CharSequence.
        check(TypeCheckOps.castObjToCharSeqArr(o) == sa,
              "Object(String[]) checkcast CharSequence[] succeeds (recursive component rule)");

        Throwable t = caught(() -> TypeCheckOps.castObjToIntegerArr(o));
        check(t instanceof ClassCastException, "Object(String[]) checkcast Integer[] -> CCE, got " + t);

        t = caught(() -> TypeCheckOps.castIntegerArrToStrArr(new Integer[1]));
        check(t instanceof ClassCastException, "Integer[] checkcast String[] -> CCE, got " + t);

        t = caught(() -> TypeCheckOps.castMissing(new Object()));
        check(t instanceof NoClassDefFoundError, "checkcast missing class -> NoClassDefFoundError, got " + t);

        t = caught(() -> TypeCheckOps.instMissing(new Object()));
        check(t instanceof NoClassDefFoundError, "instanceof missing class -> NoClassDefFoundError, got " + t);

        check(TypeCheckOps.castMissing(null) == null, "checkcast null with missing class returns null");
        check(TypeCheckOps.instMissing(null) == 0, "instanceof null with missing class pushes 0");

        t = caught(() -> TypeCheckOps.castInaccessible(new Object()));
        check(t instanceof IllegalAccessError, "checkcast inaccessible class -> IllegalAccessError, got " + t);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
