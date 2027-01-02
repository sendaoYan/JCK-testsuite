/*
 * @test
 * @summary JLS 4.6: the erasure of a nested type T.C is |T|.C, of a
 *          parameterized type G<T...> is |G|, of an array type T[] is |T|[],
 *          and the erasure of a generic method signature has no type
 *          parameters; verified via reflection and class file descriptors.
 * @run main ErasureNestedAndMethodSignature
 */

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class ErasureHolder<T> {
    class C {}

    Map.Entry<String, Integer> m(List<String>[] a, ArrayList<String> b) { return null; }

    C nested(C c) { return c; }

    <U extends Number> U generic(U u) { return u; }
}

public class ErasureNestedAndMethodSignature {
    public static void main(String[] args) throws Exception {
        Method m = ErasureHolder.class.getDeclaredMethod("m", List[].class, ArrayList.class);
        if (m.getReturnType() != Map.Entry.class) {
            throw new AssertionError("erasure of Map.Entry<String,Integer>");
        }
        Class<?>[] params = m.getParameterTypes();
        if (params.length != 2 || params[0] != List[].class || params[1] != ArrayList.class) {
            throw new AssertionError("erasure of List<String>[] and ArrayList<String>");
        }

        Method nested = ErasureHolder.class.getDeclaredMethod("nested", ErasureHolder.C.class);
        if (nested.getReturnType() != ErasureHolder.C.class
                || nested.getParameterTypes()[0] != ErasureHolder.C.class) {
            throw new AssertionError("erasure of nested type T.C must be |T|.C");
        }

        Method generic = ErasureHolder.class.getDeclaredMethod("generic", Number.class);
        if (generic.getReturnType() != Number.class
                || generic.getParameterTypes()[0] != Number.class) {
            throw new AssertionError("erasure of generic method type variable");
        }

        // The erased method signature (class file descriptor) has no type
        // parameters; the descriptors are those of the erased signatures.
        byte[] bytes;
        try (var in = ErasureHolder.class.getResourceAsStream("ErasureHolder.class")) {
            if (in == null) throw new AssertionError("ErasureHolder.class not found");
            bytes = in.readAllBytes();
        }
        String content = new String(bytes, StandardCharsets.ISO_8859_1);
        if (!content.contains("([Ljava/util/List;Ljava/util/ArrayList;)Ljava/util/Map$Entry;")) {
            throw new AssertionError("erased descriptor of m not found");
        }
        if (!content.contains("(Ljava/lang/Number;)Ljava/lang/Number;")) {
            throw new AssertionError("erased descriptor of generic not found");
        }
        if (!content.contains("(LErasureHolder$C;)LErasureHolder$C;")) {
            throw new AssertionError("erased descriptor of nested not found");
        }
        System.out.println("PASS");
    }
}
