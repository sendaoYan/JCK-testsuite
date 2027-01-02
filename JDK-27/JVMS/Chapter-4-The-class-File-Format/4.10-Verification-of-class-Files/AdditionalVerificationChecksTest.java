/*
 * @test
 * @summary JVMS 4.10: additional checks outside Code -- a final class may not
 *          be subclassed (a LinkageError: VerifyError "Cannot inherit from
 *          final class" on JDK-8, IncompatibleClassChangeError "cannot inherit
 *          from final class" on JDK-27), a class may not have an interface as
 *          its superclass (IncompatibleClassChangeError), and every class
 *          except java.lang.Object must have a direct superclass (super_class 0
 *          for a non-Object class is a ClassFormatError).
 * @compile FinalSuperClass.java InterfaceBase.java FinalSubOfFinal.jasm InterfaceSuperClass.jasm
 * @run main AdditionalVerificationChecksTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class AdditionalVerificationChecksTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("avc");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    // Class X with super_class = superIdx (0 means no superclass).
    static byte[] build(int superIdx) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 5);
        utf8(d, "X"); u1(d, 7); u2(d, 1);
        utf8(d, "java/lang/Object"); u1(d, 7); u2(d, 3);
        u2(d, 0x0021); u2(d, 2); u2(d, superIdx); u2(d, 0);
        u2(d, 0); u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        check(Modifier.isFinal(FinalSuperClass.class.getModifiers()),
                "FinalSuperClass is final");

        // Subclassing a final class.
        try {
            Class.forName("FinalSubOfFinal");
            throw new AssertionError("FinalSubOfFinal: no LinkageError thrown");
        } catch (LinkageError e) {
            passed++;
            check(e.getMessage() != null
                    && e.getMessage().contains("inherit from final class"),
                    "final subclass message, got: " + e.getMessage());
        }

        // Interface as superclass.
        try {
            Class.forName("InterfaceSuperClass");
            throw new AssertionError("InterfaceSuperClass: no error thrown");
        } catch (IncompatibleClassChangeError e) {
            passed++;
            check(e.getMessage() != null && e.getMessage().contains("as super class"),
                    "interface superclass message, got: " + e.getMessage());
        }

        // super_class 0 is legal only for java.lang.Object.
        Throwable t = loadError("X", build(0));
        check(t instanceof ClassFormatError,
                "super_class 0 for non-Object class -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null
                && t.getMessage().contains("Invalid superclass index 0"),
                "super_class 0 message, got: " + (t == null ? null : t.getMessage()));

        // Positive control: super_class = java/lang/Object.
        check(loadError("X", build(4)) == null,
                "class with super_class java/lang/Object loads");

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
