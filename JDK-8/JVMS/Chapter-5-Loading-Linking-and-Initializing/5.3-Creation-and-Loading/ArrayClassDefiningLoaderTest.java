/*
 * @test
 * @summary JVMS 5.3.3: an array class with a reference component type is
 *          marked as defined by the defining class loader of its component
 *          type, and is recorded as initiated by the loader that requested it.
 *          Loading "[LP;" through the loader that defined P yields an array
 *          class whose getClassLoader() is that loader and whose component
 *          type is P; loading the same descriptor through a child loader that
 *          delegates P to the same defining loader returns the same array
 *          Class; a second independent loader defining its own P gets a
 *          distinct array class bound to that loader.
 * @compile P.java
 * @run main ArrayClassDefiningLoaderTest
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ArrayClassDefiningLoaderTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static byte[] read(String name) throws Exception {
        InputStream in = ArrayClassDefiningLoaderTest.class.getResourceAsStream(name);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static class DefLoader extends ClassLoader {
        DefLoader(ClassLoader parent) { super(parent); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    public static void main(String[] args) throws Exception {
        byte[] pBytes = read("P.class");

        DefLoader l1 = new DefLoader(null);
        Class<?> p1 = l1.def("P", pBytes);
        check(p1.getClassLoader() == l1, "P is defined by l1");

        Class<?> arr1 = Class.forName("[LP;", false, l1);
        check(arr1.getClassLoader() == l1, "array class loader is component's defining loader");
        check(arr1.getComponentType() == p1, "array component type is P");

        // Child loader delegates P to l1, so the component type is the same P
        // and the array class is defined by l1 as well.
        DefLoader l2 = new DefLoader(l1);
        Class<?> arr2 = Class.forName("[LP;", false, l2);
        check(arr2 == arr1, "second loader delegating to the same P gets the same array class");
        check(arr2.getClassLoader() == l1, "array class loader remains l1");

        // Independent loader defining its own P gets a distinct array class.
        DefLoader l3 = new DefLoader(null);
        Class<?> p3 = l3.def("P", pBytes);
        Class<?> arr3 = Class.forName("[LP;", false, l3);
        check(arr3 != arr1, "different defining loader for P yields a distinct array class");
        check(arr3.getClassLoader() == l3 && arr3.getComponentType() == p3,
                "array class bound to the second loader and its P");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
