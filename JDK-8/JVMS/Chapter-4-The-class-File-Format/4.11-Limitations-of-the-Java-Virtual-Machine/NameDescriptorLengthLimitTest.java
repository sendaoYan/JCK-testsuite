/*
 * @test
 * @summary JVMS 4.11 / 4.4.7: the length of field/method names, descriptors
 *          and constant string values is limited to 65535 bytes of
 *          CONSTANT_Utf8_info encoding (multibyte characters consume more
 *          bytes).  A field name of 32767 two-byte UTF-8 characters (65534
 *          bytes), a field descriptor of exactly 65535 bytes, and an
 *          interface ConstantValue String of 65535 bytes all load; a Utf8
 *          entry whose length exceeds the actual bytes is rejected with
 *          ClassFormatError.
 * @compile ../4.10-Verification-of-class-Files/ClassFileBuilder.java
 * @run main NameDescriptorLengthLimitTest
 */

import java.lang.reflect.Field;

public class NameDescriptorLengthLimitTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static class Loader extends ClassLoader {
        Loader() { super(NameDescriptorLengthLimitTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    public static void main(String[] args) throws Exception {
        // 1. Field name: 32767 U+00E9 characters = 65534 UTF-8 bytes.
        StringBuilder nb = new StringBuilder(32767);
        for (int i = 0; i < 32767; i++) nb.append('\u00E9');
        String multiName = nb.toString();
        check(multiName.getBytes("UTF-8").length == 65534, "multibyte name is 65534 bytes");
        ClassFileBuilder b1 = new ClassFileBuilder("MultibyteFieldName");
        b1.addField(ClassFileBuilder.ACC_PUBLIC, multiName, "I");
        Class<?> c1 = new Loader().def("MultibyteFieldName", b1.build());
        Field f1 = c1.getDeclaredFields()[0];
        check(f1.getName().equals(multiName), "multibyte field name round-trips");

        // 2. Field descriptor: L + 65533 'a' + ; = 65535 bytes.
        StringBuilder db = new StringBuilder(65535);
        db.append('L');
        for (int i = 0; i < 65533; i++) db.append('a');
        db.append(';');
        String longDesc = db.toString();
        check(longDesc.length() == 65535, "descriptor is 65535 bytes");
        ClassFileBuilder b2 = new ClassFileBuilder("LongFieldDescriptor");
        b2.addField(ClassFileBuilder.ACC_PUBLIC, "f", longDesc);
        // Note: getDeclaredFields() resolves the field's type class (which
        // does not exist here), so only class creation is asserted.
        Class<?> c2 = new Loader().def("LongFieldDescriptor", b2.build());
        check(c2 != null && c2.getName().equals("LongFieldDescriptor"),
                "field descriptor of 65535 bytes is accepted at class loading");

        // 3. Interface ConstantValue String constant of 65535 bytes.
        StringBuilder sb = new StringBuilder(65535);
        for (int i = 0; i < 65535; i++) sb.append((char) ('a' + (i % 26)));
        String bigString = sb.toString();
        check(bigString.getBytes("UTF-8").length == 65535, "string constant is 65535 bytes");
        ClassFileBuilder b3 = new ClassFileBuilder("BigConstantString");
        b3.access(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_INTERFACE
                | ClassFileBuilder.ACC_ABSTRACT);
        int strIdx = b3.string(bigString);
        b3.addField(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_STATIC
                | ClassFileBuilder.ACC_FINAL, "S", "Ljava/lang/String;")
          .constantValue(strIdx);
        Class<?> c3 = new Loader().def("BigConstantString", b3.build());
        Object v = c3.getField("S").get(null);
        check(bigString.equals(v), "ConstantValue String of 65535 bytes is returned");

        // 4. Utf8 entry with declared length larger than actual bytes.
        byte[] bad = new byte[] {
            (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE,
            0x00, 0x00, 0x00, 0x34,
            0x00, 0x02,                    // constant_pool_count = 2
            0x01, 0x00, 0x0A,              // Utf8 length 10
            'a', 'b', 'c'                  // only 3 bytes present
        };
        try {
            new Loader().def("TruncatedUtf8", bad);
            throw new AssertionError("truncated Utf8 not rejected");
        } catch (ClassFormatError e) {
            passed++;
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
