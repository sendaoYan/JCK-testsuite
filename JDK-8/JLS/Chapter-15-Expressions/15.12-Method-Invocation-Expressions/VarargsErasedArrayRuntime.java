/*
 * @test
 * @summary JLS 15.12.4.2 (Java SE 8): a variable arity invocation is
 *          evaluated as if the trailing arguments formed new |T[]|{...},
 *          where |T[]| is the erasure of the array type of the final
 *          parameter after substitution.  At a call site with T inferred to
 *          a reifiable type the created array has that type (String[]); when
 *          T is a type variable in an enclosing generic method its erasure is
 *          Object[] (or the erasure of its bound, e.g. List[]).
 * @run main VarargsErasedArrayRuntime
 */

import java.util.Collections;
import java.util.List;

public class VarargsErasedArrayRuntime {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @SafeVarargs
    static <T> Object arrayOf(T... xs) { return xs; }

    @SafeVarargs
    static <T extends List<String>> Object boundArrayOf(T... xs) { return xs; }

    @SuppressWarnings({"unchecked", "varargs"})
    static <T> Object viaTypeVar(T t) { return arrayOf(t); }

    @SuppressWarnings({"unchecked", "varargs"})
    static <T extends List<String>> Object viaBound(T t) { return boundArrayOf(t); }

    public static void main(String[] args) {
        Object a = arrayOf("a", "b");   // T inferred as String -> new String[]{...}
        check(a.getClass() == String[].class, "inferred T=String creates String[], got " + a.getClass());
        check(((Object[]) a).length == 2, "array holds the varargs");

        Object empty = arrayOf();       // T inferred as Object -> new Object[0]
        check(empty.getClass() == Object[].class, "no-arg invocation creates Object[], got " + empty.getClass());

        Object explicit = VarargsErasedArrayRuntime.<String>arrayOf("x");
        check(explicit.getClass() == String[].class, "explicit type argument String creates String[], got " + explicit.getClass());

        Object fromTypeVar = viaTypeVar("x");   // T is a type variable: |T[]| = Object[]
        check(fromTypeVar.getClass() == Object[].class,
                "type variable T erases to Object[], got " + fromTypeVar.getClass());
        check(((Object[]) fromTypeVar).length == 1 && "x".equals(((Object[]) fromTypeVar)[0]),
                "erased Object[] carries the argument");

        Object bound = boundArrayOf();
        check(bound.getClass() == List[].class, "T extends List erases to List[], got " + bound.getClass());
        Object fromBound = viaBound(Collections.singletonList("x"));
        check(fromBound.getClass() == List[].class && ((Object[]) fromBound).length == 1,
                "bounded type variable varargs array and length");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
