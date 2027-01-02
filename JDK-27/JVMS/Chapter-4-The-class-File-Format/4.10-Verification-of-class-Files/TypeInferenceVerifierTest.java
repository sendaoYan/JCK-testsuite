/*
 * @test
 * @summary JVMS 4.10.2: class files with version < 50.0 are verified by type
 *          inference.  A version 49.0 class with a branch and with a jsr/ret
 *          subroutine verifies without stack map frames and executes; a set
 *          of version 49.0 classes violating inference rules (null return,
 *          reading the second slot of a long, pop on a long, invokevirtual on
 *          an uninitialized object, jumping into the middle of an instruction,
 *          falling off the end of the code) are rejected with VerifyError.
 * @compile TypeInferenceVerifier.jasm
 * @run main TypeInferenceVerifierTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class TypeInferenceVerifierTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Version 49.0 class with a single static method bad()V holding the given code.
    static byte[] buildV49(byte[] code) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 49);
        u2(d, 8);
        utf8(d, "MidGoto");               // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "bad");                   // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        u2(d, 7); u4(d, 12 + code.length); u2(d, 1); u2(d, 0);
        u4(d, code.length); d.write(code);
        u2(d, 0); u2(d, 0);
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("v49");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectVerify(String cls, String msgPart) throws Exception {
        try {
            Class.forName(cls);
            check(false, cls + " was not rejected");
        } catch (VerifyError e) {
            check(e.getMessage() != null && e.getMessage().contains(msgPart),
                    cls + " message contains '" + msgPart + "', got: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        // Positive: version 49.0 branch and jsr/ret methods verify and run.
        Class<?> c = Class.forName("InferV49");
        check(c.getMethod("branch", int.class).invoke(null, 0).equals(0), "branch(0) == 0");
        check(c.getMethod("branch", int.class).invoke(null, 1).equals(7), "branch(1) == 7");
        check(c.getMethod("jsrSub").invoke(null).equals(7), "jsr/ret subroutine returns 7");

        // Negative: old type inference verifier rejections.
        expectVerify("BadNullRet", "Expecting to find integer on stack");
        expectVerify("BadLongSlot", "Register 1 contains wrong type");
        expectVerify("BadPopLong", "Attempt to split long or double on the stack");
        expectVerify("BadUninit", "Expecting to find object/array on stack");
        expectVerify("BadFallOff", "Falling off the end of the code");

        // goto targeting the middle of the sipush instruction at offset 3.
        byte[] midGoto = new byte[]{(byte) 0xA7, 0, 4, 0x11, 0, 1, 0x57, (byte) 0xB1};
        Throwable t = loadError("MidGoto", buildV49(midGoto));
        check(t instanceof VerifyError, "goto into instruction -> VerifyError, got " + t);
        check(t != null && t.getMessage() != null
                        && t.getMessage().contains("Illegal target of jump or branch"),
                "goto into instruction message, got: " + (t == null ? null : t.getMessage()));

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
