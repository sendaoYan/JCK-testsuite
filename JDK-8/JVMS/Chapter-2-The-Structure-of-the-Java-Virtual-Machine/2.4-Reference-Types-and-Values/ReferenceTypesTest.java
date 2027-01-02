/*
 * @test
 * @summary JVMS 2.4 (Java SE 8): there are three kinds of reference types --
 *          class, array and interface types.  An array type has a component
 *          type which may itself be an array type, and following component
 *          types eventually reaches a non-array element type.  The special
 *          null reference may be cast to any type, and the default value of a
 *          reference type is null.
 * @run main ReferenceTypesTest
 */

public class ReferenceTypesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Object nullRef() { return null; }

    static class Holder {
        String s;
        Runnable r;
        int[] a;
        static String staticS;
        static Runnable staticR;
    }

    public static void main(String[] args) {
        // Class type, interface type and array type are the three kinds.
        check(!String.class.isArray() && !String.class.isInterface()
                && !String.class.isPrimitive(),
                "String is a class type (not array, interface or primitive)");
        check(Runnable.class.isInterface() && !Runnable.class.isArray()
                && !Runnable.class.isPrimitive(),
                "Runnable is an interface type");
        check(int[].class.isArray() && !int[].class.isInterface()
                && !int[].class.isPrimitive(),
                "int[] is an array type");

        // Component type chain reaches the element type.
        check(int[].class.getComponentType() == int.class,
                "int[].class component type is int.class");
        check(int[][][].class.getComponentType() == int[][].class
                && int[][].class.getComponentType() == int[].class
                && int[].class.getComponentType() == int.class,
                "int[][][] component chain is int[][], int[], int");
        check(String[].class.getComponentType() == String.class,
                "String[] element type is the class String");
        check(Runnable[].class.getComponentType() == Runnable.class,
                "Runnable[] element type is the interface Runnable");
        check(Object[].class.getComponentType() == Object.class,
                "Object[] element type is Object");

        // The null reference has no run-time type and can be cast to any type.
        Object n = nullRef();
        String cs = (String) n;
        int[][] ia = (int[][]) n;
        Runnable r = (Runnable) n;
        check(cs == null && ia == null && r == null,
                "null reference cast to class, array and interface types stays null");
        check((Object) null == null && (Cloneable) null == null,
                "null literal cast to Object and interface is null");

        // Default value of a reference type is null (fields, statics, array
        // components, including arrays of arrays).
        Holder h = new Holder();
        check(h.s == null && h.r == null && h.a == null,
                "instance reference fields default to null");
        check(Holder.staticS == null && Holder.staticR == null,
                "static reference fields default to null");
        String[] sa = new String[2];
        int[][] aa = new int[2][];
        check(sa[0] == null && sa[1] == null && aa[0] == null && aa[1] == null,
                "reference array components default to null");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
