/*
 * @test
 * @summary JLS 4.6 (Java SE 8): the erasure of a parameterized type is its
 *          raw type, of a nested type T.C is |T|.C, of an array type T[] is
 *          |T|[], and of a type variable is the erasure of its leftmost
 *          bound; verified via reflection.
 * @run main ErasureNestedAndMethodSignature
 */

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class ErasureHolder<T> {
    class C {}
    Map.Entry<String, Integer> m(List<String>[] a, ArrayList<String> b) { return null; }
    C nested(C c) { return c; }
    <U extends Number> U generic(U u) { return u; }
}

class ErasureBound {
    <T extends List<String> & Cloneable> void bound(T t) {}
}

public class ErasureNestedAndMethodSignature {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) throws Exception {
        Method m = ErasureHolder.class.getDeclaredMethod("m", List[].class, ArrayList.class);
        check(m.getReturnType() == Map.Entry.class, "erasure of Map.Entry<String,Integer>");
        Class<?>[] params = m.getParameterTypes();
        check(params.length == 2 && params[0] == List[].class && params[1] == ArrayList.class,
                "erasure of List<String>[] and ArrayList<String>");

        Method nested = ErasureHolder.class.getDeclaredMethod("nested", ErasureHolder.C.class);
        check(nested.getReturnType() == ErasureHolder.C.class
                && nested.getParameterTypes()[0] == ErasureHolder.C.class,
                "erasure of nested type T.C is |T|.C");

        Method generic = ErasureHolder.class.getDeclaredMethod("generic", Number.class);
        check(generic.getReturnType() == Number.class
                && generic.getParameterTypes()[0] == Number.class,
                "erasure of generic method type variable");

        Method bound = ErasureBound.class.getDeclaredMethod("bound", List.class);
        check(bound.getParameterTypes()[0] == List.class,
                "erasure of T extends List<String> & Cloneable is List");

        Object arr = new List[1];
        check(arr.getClass() == List[].class, "erasure of List<String>[] is List[]");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
