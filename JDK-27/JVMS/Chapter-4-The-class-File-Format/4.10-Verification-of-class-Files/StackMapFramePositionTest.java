/*
 * @test
 * @summary JVMS 4.10.1.6: code following an unconditional branch (return/goto)
 *          requires a stack map frame; a stack map frame offset must be the
 *          start of an instruction within the code array (the u2 offset_delta
 *          encoding makes offsets strictly increasing, so an out-of-range or
 *          mid-instruction offset is the observable violation).
 * @run main StackMapFramePositionTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class StackMapFramePositionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object, #5 Utf8 m,
    // #6 Utf8 ()V, #7 Utf8 Code, #8 Utf8 StackMapTable.
    static byte[] build(byte[] code, byte[] frame) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71); u2(d, 9);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "StackMapTable");         // #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);

        ByteArrayOutputStream c = new ByteArrayOutputStream();
        DataOutputStream cd = new DataOutputStream(c);
        u2(cd, 0); u2(cd, 0); u4(cd, code.length); cd.write(code);
        u2(cd, 0);                        // exception_table_length
        if (frame == null) {
            u2(cd, 0);
        } else {
            u2(cd, 1);
            u2(cd, 8); u4(cd, 2 + frame.length);
            u2(cd, 1);                    // number_of_entries
            cd.write(frame);
        }
        byte[] payload = c.toByteArray();
        u2(d, 7); u4(d, payload.length); d.write(payload);
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("smp");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    public static void main(String[] args) throws Exception {
        // return; nop; return  with no StackMapTable: the code after return
        // needs a frame (afterGoto rule).
        byte[] afterReturn = new byte[]{(byte) 0xB1, 0x00, (byte) 0xB1};
        Throwable t1 = loadError(build(afterReturn, null));
        check(t1 instanceof VerifyError
                        && t1.getMessage().contains("Expecting a stack map frame"),
                "code after return without frame -> VerifyError, got " + t1);

        // Positive: same code with a same_frame at offset 1 loads.
        check(loadError(build(afterReturn, new byte[]{1})) == null,
                "code after return with frame at 1 loads");

        // Positive: goto +3 with a same_frame at the target offset 3 loads.
        byte[] gotoCode = new byte[]{(byte) 0xA7, 0, 3, 0x00, (byte) 0xB1};
        check(loadError(build(gotoCode, new byte[]{3})) == null,
                "goto target with frame at 3 loads");

        // Frame offset in the middle of the 3-byte sipush at offset 0
        // (sipush 1; pop; return).
        byte[] sipush = new byte[]{0x11, 0, 1, 0x57, (byte) 0xB1};
        Throwable t2 = loadError(build(sipush, new byte[]{1}));
        check(t2 instanceof VerifyError
                        && t2.getMessage().contains("StackMapTable error: bad offset"),
                "frame in middle of sipush -> VerifyError, got " + t2);

        // Frame offset past the end of the code array.
        Throwable t3 = loadError(build(new byte[]{(byte) 0xB1}, new byte[]{5}));
        check(t3 instanceof VerifyError
                        && t3.getMessage().contains("StackMapTable error: bad offset"),
                "frame offset beyond code -> VerifyError, got " + t3);

        // Positive: frame at offset 0 of straight-line code loads.
        check(loadError(build(new byte[]{(byte) 0xB1}, new byte[]{0})) == null,
                "frame at offset 0 loads");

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
