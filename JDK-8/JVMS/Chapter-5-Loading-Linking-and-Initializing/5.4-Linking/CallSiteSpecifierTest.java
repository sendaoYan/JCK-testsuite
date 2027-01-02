/*
 * @test
 * @summary JVMS 5.4.3.6: resolving a call site specifier resolves the
 *          bootstrap MethodHandle, the MethodType TD, and each static argument
 *          as if by ldc; the bootstrap method receives (Lookup, String,
 *          MethodType, static args...) in order with primitives passed
 *          unboxed and Class/MethodHandle/MethodType/String references intact.
 *          A static argument or TD naming a missing class fails resolution
 *          with NoClassDefFoundError (directly or wrapped in a bootstrap error).
 * @compile BootstrapHelper.java
 * @compile ../../Chapter-4-The-class-File-Format/4.10-Verification-of-class-Files/ClassFileBuilder.java
 * @run main CallSiteSpecifierTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;

public class CallSiteSpecifierTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); else passed++; }

    static class DefLoader extends ClassLoader {
        DefLoader() { super(CallSiteSpecifierTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static final String BSM_DESC =
        "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;"
        + "Ljava/lang/Class;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;"
        + "Ljava/lang/String;IJFD)Ljava/lang/invoke/CallSite;";

    static byte[] buildGood() {
        ClassFileBuilder b = new ClassFileBuilder("CallSiteGen");
        int bsmRef = b.methodref("BootstrapHelper", "bsm", BSM_DESC);
        int bsmHandle = b.methodHandle(6, bsmRef);
        int argClass = b.cls("java/lang/String");
        int targetRef = b.methodref("BootstrapHelper", "target", "()Ljava/lang/String;");
        int argMh = b.methodHandle(6, targetRef);
        int argMt = b.methodType("()Ljava/lang/String;");
        int argStr = b.string("static-str");
        int argInt = b.integer(123);
        int argLong = b.lng(456L);
        int argFloat = b.flt(1.5f);
        int argDouble = b.dbl(2.5);
        b.addBootstrap(bsmHandle, argClass, argMh, argMt, argStr, argInt, argLong, argFloat, argDouble);
        int indy = b.invokeDynamic("call", "()Ljava/lang/String;", 0);
        b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC,
                    "run", "()Ljava/lang/String;")
         .codeBytes(1, 0, new byte[] {
             (byte) 0xba, (byte) (indy >> 8), (byte) indy, 0x00, 0x00,
             (byte) 0xb0
         });
        return b.build();
    }

    static byte[] buildBad(boolean missingTd, boolean missingArg) {
        String name = missingTd ? "BadTdGen" : "BadArgGen";
        ClassFileBuilder b = new ClassFileBuilder(name);
        if (missingArg) {
            String withClassDesc = "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;"
                    + "Ljava/lang/invoke/MethodType;Ljava/lang/Class;)Ljava/lang/invoke/CallSite;";
            int bsmRef = b.methodref("BootstrapHelper", "bsmWithClass", withClassDesc);
            int bsmHandle = b.methodHandle(6, bsmRef);
            int argClass = b.cls("NoSuchBSMArgClass");
            b.addBootstrap(bsmHandle, argClass);
        } else {
            String simpleDesc = "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;"
                    + "Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;";
            int bsmRef = b.methodref("BootstrapHelper", "bsmSimple", simpleDesc);
            int bsmHandle = b.methodHandle(6, bsmRef);
            b.addBootstrap(bsmHandle);
        }
        if (missingTd) {
            String td = "(LNoSuchTDType;)V";
            int indy = b.invokeDynamic("bad", td, 0);
            b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "run", "()V")
             .codeBytes(1, 0, new byte[] {
                 0x01,   // aconst_null satisfies the reference parameter without loading the type
                 (byte) 0xba, (byte) (indy >> 8), (byte) indy, 0x00, 0x00,
                 (byte) 0xb1
             });
        } else {
            int indy = b.invokeDynamic("bad", "()V", 0);
            b.addMethod(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC, "run", "()V")
             .codeBytes(1, 0, new byte[] {
                 (byte) 0xba, (byte) (indy >> 8), (byte) indy, 0x00, 0x00,
                 (byte) 0xb1
             });
        }
        return b.build();
    }

    public static void main(String[] args) throws Throwable {
        Class<?> gen = new DefLoader().def("CallSiteGen", buildGood());
        Object r = gen.getMethod("run").invoke(null);
        check("from-bsm".equals(r), "invokedynamic returns the call site target result");
        Object[] seen = BootstrapHelper.seen;
        check(seen != null, "bootstrap method was invoked");
        check("call".equals(seen[0]), "bootstrap name argument is call site name");
        check(MethodType.methodType(String.class).equals(seen[1]),
                "bootstrap type argument is TD");
        check(seen[2] == String.class, "static arg Class resolved to String.class");
        MethodHandle mh = (MethodHandle) seen[3];
        check(mh.type().equals(MethodType.methodType(String.class)),
                "static arg MethodHandle resolved with its type");
        check("from-bsm".equals((String) mh.invokeExact()), "static arg MethodHandle invokes target");
        check(MethodType.methodType(String.class).equals(seen[4]),
                "static arg MethodType resolved");
        check("static-str".equals(seen[5]), "static arg String passed unchanged");
        check(seen[6].equals(Integer.valueOf(123)), "int static arg passed unboxed value");
        check(seen[7].equals(Long.valueOf(456L)), "long static arg passed unboxed value");
        check(seen[8].equals(Float.valueOf(1.5f)), "float static arg passed unboxed value");
        check(seen[9].equals(Double.valueOf(2.5)), "double static arg passed unboxed value");
        java.lang.reflect.Method bsm = BootstrapHelper.class.getMethod("bsm",
                java.lang.invoke.MethodHandles.Lookup.class, String.class, MethodType.class,
                Class.class, MethodHandle.class, MethodType.class, String.class,
                int.class, long.class, float.class, double.class);
        check(bsm != null, "bootstrap signature takes primitive int/long/float/double unboxed");

        for (int k = 0; k < 2; k++) {
            boolean missingTd = (k == 0);
            String name = missingTd ? "BadTdGen" : "BadArgGen";
            Class<?> bad = new DefLoader().def(name, buildBad(missingTd, !missingTd));
            try {
                bad.getMethod("run").invoke(null);
                throw new AssertionError(name + ": resolution failure not reported");
            } catch (java.lang.reflect.InvocationTargetException ite) {
                Throwable t = ite.getCause();
                Throwable root = t;
                while (root instanceof BootstrapMethodError && root.getCause() != null) {
                    root = root.getCause();
                }
                check(root instanceof NoClassDefFoundError,
                        name + ": missing class in TD/static arg -> NoClassDefFoundError, got " + t);
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
