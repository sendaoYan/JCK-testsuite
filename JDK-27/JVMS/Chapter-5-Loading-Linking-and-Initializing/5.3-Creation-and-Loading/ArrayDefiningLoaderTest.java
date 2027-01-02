/*
 * @test
 * @summary JVMS 5.3.3: an array class is created on demand when its component
 *          type is a reference type, and its defining loader is the defining
 *          loader of the component type -- not the loader that was asked to
 *          load the array class.  Arrays of bootstrap types (String[], int[])
 *          have the null (bootstrap) loader.
 * @run main ArrayDefiningLoaderTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ArrayDefiningLoaderTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] minimalClass(String name) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 5);
        utf8(d, name);                    // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Path dir1 = Files.createTempDirectory("arr1");
        Path dir2 = Files.createTempDirectory("arr2");
        try {
            Files.write(dir1.resolve("ArrC.class"), minimalClass("ArrC"));
            try (URLClassLoader l1 = new URLClassLoader(new URL[]{dir1.toUri().toURL()},
                         ClassLoader.getPlatformClassLoader());
                 URLClassLoader l2 = new URLClassLoader(new URL[]{dir2.toUri().toURL()}, l1)) {
                Class<?> c = Class.forName("ArrC", true, l1);
                check(c.getClassLoader() == l1, "ArrC defined by l1");

                Class<?> arr = Class.forName("[LArrC;", true, l2);
                check(arr.isArray(), "[LArrC; is an array class");
                check(arr.getComponentType() == c, "component type is l1's ArrC");
                check(arr.getClassLoader() == l1,
                        "array class loader is component's defining loader l1, got "
                                + arr.getClassLoader());
                check(arr.getClassLoader() != l2, "requesting loader l2 is not the defining loader");

                Class<?> strArr = Class.forName("[Ljava.lang.String;", true, l2);
                check(strArr.getComponentType() == String.class, "String[] component type is String");
                check(strArr.getClassLoader() == null,
                        "String[] has the bootstrap (null) loader");

                Class<?> intArr = Class.forName("[I", true, l2);
                check(intArr.getClassLoader() == null, "int[] has the bootstrap (null) loader");

                check(Class.forName("[LArrC;", false, l1) == arr,
                        "the same array class is returned regardless of initiating loader");
            }
        } finally {
            deleteRecursively(dir1);
            deleteRecursively(dir2);
        }

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
