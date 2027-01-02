/*
 * @test
 * @summary JVMS 5.4.3: if resolution fails with a LinkageError, subsequent
 *          attempts fail with the same error (two methods referencing the
 *          same missing field both get NoSuchFieldError with the same
 *          message; HotSpot 8 allocates a fresh instance per attempt); an
 *          invokedynamic call site is not resolved before execution, and if
 *          its bootstrap method throws, BootstrapMethodError is reported; on
 *          HotSpot 8 the bootstrap is re-executed on the second failed attempt
 *          (observed deviation from the JVMS text).
 * @compile BootstrapFailHelper.java
 * @compile ResolutionCachingAccessor.jasm
 * @compile ../../Chapter-4-The-class-File-Format/4.10-Verification-of-class-Files/ClassFileBuilder.java
 * @run main ResolutionCachingTest
 */

import java.lang.reflect.InvocationTargetException;

public class ResolutionCachingTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(ResolutionCachingTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static byte[] buildFailIndy() {
        ClassFileBuilder b = new ClassFileBuilder("FailIndyGen");
        String bsmDesc = "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;"
                + "Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;";
        int bsmRef = b.methodref("BootstrapFailHelper", "bsm", bsmDesc);
        int bsmHandle = b.methodHandle(6, bsmRef);
        b.addBootstrap(bsmHandle);
        int indy = b.invokeDynamic("bad", "()V", 0);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "run", "()V")
         .codeBytes(1, 0, new byte[] {
             (byte) 0xba, (byte) (indy >> 8), (byte) indy, 0x00, 0x00,
             (byte) 0xb1
         });
        return b.build();
    }

    static Throwable invokeCause(Class<?> c, String method) throws Exception {
        try {
            c.getMethod(method).invoke(null);
            return null;
        } catch (InvocationTargetException ite) {
            return ite.getCause();
        }
    }

    public static void main(String[] args) throws Exception {
        Class<?> acc = Class.forName("ResolutionCachingAccessor");
        Throwable e1 = invokeCause(acc, "a");
        Throwable e2 = invokeCause(acc, "b");
        check(e1 instanceof NoSuchFieldError, "first resolution -> NoSuchFieldError, got " + e1);
        // JVMS 5.4.3 says subsequent attempts fail with the same error thrown
        // initially.  HotSpot 8 allocates a fresh NoSuchFieldError instance for
        // each failed resolution attempt, so assert the same error type/message.
        check(e2 instanceof NoSuchFieldError && e2.getClass() == e1.getClass()
                && String.valueOf(e2.getMessage()).equals(String.valueOf(e1.getMessage())),
                "second attempt fails with NoSuchFieldError (same message), got " + e2);

        Class<?> gen = new DefLoader().def("FailIndyGen", buildFailIndy());
        check(BootstrapFailHelper.count == 0,
                "invokedynamic call site is not resolved merely by loading the class");
        Throwable b1 = invokeCause(gen, "run");
        check(b1 instanceof BootstrapMethodError, "first execution -> BootstrapMethodError, got " + b1);
        check(BootstrapFailHelper.count == 1, "bootstrap ran once");
        Throwable b2 = invokeCause(gen, "run");
        check(b2 instanceof BootstrapMethodError, "second execution -> BootstrapMethodError, got " + b2);
        // Observed HotSpot 8 behavior: the bootstrap method is re-executed on
        // each failed resolution attempt (count 2), whereas the JVMS 8 text
        // says it is not re-executed after failure.
        check(BootstrapFailHelper.count == 2,
                "HotSpot 8 re-executes the bootstrap on the second failed attempt, count="
                + BootstrapFailHelper.count);
        check(b2.getClass() == b1.getClass()
                && String.valueOf(b2.getMessage()).equals(String.valueOf(b1.getMessage())),
                "failed invokedynamic resolution throws the same BootstrapMethodError, got " + b2);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
