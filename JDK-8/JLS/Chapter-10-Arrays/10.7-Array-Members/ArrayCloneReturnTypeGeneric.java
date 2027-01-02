/*
 * @test
 * @summary JLS 10.7 (Java SE 8): the public method clone of an array type
 *          overrides Object.clone, throws no checked exceptions and has return
 *          type T[] for an array type T[]; length is a public final field.
 *          (JDK-8 Class reflection does not expose array length/clone members:
 *          int[].class.getMethod("clone") and getField("length") throw
 *          NoSuchMethodException/NoSuchFieldException. The return type and
 *          absence of checked exceptions are therefore verified by typed use
 *          and the finality of length by the companion compile-time test
 *          ArrayLengthNotAssignable in 10.3-Array-Creation.)
 * @run main ArrayCloneReturnTypeGeneric
 */

public class ArrayCloneReturnTypeGeneric {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> T[] cloneOf(T[] a) {
        return a.clone();   // compiles: return type is T[], no checked exception
    }

    public static void main(String[] args) {
        int[] ia = { 1, 2, 3 };
        int[] ib = ia.clone();   // compiles: clone returns int[]
        check(ib != ia, "clone returns a distinct array");
        check(ib.length == 3 && ib[0] == 1 && ib[2] == 3, "clone copies components");
        check(ia.length == 3, "length accessible as public field");

        String[] sa = { "a", "b" };
        String[] sb = cloneOf(sa);   // T[] return type preserved
        check(sb != sa && sb.length == 2 && "b".equals(sb[1]), "generic clone returns T[]");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
