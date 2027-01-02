/*
 * @test
 * @summary JVMS 5.1: string literals share the interned String instance for
 *          the same code point sequence; array classes have names of the form
 *          '[' repeated by dimension followed by the element type name; and
 *          loadable constant pool entries can be pushed by ldc (MethodType
 *          and MethodHandle).
 * @compile RunTimeConstantPool.jasm
 * @run main RunTimeConstantPoolTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

public class RunTimeConstantPoolTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Throwable {
        // String constants for the same code point sequence are one instance.
        String built = new StringBuilder("ja").append("va").toString();
        check(built != "java", "runtime-built string is not the literal instance");
        check(built.intern() == "java", "intern() returns the literal String instance");
        check("ja" + "va" == "java", "compile-time concatenated constant is interned");

        // Array class names.
        check(int[][].class.getName().equals("[[I"),
                "int[][] name is [[I, got " + int[][].class.getName());
        check(String[].class.getName().equals("[Ljava.lang.String;"),
                "String[] name is [Ljava.lang.String;, got " + String[].class.getName());
        check(String[][].class.getName().equals("[[Ljava.lang.String;"),
                "String[][] name is [[Ljava.lang.String;, got " + String[][].class.getName());
        check(Class.forName("[[Ljava.lang.String;") == String[][].class,
                "Class.forName uses the array class name");
        check(Class.forName("[[I") == int[][].class, "Class.forName(\"[[I\")");

        // ldc of MethodType and MethodHandle.
        Class<?> c = Class.forName("RunTimeConstantPool");
        MethodType mt = (MethodType) c.getMethod("methodType").invoke(null);
        check(mt.equals(MethodType.methodType(long.class, int.class, long.class)),
                "ldc MethodType (IJ)J, got " + mt);
        MethodHandle mh = (MethodHandle) c.getMethod("methodHandle").invoke(null);
        check(mh.type().equals(MethodType.methodType(int.class, int.class, int.class)),
                "ldc MethodHandle Math.max type (II)I, got " + mh.type());
        check(((Integer) mh.invoke(3, 4)).intValue() == 4, "Math.max handle returns 4");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
