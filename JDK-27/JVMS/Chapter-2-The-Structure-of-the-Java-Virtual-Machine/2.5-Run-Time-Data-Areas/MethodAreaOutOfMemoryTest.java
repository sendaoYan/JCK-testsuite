/*
 * @test
 * @summary JVMS 2.5.4: if memory in the method area cannot be made available
 *          to satisfy an allocation request, the Java Virtual Machine throws
 *          an OutOfMemoryError.  With a small maximum metaspace, defining
 *          classes until the method area is exhausted throws
 *          OutOfMemoryError; the VM remains usable afterwards.  (Stack and
 *          native stack exhaustion are covered by StackOverflowTest and
 *          NativeMethodStackTest under 2.5.2/2.5.6 and depend on the
 *          implementation's choice of fixed vs. expandable stacks.)
 * @run main/othervm -XX:MaxMetaspaceSize=4m MethodAreaOutOfMemoryTest
 */

import java.lang.classfile.ClassFile;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;

public class MethodAreaOutOfMemoryTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final class GenLoader extends ClassLoader {
        GenLoader() {
            super(MethodAreaOutOfMemoryTest.class.getClassLoader());
        }

        Class<?> define(String name, byte[] b) {
            return defineClass(name, b, 0, b.length);
        }
    }

    public static void main(String[] args) throws Exception {
        GenLoader loader = new GenLoader();
        int defined = 0;
        OutOfMemoryError oom = null;
        try {
            for (;;) {
                final int idx = defined;
                String name = "GenClass" + idx;
                byte[] bytes = ClassFile.of().build(ClassDesc.of(name), cb ->
                        cb.withMethodBody("m",
                                MethodTypeDesc.of(ConstantDescs.CD_int),
                                ClassFile.ACC_PUBLIC | ClassFile.ACC_STATIC,
                                cob -> cob.bipush(idx % 120).ireturn()));
                loader.define(name, bytes);
                defined++;
            }
        } catch (OutOfMemoryError e) {
            oom = e;
        }
        // Do not build strings before reporting: string concatenation itself
        // may need to spin a class in the exhausted method area.
        System.out.print("defined classes before OutOfMemoryError: ");
        System.out.println(defined);
        check(oom != null, "OutOfMemoryError thrown when the method area is exhausted");
        check(defined > 0, "classes were defined before exhaustion");

        // The VM is still able to allocate small heap objects and arrays.
        Object o = new Object();
        int[] a = new int[16];
        check(o != null && a.length == 16, "small heap allocation succeeds after OOM");
        check(a[15] == 0, "array element readable after OOM");

        System.out.print("PASS (");
        System.out.print(passed);
        System.out.println(" assertions)");
    }
}
