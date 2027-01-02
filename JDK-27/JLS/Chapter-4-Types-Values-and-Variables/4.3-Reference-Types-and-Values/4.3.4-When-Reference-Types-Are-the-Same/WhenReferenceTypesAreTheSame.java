/*
 * @test
 * @summary JLS 4.3.4: two reference types are the same run-time type if they
 *          are both class (or both interface) types defined by the same class
 *          loader with the same binary name, or both array types whose
 *          component types are the same run-time type.
 * @run main WhenReferenceTypesAreTheSame
 */

class A {}
interface I {}

// Loaded by two distinct class loaders below to produce distinct run-time types
// with the same binary name.
class SameName {}

public class WhenReferenceTypesAreTheSame {
    static final class ByteLoader extends ClassLoader {
        Class<?> define(String name, byte[] bytes) {
            return defineClass(name, bytes, 0, bytes.length);
        }
    }

    public static void main(String[] args) throws Exception {
        // Same compile-time type, hence same run-time type.
        if (A.class != A.class) throw new AssertionError("A == A");
        if (String.class != String.class) throw new AssertionError("String == String");

        // Two references of the same type share the same run-time Class object.
        A a1 = new A();
        A a2 = new A();
        if (a1.getClass() != a2.getClass()) throw new AssertionError("same run-time class");

        // Interfaces are also reference types with a Class object.
        if (!I.class.isInterface()) throw new AssertionError("I must be an interface");

        // Array types: same component type -> same run-time type.
        int[] ia1 = new int[0];
        int[] ia2 = new int[0];
        if (ia1.getClass() != ia2.getClass()) throw new AssertionError("int[] == int[]");
        if (ia1.getClass() != int[].class) throw new AssertionError("int[] class");

        // Array types with different component types are distinct run-time types.
        String[] sa = new String[0];
        Object[] oa = new Object[0];
        if (sa.getClass() == oa.getClass()) {
            throw new AssertionError("String[] and Object[] are distinct run-time types");
        }
        if (oa.getClass() != Object[].class) throw new AssertionError("Object[] class");

        // Same binary name defined by different class loaders -> distinct
        // run-time types (JLS 4.3.4).
        byte[] bytes = WhenReferenceTypesAreTheSame.class
                .getResourceAsStream("SameName.class").readAllBytes();
        ByteLoader l1 = new ByteLoader();
        ByteLoader l2 = new ByteLoader();
        Class<?> c1 = l1.define("SameName", bytes);
        Class<?> c2 = l2.define("SameName", bytes);
        if (c1 == c2) {
            throw new AssertionError("different loaders must yield distinct run-time types");
        }
        if (!c1.getName().equals(c2.getName())) {
            throw new AssertionError("same binary name");
        }
        if (l1.loadClass("SameName") != c1) {
            throw new AssertionError("same loader yields the same run-time type");
        }

        System.out.println("PASS");
    }
}
