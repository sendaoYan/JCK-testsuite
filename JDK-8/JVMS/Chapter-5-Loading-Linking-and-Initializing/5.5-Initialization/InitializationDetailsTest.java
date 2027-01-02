/*
 * @test
 * @summary JVMS 5.5 initialization procedure details: a <clinit> throwing an
 *          Error propagates that Error unchanged (no ExceptionInInitializerError);
 *          a superclass <clinit> throwing a RuntimeException makes the
 *          subclass initialization throw ExceptionInInitializerError and marks
 *          the subclass erroneous (later use -> NoClassDefFoundError);
 *          ConstantValue final static fields are set in step 6 before <clinit>;
 *          first invocation of MethodHandle kinds 2/4/6/8 initializes the
 *          target class; and initialization runs superclass then
 *          superinterfaces (recursive superinterface order) before the class.
 * @compile InitSeen.java
 * @compile ../../Chapter-4-The-class-File-Format/4.10-Verification-of-class-Files/ClassFileBuilder.java
 * @run main InitializationDetailsTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class InitializationDetailsTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(InitializationDetailsTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static class FailingAssertion {
        static { if (true) throw new AssertionError("assert-boom"); }
    }
    static class MyError extends Error {
        MyError(String m) { super(m); }
    }
    static class FailingCustomError {
        static { if (true) throw new MyError("custom-boom"); }
    }
    static class BadSuper {
        static { if (true) throw new RuntimeException("super-boom"); }
    }
    static class SubOfBad extends BadSuper {
        static int x = 1;
    }

    static class Flags { static boolean k2, k4, k6, k8; }
    static class Kind2 {
        static int f = 7;
        static { Flags.k2 = true; }
    }
    static class Kind4 {
        static int f;
        static { Flags.k4 = true; }
    }
    static class Kind6 {
        static { Flags.k6 = true; }
        static int m() { return 9; }
    }
    static class Kind8 {
        int v;
        Kind8() { v = 3; }
        static { Flags.k8 = true; }
    }

    static class OrderLog {
        static final StringBuilder sb = new StringBuilder();
        static boolean add(String s) { sb.append(s).append(','); return true; }
    }
    static class OrderSuper {
        static boolean x = OrderLog.add("Super");
    }
    interface OrderA0 {
        boolean F = OrderLog.add("A0");
        default void a0() { }
    }
    interface OrderA extends OrderA0 {
        boolean F = OrderLog.add("A");
        default void a() { }
    }
    interface OrderB {
        boolean F = OrderLog.add("B");
        default void b() { }
    }
    static class OrderC extends OrderSuper implements OrderA, OrderB {
        static boolean x = OrderLog.add("C");
    }

    static byte[] buildConstValueClinitFail() {
        ClassFileBuilder b = new ClassFileBuilder("ConstValueClinitFail");
        int cv = b.integer(42);
        int fieldC = b.fieldref("ConstValueClinitFail", "C", "I");
        int seenRef = b.fieldref("InitSeen", "seen", "I");
        int reClass = b.cls("java/lang/RuntimeException");
        int reInit = b.methodref("java/lang/RuntimeException", "<init>", "()V");
        b.addField(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC
                | ClassFileBuilder.ACC_FINAL, "C", "I").constantValue(cv);
        b.addMethod(ClassFileBuilder.ACC_STATIC, "<clinit>", "()V")
         .codeBytes(2, 0, new byte[] {
             (byte) 0xb2, (byte) (fieldC >> 8), (byte) fieldC,      // getstatic C
             (byte) 0xb3, (byte) (seenRef >> 8), (byte) seenRef,    // putstatic InitSeen.seen
             (byte) 0xbb, (byte) (reClass >> 8), (byte) reClass,    // new RuntimeException
             0x59,                                                  // dup
             (byte) 0xb7, (byte) (reInit >> 8), (byte) reInit,      // invokespecial
             (byte) 0xbf                                           // athrow
         });
        return b.build();
    }

    public static void main(String[] args) throws Throwable {
        // 1. Error thrown by clinit propagates unchanged.
        try {
            new FailingAssertion();
            throw new AssertionError("AssertionError clinit did not fail");
        } catch (AssertionError e) {
            check("assert-boom".equals(e.getMessage()),
                    "clinit AssertionError propagates unchanged, got " + e);
        }
        try {
            new FailingCustomError();
            throw new AssertionError("custom Error clinit did not fail");
        } catch (MyError e) {
            check("custom-boom".equals(e.getMessage()),
                    "clinit custom Error propagates unchanged, got " + e);
        }

        // 2. Superclass clinit RuntimeException -> subclass EIIE then NCDFE.
        try {
            new SubOfBad();
            throw new AssertionError("SubOfBad did not fail");
        } catch (ExceptionInInitializerError e) {
            check(e.getCause() instanceof RuntimeException,
                    "subclass initialization throws EIIE with RuntimeException cause, got " + e.getCause());
        }
        try {
            new SubOfBad();
            throw new AssertionError("second SubOfBad did not fail");
        } catch (NoClassDefFoundError e) {
            passed++;
        }
        try {
            new BadSuper();
            throw new AssertionError("second BadSuper did not fail");
        } catch (NoClassDefFoundError e) {
            passed++;
        }

        // 3. ConstantValue set before <clinit>.
        Class<?> cv = new DefLoader().def("ConstValueClinitFail", buildConstValueClinitFail());
        try {
            Class.forName("ConstValueClinitFail", true, cv.getClassLoader());
            throw new AssertionError("ConstValueClinitFail did not fail");
        } catch (ExceptionInInitializerError e) {
            check(InitSeen.seen == 42,
                    "ConstantValue field C was initialized before <clinit>, seen=" + InitSeen.seen);
        }

        // 4. MethodHandle kinds 2/4/6/8 initialize target on first invocation.
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle g = lookup.findStaticGetter(Kind2.class, "f", int.class);
        check(!Flags.k2, "findStaticGetter does not initialize class");
        check((int) g.invokeExact() == 7, "kind 2 handle returns static field value");
        check(Flags.k2, "invoking kind 2 handle initialized the class");

        MethodHandle s = lookup.findStaticSetter(Kind4.class, "f", int.class);
        check(!Flags.k4, "findStaticSetter does not initialize class");
        s.invokeExact(5);
        check(Flags.k4 && Kind4.f == 5, "invoking kind 4 handle initialized the class");

        MethodHandle m = lookup.findStatic(Kind6.class, "m", MethodType.methodType(int.class));
        check(!Flags.k6, "findStatic does not initialize class");
        check((int) m.invokeExact() == 9, "kind 6 handle invokes static method");
        check(Flags.k6, "invoking kind 6 handle initialized the class");

        MethodHandle ctor = lookup.findConstructor(Kind8.class, MethodType.methodType(void.class));
        check(!Flags.k8, "findConstructor does not initialize class");
        Object inst = ctor.invoke();
        check(Flags.k8 && ((Kind8) inst).v == 3, "invoking kind 8 handle initialized the class");

        // 5. Superclass and superinterface initialization order.
        new OrderC();
        check("Super,A0,A,B,C,".equals(OrderLog.sb.toString()),
                "initialization order Super then recursive superinterfaces then class, got "
                + OrderLog.sb);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
