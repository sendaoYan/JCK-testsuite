/*
 * @test
 * @summary JVMS 2.4: there are three kinds of reference types (class, array
 *          and interface types); an array type's component type chain ends at
 *          a non-array element type; the null reference initially has no
 *          run-time type and may be cast to any type; the default value of a
 *          reference type is null.
 * @run main ReferenceTypesTest
 */

import java.util.List;

public class ReferenceTypesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Holder {
        String instanceField;
        static String staticField;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        // (a) Array component/element type chain.
        check(int[][][].class.getComponentType() == int[][].class,
                "int[][][].class component type is int[][]");
        check(int[][].class.getComponentType() == int[].class,
                "int[][].class component type is int[]");
        check(int[].class.getComponentType() == int.class,
                "int[].class component type is int");
        check(int.class.getComponentType() == null,
                "non-array element type has no component type");
        check(String[][].class.getComponentType() == String[].class
                && String[].class.getComponentType() == String.class,
                "reference array component chain ends at String");

        // Three kinds of reference types are all represented by Class objects.
        check(ReferenceTypesTest.class != null && int[].class != null
                && List.class.isInterface(), "class, array and interface types exist");

        // (b) null may be cast to any type without exception.
        String s = (String) null;
        int[] ia = (int[]) null;
        List<String> list = (List<String>) null;
        check(s == null && ia == null && list == null,
                "null casts to class, array and interface types yield null");

        // (c) null instanceof any type is false.
        Object o = null;
        check(!(o instanceof String), "null instanceof String is false");
        check(!(o instanceof int[]), "null instanceof int[] is false");
        check(!(o instanceof List), "null instanceof interface is false");

        // (d) default value of reference types is null.
        Holder h = new Holder();
        check(h.instanceField == null, "instance reference field defaults to null");
        check(Holder.staticField == null, "static reference field defaults to null");
        String[] sa = new String[1];
        check(sa[0] == null, "reference array element defaults to null");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
