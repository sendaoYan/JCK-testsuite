/*
 * @test
 * @summary JVMS 4.6: ACC_STRICT is only interpreted for class file versions
 *          46..60; an abstract method must not have ACC_STRICT in that range;
 *          at most one of PUBLIC/PRIVATE/PROTECTED; interface methods must
 *          have exactly one of PUBLIC/PRIVATE at >= 52.0 and PUBLIC+ABSTRACT
 *          below 52.0, and must not be protected/final/synchronized/native;
 *          <init> may set VARARGS/SYNTHETIC/STRICT(46..60) but not other
 *          flags; <clinit> must be void and (>= 51.0) take no arguments.
 * @run main MethodAccessFlagsEdgeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class MethodAccessFlagsEdgeTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static final byte[] RET = { (byte) 0xB1 };
    static final byte[] CTOR_CODE = { 0x2A, (byte) 0xB7, 0x00, 0x0B, (byte) 0xB1 };

    static byte[] methodClass(int clsFlags, int version, int mFlags,
                              String name, String desc, byte[] code,
                              int maxStack, int maxLocals) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, version);
        u2(d, 12);
        utf8(d, "M");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, name);                    // #5
        utf8(d, desc);                    // #6
        utf8(d, "Code");                  // #7
        utf8(d, "<init>");                // #8
        utf8(d, "()V");                   // #9
        u1(d, 12); u2(d, 8); u2(d, 9);    // #10 NameAndType <init>()V
        u1(d, 10); u2(d, 4); u2(d, 10);   // #11 Methodref Object.<init>()V
        u2(d, clsFlags); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, mFlags); u2(d, 5); u2(d, 6); u2(d, code == null ? 0 : 1);
        if (code != null) {
            u2(d, 7); u4(d, 2 + 2 + 4 + code.length + 2 + 2);
            u2(d, maxStack); u2(d, maxLocals); u4(d, code.length); d.write(code);
            u2(d, 0); u2(d, 0);
        }
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("mfl");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("M", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static void expectLoads(byte[] bytes, String what) throws Exception {
        Throwable t = loadError("M", bytes);
        check(t == null, what + " loads, got " + t);
    }

    public static void main(String[] args) throws Exception {
        int PUB = 0x0001, PRIV = 0x0002, PROT = 0x0004, STAT = 0x0008,
            FIN = 0x0010, SYNC = 0x0020, BRIDGE = 0x0040, VARARGS = 0x0080,
            NAT = 0x0100, ABS = 0x0400, STRICT = 0x0800, SYNTH = 0x1000;
        int CLS = 0x0021, ABS_CLS = 0x0421, IFACE = 0x0601;

        // ACC_STRICT is meaningful only for versions 46..60.
        expectCfe(methodClass(ABS_CLS, 52, ABS | PUB | STRICT, "m", "()V", null, 0, 0),
                "illegal modifiers", "abstract+strict at 52.0");
        expectLoads(methodClass(ABS_CLS, 61, ABS | PUB | STRICT, "m", "()V", null, 0, 0),
                "abstract with 0x0800 reserved at 61.0");
        expectLoads(methodClass(ABS_CLS, 45, ABS | PUB | STRICT, "m", "()V", null, 0, 0),
                "abstract with 0x0800 reserved at 45.0");

        // At most one of PUBLIC/PRIVATE/PROTECTED.
        expectCfe(methodClass(CLS, 52, PUB | PRIV | PROT, "m", "()V", RET, 0, 1),
                "illegal modifiers", "method with PUBLIC|PRIVATE|PROTECTED");

        // Interface method rules at < 52.0: PUBLIC and ABSTRACT required.
        expectLoads(methodClass(IFACE, 51, PUB | ABS, "m", "()V", null, 0, 0),
                "51.0 interface public abstract method");
        expectCfe(methodClass(IFACE, 51, PRIV, "m", "()V", RET, 0, 1),
                "illegal modifiers", "51.0 interface private method");
        expectCfe(methodClass(IFACE, 51, PUB, "m", "()V", RET, 0, 1),
                "illegal modifiers", "51.0 interface public concrete method");
        expectCfe(methodClass(IFACE, 51, PUB | ABS, "m", "()V", RET, 0, 1),
                "Code attribute", "51.0 interface abstract method with Code");

        // Interface method rules at >= 52.0: exactly one of PUBLIC/PRIVATE.
        expectLoads(methodClass(IFACE, 52, PUB, "m", "()V", RET, 0, 1),
                "52.0 interface public default method");
        expectLoads(methodClass(IFACE, 52, PRIV, "m", "()V", RET, 0, 1),
                "52.0 interface private method");
        expectLoads(methodClass(IFACE, 52, PUB | ABS, "m", "()V", null, 0, 0),
                "52.0 interface public abstract method");
        expectCfe(methodClass(IFACE, 52, PUB | PRIV, "m", "()V", RET, 0, 1),
                "illegal modifiers", "52.0 interface PUBLIC|PRIVATE");
        expectCfe(methodClass(IFACE, 52, PRIV | ABS, "m", "()V", null, 0, 0),
                "illegal modifiers", "52.0 interface private abstract");
        expectCfe(methodClass(IFACE, 52, ABS, "m", "()V", null, 0, 0),
                "illegal modifiers", "52.0 interface abstract without PUBLIC/PRIVATE");
        expectCfe(methodClass(IFACE, 52, PUB | NAT, "m", "()V", null, 0, 0),
                "illegal modifiers", "52.0 interface native method");
        expectCfe(methodClass(IFACE, 52, PUB | PROT, "m", "()V", RET, 0, 1),
                "illegal modifiers", "52.0 interface protected method");
        expectCfe(methodClass(IFACE, 52, PUB | FIN, "m", "()V", RET, 0, 1),
                "illegal modifiers", "52.0 interface final method");
        expectCfe(methodClass(IFACE, 52, PUB | SYNC, "m", "()V", RET, 0, 1),
                "illegal modifiers", "52.0 interface synchronized method");

        // Instance initialization methods (JVMS 4.6).
        expectCfe(methodClass(CLS, 52, PUB | STAT, "<init>", "()V", CTOR_CODE, 1, 1),
                "illegal modifiers", "<init> with ACC_STATIC");
        expectCfe(methodClass(CLS, 52, PUB | FIN, "<init>", "()V", CTOR_CODE, 1, 1),
                "illegal modifiers", "<init> with ACC_FINAL");
        expectCfe(methodClass(CLS, 52, PUB | SYNC, "<init>", "()V", CTOR_CODE, 1, 1),
                "illegal modifiers", "<init> with ACC_SYNCHRONIZED");
        expectCfe(methodClass(CLS, 52, PUB | BRIDGE, "<init>", "()V", CTOR_CODE, 1, 1),
                "illegal modifiers", "<init> with ACC_BRIDGE");
        expectCfe(methodClass(CLS, 52, PUB | NAT, "<init>", "()V", null, 0, 1),
                "illegal modifiers", "<init> with ACC_NATIVE");
        expectLoads(methodClass(CLS, 52, PUB | VARARGS, "<init>", "()V", CTOR_CODE, 1, 1),
                "<init> with ACC_VARARGS");
        expectLoads(methodClass(CLS, 52, PUB | SYNTH, "<init>", "()V", CTOR_CODE, 1, 1),
                "<init> with ACC_SYNTHETIC");
        expectLoads(methodClass(CLS, 52, PUB | STRICT, "<init>", "()V", CTOR_CODE, 1, 1),
                "<init> with ACC_STRICT at 52.0");
        expectLoads(methodClass(CLS, 61, PUB | STRICT, "<init>", "()V", CTOR_CODE, 1, 1),
                "<init> with 0x0800 reserved at 61.0");
        expectCfe(methodClass(CLS, 52, PUB, "<init>", "()I", CTOR_CODE, 1, 1),
                "illegal signature", "<init> with non-void descriptor");

        // Class initialization methods (JVMS 4.6).
        expectCfe(methodClass(CLS, 52, STAT, "<clinit>", "()I", RET, 0, 0),
                "illegal signature", "<clinit> with non-void descriptor");
        expectCfe(methodClass(CLS, 51, STAT, "<clinit>", "(I)V", RET, 0, 1),
                "illegal signature", "<clinit> with arguments at 51.0");
        expectLoads(methodClass(CLS, 50, STAT, "<clinit>", "(I)V", RET, 0, 1),
                "<clinit> with arguments at 50.0");
        expectLoads(methodClass(CLS, 52, STAT | STRICT, "<clinit>", "()V", RET, 0, 0),
                "<clinit> with ACC_STRICT at 52.0");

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
