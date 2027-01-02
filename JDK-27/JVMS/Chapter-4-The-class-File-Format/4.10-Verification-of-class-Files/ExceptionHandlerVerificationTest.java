/*
 * @test
 * @summary JVMS 4.10.1.5: handlerIsLegal -- catch_type must be a Throwable
 *          subclass, start_pc < end_pc with handler in range, a stack map
 *          frame must exist at handler_pc and must declare exactly the
 *          exception class on the stack (assignable to the handler frame).
 * @run main ExceptionHandlerVerificationTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExceptionHandlerVerificationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // Method body: 0: iconst_1; 1: iconst_0; 2: idiv (throws); 3: pop; 4: return;
    //              5: astore_0; 6: return  (the handler).
    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object, #5 Utf8 m,
    // #6 Utf8 ()V, #7 Utf8 Code, #8 Utf8 StackMapTable, #9 Utf8 Throwable,
    // #10 Class Throwable, #11 Utf8 String, #12 Class String.
    static byte[] build(int start, int end, int handler, int catchIdx,
                        byte[] frames) throws Exception {
        byte[] code = new byte[]{0x04, 0x03, 0x6C, 0x57, (byte) 0xB1, 0x4B, (byte) 0xB1};
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71); u2(d, 13);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "StackMapTable");         // #8
        utf8(d, "java/lang/Throwable");   // #9
        u1(d, 7); u2(d, 9);               // #10
        utf8(d, "java/lang/String");      // #11
        u1(d, 7); u2(d, 11);              // #12
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0); u2(d, 0); u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);

        ByteArrayOutputStream c = new ByteArrayOutputStream();
        DataOutputStream cd = new DataOutputStream(c);
        u2(cd, 2); u2(cd, 1); u4(cd, code.length); cd.write(code);
        u2(cd, 1); u2(cd, start); u2(cd, end); u2(cd, handler); u2(cd, catchIdx);
        if (frames == null) {
            u2(cd, 0);
        } else {
            u2(cd, 1);
            u2(cd, 8); u4(cd, 2 + frames.length);
            u2(cd, 1);                // number_of_entries
            cd.write(frames);
        }
        byte[] payload = c.toByteArray();
        u2(d, 7); u4(d, payload.length); d.write(payload);
        u2(d, 0);
        return o.toByteArray();
    }

    // full_frame at offset 5: 0 locals, one stack item.
    static byte[] fullAt5(int item, int cpIdx) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        u1(d, 255); u2(d, 5); u2(d, 0); u2(d, 1); u1(d, item);
        if (item == 7 || item == 8) u2(d, cpIdx);
        return o.toByteArray();
    }

    static Throwable loadError(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("eh");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName("X", true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    public static void main(String[] args) throws Exception {
        // Positive: catch Throwable with a handler frame declaring Object
        // (a supertype of Throwable) loads and the handler catches idiv's
        // ArithmeticException, so m() returns normally.
        byte[] good = build(0, 5, 5, 10, fullAt5(7, 4));
        Throwable ok = loadError(good);
        check(ok == null, "handler frame Object loads, got " + ok);

        Path dir = Files.createTempDirectory("ehrun");
        try {
            Files.write(dir.resolve("X.class"), good);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class<?> c = Class.forName("X", true, cl);
                c.getMethod("m").invoke(null);
                check(true, "exception was caught by the handler");
            }
        } finally { deleteRecursively(dir); }

        // Catch type must be a Throwable subclass.
        Throwable t1 = loadError(build(0, 5, 5, 12, fullAt5(7, 12)));
        check(t1 instanceof VerifyError
                        && t1.getMessage().contains("Catch type is not a subclass of Throwable"),
                "catch_type String -> VerifyError, got " + t1);

        // start_pc must be < end_pc.
        Throwable t2 = loadError(build(0, 0, 5, 10, fullAt5(7, 10)));
        check(t2 instanceof ClassFormatError
                        && t2.getMessage().contains("Illegal exception table range"),
                "start_pc == end_pc -> ClassFormatError, got " + t2);

        // handler_pc must be a valid instruction offset.
        Throwable t3 = loadError(build(0, 5, 9, 10, fullAt5(7, 10)));
        check(t3 instanceof ClassFormatError
                        && t3.getMessage().contains("Illegal exception table handler"),
                "handler_pc out of range -> ClassFormatError, got " + t3);

        // Handler frame must declare the exception on the stack: an empty
        // same_frame at offset 5 is rejected.
        Throwable t4 = loadError(build(0, 5, 5, 10, new byte[]{5}));
        check(t4 instanceof VerifyError
                        && t4.getMessage().contains(
                            "Stack map does not match the one at exception handler 5"),
                "same_frame at handler -> VerifyError, got " + t4);

        // Handler frame declaring int instead of the exception class.
        Throwable t5 = loadError(build(0, 5, 5, 10, fullAt5(1, 0)));
        check(t5 instanceof VerifyError
                        && t5.getMessage().contains(
                            "Stack map does not match the one at exception handler 5"),
                "int at handler frame -> VerifyError, got " + t5);

        // No frame at handler_pc at all.
        Throwable t6 = loadError(build(0, 5, 5, 10, null));
        check(t6 instanceof VerifyError
                        && t6.getMessage().contains("Expecting a stackmap frame at branch target 5"),
                "no frame at handler -> VerifyError, got " + t6);

        // catch_type 0 (catch-all) with a Throwable handler frame is legal.
        check(loadError(build(0, 5, 5, 0, fullAt5(7, 10))) == null,
                "catch-all handler with Throwable frame loads");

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
