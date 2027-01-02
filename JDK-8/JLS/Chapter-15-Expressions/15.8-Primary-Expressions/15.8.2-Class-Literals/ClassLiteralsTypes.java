/*
 * @test
 * @summary JLS 15.8.2 (Java SE 8): the type of C.class is Class<C>; the type
 *          of p.class for a primitive type p is Class<B> where B is the boxed
 *          type; the type of void.class is Class<Void>; array class literals
 *          have the array type as their type argument.
 * @run main ClassLiteralsTypes
 */

public class ClassLiteralsTypes {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Class<String> c = String.class;
        Class<Integer> i = int.class;
        Class<Void> v = void.class;
        Class<int[]> a = int[].class;
        Class<String[]> sa = String[].class;
        Class<byte[][]> ba = byte[][].class;
        Class<Boolean> b = boolean.class;
        Class<Character> ch = char.class;

        check(c == String.class, "String.class identity");
        check(i == Integer.TYPE, "int.class is the primitive int TYPE");
        check(i != Integer.class, "int.class is distinct from Integer.class");
        check(v == Void.TYPE, "void.class is Void.TYPE");
        check(a == int[].class, "int[].class identity");
        check(a.getComponentType() == int.class, "int[].class component type");
        check(sa == String[].class, "String[].class identity");
        check(sa.getComponentType() == String.class, "String[].class component type");
        check(ba == byte[][].class && ba.getComponentType() == byte[].class, "byte[][].class identity");
        check(b == Boolean.TYPE, "boolean.class is Boolean.TYPE");
        check(ch == Character.TYPE, "char.class is Character.TYPE");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
