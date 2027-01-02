/*
 * @test
 * @summary JVMS 4.7.12/4.7.13/4.7.14: LineNumberTable start_pc must be a
 *          valid code array index; LocalVariableTable/LocalVariableTypeTable
 *          start_pc and start_pc+length must be instruction opcode indexes
 *          (or code_length for the end), name must be an unqualified name,
 *          descriptor/signature a field descriptor/signature, index must fit
 *          in max_locals (long/double occupy index and index+1).  javac -g
 *          output carries a LocalVariableTypeTable for a generic local.
 * @compile -g LocalVarTypeHelper.java
 * @run main LocalVariableTableRulesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.attribute.CodeAttribute;
import java.lang.classfile.attribute.LocalVariableTypeInfo;
import java.lang.classfile.attribute.LocalVariableTypeTableAttribute;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class LocalVariableTableRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = LocalVariableTableRulesTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("resource not found: " + name);
            return in.readAllBytes();
        }
    }

    // CP: #1 Utf8 cls, #2 Class cls, #3 Utf8 Object, #4 Class Object,
    // #5 Utf8 m, #6 Utf8 ()V, #7 Utf8 Code, #8 Utf8 LineNumberTable,
    // #9 Utf8 LocalVariableTable, #10 Utf8 LocalVariableTypeTable,
    // #11 Utf8 x, #12 Utf8 I, #13 Utf8 J, #14 Utf8 Ljava/util/List<Ljava/lang/String;>;
    // Code: bipush 7; pop; return (length 4).
    static byte[] build(String cls, int maxLocals, String attrKind,
                        int start, int length, int nameIdx, int descIdx, int index,
                        int extraCount) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 15);
        utf8(d, cls);                     // #1
        u1(d, 7); u2(d, 1);               // #2
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "LineNumberTable");       // #8
        utf8(d, "LocalVariableTable");    // #9
        utf8(d, "LocalVariableTypeTable");// #10
        utf8(d, "x");                     // #11
        utf8(d, "I");                     // #12
        utf8(d, "J");                     // #13
        utf8(d, "Ljava/util/List<Ljava/lang/String;>;"); // #14
        byte[] code = { 0x10, 7, 0x57, (byte) 0xB1 };
        ByteArrayOutputStream sub = new ByteArrayOutputStream();
        DataOutputStream sd = new DataOutputStream(sub);
        int attrNameIdx;
        if (attrKind.equals("LNT")) {
            attrNameIdx = 8;
            u2(sd, 1 + extraCount);
            for (int i = 0; i <= extraCount; i++) { u2(sd, start); u2(sd, length); }
        } else if (attrKind.equals("LVT")) {
            attrNameIdx = 9;
            u2(sd, 1 + extraCount);
            for (int i = 0; i <= extraCount; i++) {
                u2(sd, start); u2(sd, length); u2(sd, nameIdx); u2(sd, descIdx); u2(sd, index);
            }
        } else {
            attrNameIdx = 10;
            u2(sd, 1 + extraCount);
            for (int i = 0; i <= extraCount; i++) {
                u2(sd, start); u2(sd, length); u2(sd, nameIdx); u2(sd, descIdx); u2(sd, index);
            }
        }
        byte[] subBytes = sub.toByteArray();
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);
        u2(d, 1);
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1);
        int codeLen = 2 + 2 + 4 + code.length + 2 + 2 + 6 + subBytes.length;
        u2(d, 7); u4(d, codeLen);
        u2(d, 1); u2(d, maxLocals); u4(d, code.length); d.write(code);
        u2(d, 0);
        u2(d, 1);
        u2(d, attrNameIdx); u4(d, subBytes.length); d.write(subBytes);
        u2(d, 0);
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("lvt");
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

    public static void main(String[] args) throws Exception {
        // LineNumberTable start_pc == code_length is invalid.
        expectCfe(build("X", 1, "LNT", 4, 1, 11, 12, 0, 0),
                "Invalid pc in LineNumberTable", "LineNumberTable start_pc == code_length");
        Throwable lntOk = loadError("X", build("X", 1, "LNT", 0, 1, 11, 12, 0, 1));
        check(lntOk == null, "valid LineNumberTable entries load, got " + lntOk);

        // LocalVariableTable constraints.
        expectCfe(build("X", 1, "LVT", 0, 4, 11, 12, 5, 0),
                "Invalid index 5 in LocalVariableTable", "LVT index 5 with max_locals 1");
        expectCfe(build("X", 1, "LVT", 0, 5, 11, 12, 0, 0),
                "Invalid length 5 in LocalVariableTable", "LVT start_pc+length > code_length");
        expectCfe(build("X", 1, "LVT", 1, 2, 11, 12, 0, 0),
                "Illegal local variable table start_pc 1", "LVT start_pc mid-instruction");
        expectCfe(build("X", 1, "LVT", 0, 1, 11, 12, 0, 0),
                "Illegal local variable table length 1", "LVT start_pc+length mid-instruction");
        expectCfe(build("X", 1, "LVT", 0, 4, 14, 12, 0, 0),
                "Illegal field name", "LVT name not an unqualified name");
        expectCfe(build("X", 1, "LVT", 0, 4, 11, 14, 0, 0),
                "illegal signature", "LVT descriptor is not a field descriptor");
        expectCfe(build("X", 1, "LVT", 0, 4, 11, 13, 0, 0),
                "Invalid index 0 in LocalVariableTable", "LVT long at max_locals-1 overruns");
        check(loadError("X", build("X", 2, "LVT", 0, 4, 11, 13, 0, 0)) == null,
                "LVT long at index 0 with max_locals 2 loads");
        check(loadError("X", build("X", 1, "LVT", 0, 4, 11, 12, 0, 0)) == null,
                "valid LVT entry loads");

        // LocalVariableTypeTable constraints.
        expectCfe(build("X", 1, "LVTT", 4, 1, 11, 14, 0, 0),
                "Invalid start_pc 4 in LocalVariableTypeTable",
                "LVTT start_pc == code_length");
        expectCfe(build("X", 1, "LVTT", 0, 5, 11, 14, 0, 0),
                "Invalid length 5 in LocalVariableTypeTable",
                "LVTT start_pc+length > code_length");
        expectCfe(build("X", 1, "LVTT", 0, 4, 11, 14, 5, 0),
                "Invalid index 5 in LocalVariableTypeTable",
                "LVTT index 5 with max_locals 1");
        check(loadError("X", build("X", 1, "LVTT", 0, 4, 11, 14, 0, 0)) == null,
                "valid LVTT entry loads");

        // javac -g output of a generic local carries LocalVariableTypeTable.
        ClassModel cm = ClassFile.of().parse(resource("LocalVarTypeHelper.class"));
        MethodModel mm = cm.methods().stream()
                .filter(m -> m.methodName().equalsString("generic")).findFirst().orElseThrow();
        CodeAttribute code = mm.findAttribute(Attributes.code()).orElseThrow();
        LocalVariableTypeTableAttribute lvtt = code.findAttribute(Attributes.localVariableTypeTable())
                .orElseThrow(() -> new AssertionError("no LocalVariableTypeTable in -g output"));
        boolean found = false;
        for (LocalVariableTypeInfo info : lvtt.localVariableTypes()) {
            if (info.name().stringValue().equals("names")) {
                found = true;
                check(info.signature().stringValue().equals("Ljava/util/List<Ljava/lang/String;>;"),
                        "LVTT signature for names, got " + info.signature().stringValue());
                check(info.startPc() >= 0 && info.startPc() + info.length() <= code.codeLength(),
                        "LVTT entry range within code");
            }
        }
        check(found, "LVTT describes generic local names");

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
