/*
 * @test
 * @summary JVMS 4.7.28/4.7.29: NestHost has attribute_length 2 and a
 *          host_class_index naming a CONSTANT_Class; NestMembers classes[]
 *          entries name CONSTANT_Class entries; NestHost and NestMembers must
 *          not both appear.  A class's nest host is determined during access
 *          control: an unloadable host, a host in a different run-time
 *          package, or a host that does not list the class makes it its own
 *          host, so private member access then throws IllegalAccessError.
 * @run main NestHostAttributeRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class NestHostAttributeRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static void writeClass(Path root, String internalName, byte[] bytes) throws Exception {
        Path p = root.resolve(internalName + ".class");
        Files.createDirectories(p.getParent());
        Files.write(p, bytes);
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("nest");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
            }
            return null;
        } catch (Throwable t) { return t; } finally { deleteRecursively(dir); }
    }

    static void expectCfe(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError("X", bytes);
        check(t instanceof ClassFormatError, what + " -> ClassFormatError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    // CP: #1 Utf8 X, #2 Class X, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 NestHost, #6 Utf8 Host, #7 Class Host, #8 Utf8 NestMembers.
    static byte[] nestClass(String mode, byte[] attrPayload) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 9);
        utf8(d, "X");                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "NestHost");              // #5
        utf8(d, "Host");                  // #6
        u1(d, 7); u2(d, 6);               // #7
        utf8(d, "NestMembers");           // #8
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        if (mode.equals("both")) {
            u2(d, 2);
            u2(d, 5); u4(d, 2); u2(d, 7);
            u2(d, 8); u4(d, 6); u2(d, 1); u2(d, 7);
        } else {
            u2(d, 1);
            u2(d, mode.equals("nh") ? 5 : 8);
            u4(d, attrPayload.length);
            d.write(attrPayload);
        }
        return o.toByteArray();
    }

    static byte[] bytes(int... v) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        for (int x : v) u2(d, x);
        return o.toByteArray();
    }

    static byte[] hostClass(String internalHost, String... members) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 6 + 2 * members.length);
        utf8(d, internalHost);            // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "NestMembers");           // #5
        int[] memberIdx = new int[members.length];
        for (int i = 0; i < members.length; i++) {
            utf8(d, members[i]);          // 6+2i
            u1(d, 7); u2(d, 6 + 2 * i);   // 7+2i
            memberIdx[i] = 7 + 2 * i;
        }
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 5); u4(d, 2 + 2 * members.length);
        u2(d, members.length);
        for (int mi : memberIdx) u2(d, mi);
        return o.toByteArray();
    }

    // Member class that reads B.priv (int) via getstatic.
    static byte[] readerMember(String internalMember, String targetInternal, String hostInternal) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 17);
        utf8(d, internalMember);          // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, targetInternal);          // #5
        u1(d, 7); u2(d, 5);               // #6
        utf8(d, "priv");                  // #7
        utf8(d, "I");                     // #8
        u1(d, 12); u2(d, 7); u2(d, 8);    // #9 NameAndType
        u1(d, 9); u2(d, 6); u2(d, 9);     // #10 Fieldref target.priv:I
        utf8(d, "m");                     // #11
        utf8(d, "()I");                   // #12
        utf8(d, "Code");                  // #13
        utf8(d, "NestHost");              // #14
        utf8(d, hostInternal);            // #15
        u1(d, 7); u2(d, 15);              // #16 Class host
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 11); u2(d, 12); u2(d, 1);
        u2(d, 13); u4(d, 2 + 2 + 4 + 4 + 2 + 2);
        u2(d, 1); u2(d, 0); u4(d, 4);
        u1(d, 0xB2); u1(d, 0x00); u1(d, 0x0A); u1(d, 0xAC); // getstatic #10; ireturn
        u2(d, 0); u2(d, 0);
        u2(d, 1);
        u2(d, 14); u4(d, 2); u2(d, 16);
        return o.toByteArray();
    }

    // Member class with private static final int priv = 42 and NestHost.
    static byte[] ownerMember(String internalMember, String hostInternal) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 71);
        u2(d, 12);
        utf8(d, internalMember);          // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "priv");                  // #5
        utf8(d, "I");                     // #6
        utf8(d, "ConstantValue");         // #7
        u1(d, 3); d.writeInt(42);         // #8 Integer 42
        utf8(d, "NestHost");              // #9
        utf8(d, hostInternal);            // #10
        u1(d, 7); u2(d, 10);              // #11 Class host
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 1);
        u2(d, 0x001A); u2(d, 5); u2(d, 6); u2(d, 1); // private static final int priv
        u2(d, 7); u4(d, 2); u2(d, 8);
        u2(d, 0);                         // methods_count
        u2(d, 1);
        u2(d, 9); u4(d, 2); u2(d, 11);
        return o.toByteArray();
    }

    static Object invokeM(Class<?> c) throws Exception {
        Method m = c.getDeclaredMethod("m");
        try {
            return m.invoke(null);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Error err) throw err;
            if (cause instanceof RuntimeException re) throw re;
            throw new AssertionError(cause);
        }
    }

    static void expectAccessError(Path root, String readerName) throws Exception {
        try (URLClassLoader cl = new URLClassLoader(new URL[]{root.toUri().toURL()}, null)) {
            Class<?> reader = Class.forName(readerName.replace('/', '.'), true, cl);
            boolean threw = false;
            try {
                invokeM(reader);
            } catch (IllegalAccessError e) {
                threw = true;
                check(e.getMessage() != null && !e.getMessage().isEmpty(),
                        "IllegalAccessError carries a message");
            }
            check(threw, readerName + " private access across non-nestmates throws IllegalAccessError");
        }
    }

    public static void main(String[] args) throws Exception {
        // Structural constraints (JVMS 4.7.28/4.7.29).
        expectCfe(nestClass("nh", new byte[]{0x00, 0x07, 0x00}),
                "Wrong NestHost attribute length", "NestHost attribute_length 3");
        expectCfe(nestClass("nh", new byte[0]),
                "Wrong NestHost attribute length", "NestHost attribute_length 0");
        expectCfe(nestClass("nh", new byte[]{0x00}),
                "Wrong NestHost attribute length", "NestHost attribute_length 1");
        expectCfe(nestClass("nh", bytes(6)),
                "Nest-host class_info_index", "NestHost host_class_index -> CONSTANT_Utf8");
        expectCfe(nestClass("nh", bytes(0)),
                "Nest-host class_info_index", "NestHost host_class_index 0");
        expectCfe(nestClass("nm", bytes(1, 6)),
                "Nest member class_info_index", "NestMembers classes[0] -> CONSTANT_Utf8");
        expectCfe(nestClass("nm", bytes(1, 0)),
                "Nest member class_info_index", "NestMembers classes[0] 0");
        expectCfe(nestClass("nm", bytes(1)),
                "Truncated class file", "NestMembers truncated class table");
        expectCfe(nestClass("both", null),
                "Conflicting NestHost and NestMembers attributes",
                "NestHost and NestMembers in the same class");

        // Positive: a well-formed nest allows mutual private member access.
        Path dir = Files.createTempDirectory("nest-ok");
        try {
            writeClass(dir, "H", hostClass("H", "A", "B"));
            writeClass(dir, "A", readerMember("A", "B", "H"));
            writeClass(dir, "B", ownerMember("B", "H"));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class<?> h = Class.forName("H", true, cl);
                Class<?> a = Class.forName("A", true, cl);
                Class<?> b = Class.forName("B", true, cl);
                check(b.getNestHost() == h, "B getNestHost is H");
                check(a.getNestHost() == h, "A getNestHost is H");
                Set<Class<?>> members = new HashSet<>(Arrays.asList(h.getNestMembers()));
                check(members.contains(a) && members.contains(b) && members.contains(h),
                        "H getNestMembers includes H, A and B");
                check(Integer.valueOf(42).equals(invokeM(a)),
                        "nestmate reads private B.priv and gets 42");
            }
        } finally { deleteRecursively(dir); }

        // Unauthorized: host H2 does not list B2 -> B2 is its own nest host.
        dir = Files.createTempDirectory("nest-unauth");
        try {
            writeClass(dir, "H2", hostClass("H2", "A2"));
            writeClass(dir, "A2", readerMember("A2", "B2", "H2"));
            writeClass(dir, "B2", ownerMember("B2", "H2"));
            expectAccessError(dir, "A2");
        } finally { deleteRecursively(dir); }

        // Unloadable host: resolution fails, each class is its own nest host.
        dir = Files.createTempDirectory("nest-missing");
        try {
            writeClass(dir, "A3", readerMember("A3", "B3", "MissingHost"));
            writeClass(dir, "B3", ownerMember("B3", "MissingHost"));
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class<?> a3 = Class.forName("A3", true, cl);
                check(a3.getNestHost() == a3,
                        "class whose NestHost cannot be loaded is its own nest host");
            }
            expectAccessError(dir, "A3");
        } finally { deleteRecursively(dir); }

        // Different run-time package: p1/H4 cannot be B4's host for B4 in p2.
        dir = Files.createTempDirectory("nest-pkg");
        try {
            writeClass(dir, "p1/H4", hostClass("p1/H4", "p1/A4", "p2/B4"));
            writeClass(dir, "p1/A4", readerMember("p1/A4", "p2/B4", "p1/H4"));
            writeClass(dir, "p2/B4", ownerMember("p2/B4", "p1/H4"));
            expectAccessError(dir, "p1/A4");
        } finally { deleteRecursively(dir); }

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
