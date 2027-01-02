/*
 * @test
 * @summary JLS 4.6: type erasure maps parameterized types to their raw type,
 *          arrays to the erasure of the component, and a type variable to the
 *          erasure of its leftmost bound. The erasure of a generic method's
 *          signature has no type parameters.
 * @run main TypeErasure
 */

import java.util.List;
import java.util.Map;

class LeftmostBound<T extends Number> {
    void m(T t) {}
}

public class TypeErasure {
    // The erasure of <U extends Number> U f() is Number f().
    public static <U extends Number> U f() { return null; }

    // Erased signatures: List<String> -> List, List<String>[] -> List[],
    // Map.Entry<String,Integer> -> Map.Entry.
    public static void takesList(List<String> l) {}
    public static void takesListArray(List<String>[] la) {}
    public static Map.Entry<String, Integer> returnsEntry() { return null; }

    public static void main(String[] args) throws Exception {
        // Erasure of a type variable is the erasure of its leftmost bound.
        // <T extends Number> T erases to Number; verify via reflection.
        var m = TypeErasure.class.getMethod("f");
        if (m.getReturnType() != Number.class) {
            throw new AssertionError("erasure of <U extends Number> f() must return Number");
        }

        // The erased parameter type of <T extends Number> void m(T) is Number.
        var lm = LeftmostBound.class.getDeclaredMethod("m", Number.class);
        if (lm.getParameterTypes()[0] != Number.class) {
            throw new AssertionError("erasure of parameter T extends Number must be Number");
        }

        // Erasure of a parameterized type G<T1,...,Tn> is |G|.
        var tl = TypeErasure.class.getDeclaredMethod("takesList", List.class);
        if (tl.getParameterTypes()[0] != List.class) {
            throw new AssertionError("erasure of List<String> parameter must be List");
        }

        // Erasure of an array type T[] is |T|[].
        var tla = TypeErasure.class.getDeclaredMethod("takesListArray", List[].class);
        if (tla.getParameterTypes()[0] != List[].class) {
            throw new AssertionError("erasure of List<String>[] parameter must be List[]");
        }

        // Erasure of a nested parameterized type is the erasure of the nested
        // type: Map.Entry<String,Integer> -> Map.Entry.
        var re = TypeErasure.class.getDeclaredMethod("returnsEntry");
        if (re.getReturnType() != Map.Entry.class) {
            throw new AssertionError("erasure of Map.Entry<String,Integer> must be Map.Entry");
        }

        System.out.println("PASS");
    }
}
