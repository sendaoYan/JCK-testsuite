/*
 * @test
 * @summary JVMS 4.7.12/4.7.13: a compiled method body carries a
 *          LineNumberTable attribute (mapping bytecode offsets to source lines)
 *          and a LocalVariableTable attribute (describing the live local
 *          variables).  The helper is compiled with -g; this test parses its
 *          class bytes and asserts every entry satisfies the JVMS 4.7.12/4.7.13
 *          constraints, and that a LocalVariableTable with start_pc equal to
 *          code_length or an index beyond max_locals is rejected with
 *          ClassFormatError.
 * @compile -g LineLocalVarHelper.java
 * @run main LineLocalVarTableTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.attribute.CodeAttribute;
import java.lang.classfile.attribute.LineNumberInfo;
import java.lang.classfile.attribute.LineNumberTableAttribute;
import java.lang.classfile.attribute.LocalVariableInfo;
import java.lang.classfile.attribute.LocalVariableTableAttribute;
import java.lang.classfile.Attributes;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LineLocalVarTableTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    // A minimal class with method m()V (code: return) and one LocalVariableTable
    // entry with the supplied fields.
    static byte[] lvtClass(int maxLocals, int startPc, int length,
                           String name, String desc, int index) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        u2(d, 11);
        utf8(d, "L");                     // #1
        u1(d, 7); u2(d, 1);               // #2 Class #1
        utf8(d, "java/lang/Object");      // #3
        u1(d, 7); u2(d, 3);               // #4 Class #3
        utf8(d, "m");                     // #5
        utf8(d, "()V");                   // #6
        utf8(d, "Code");                  // #7
        utf8(d, "LocalVariableTable");    // #8
        utf8(d, name);                    // #9
        utf8(d, desc);                    // #10
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, 0);                         // fields_count
        u2(d, 1);                         // methods_count
        u2(d, 0x0009); u2(d, 5); u2(d, 6); u2(d, 1); // public static m
        u2(d, 7);
        int lvtLen = 2 + 10;              // count + one entry
        u4(d, 13 + 6 + lvtLen);           // Code attribute length
        u2(d, 0); u2(d, maxLocals); u4(d, 1);
        u1(d, 0xB1);                      // return
        u2(d, 0);                         // exception_table_length
        u2(d, 1);                         // sub-attributes
        u2(d, 8); u4(d, lvtLen); u2(d, 1);
        u2(d, startPc); u2(d, length); u2(d, 9); u2(d, 10); u2(d, index);
        u2(d, 0);                         // class attributes_count
        return o.toByteArray();
    }

    static Throwable loadError(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("lvt");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                Class.forName(name, true, cl);
                return null;
            }
        } catch (Throwable t) {
            return t;
        } finally {
            deleteRecursively(dir);
        }
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }

    static boolean isUnqualifiedName(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '.' || c == ';' || c == '[' || c == '/') return false;
        }
        return true;
    }

    static boolean isFieldDescriptor(String d) {
        if (d == null || d.isEmpty()) return false;
        int i = 0;
        while (i < d.length() && d.charAt(i) == '[') i++;
        if (i >= d.length()) return false;
        char c = d.charAt(i);
        if ("BCDFIJSZ".indexOf(c) >= 0) return i == d.length() - 1;
        if (c == 'L') {
            int semi = d.indexOf(';', i + 1);
            return semi > i + 1 && semi == d.length() - 1;
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        byte[] b;
        try (InputStream in = ClassLoader.getSystemResourceAsStream("LineLocalVarHelper.class")) {
            if (in == null) throw new AssertionError("LineLocalVarHelper.class not found");
            b = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(b);
        MethodModel m = cm.methods().stream()
                .filter(x -> x.methodName().equalsString("compute")).findFirst().orElseThrow();
        CodeAttribute code = m.findAttribute(Attributes.code()).orElseThrow();

        // Instruction boundaries in the code array.
        Set<Integer> boundaries = new HashSet<>();
        int[] off = {0};
        code.forEach(e -> {
            if (e instanceof Instruction ins) {
                boundaries.add(off[0]);
                off[0] += ins.sizeInBytes();
            }
        });
        int codeLen = code.codeLength();
        check(off[0] == codeLen, "instruction sizes cover the code array");
        int maxLocals = code.maxLocals();

        LineNumberTableAttribute lnt = code.findAttribute(Attributes.lineNumberTable())
                .orElseThrow(() -> new AssertionError("no LineNumberTable attribute"));
        check(!lnt.lineNumbers().isEmpty(), "LineNumberTable has entries");
        for (LineNumberInfo li : lnt.lineNumbers()) {
            check(li.startPc() >= 0 && li.startPc() < codeLen,
                    "LineNumberTable start_pc in code array: " + li.startPc());
            check(boundaries.contains(li.startPc()),
                    "LineNumberTable start_pc is an instruction boundary: " + li.startPc());
            check(li.lineNumber() > 0, "LineNumberTable line_number positive: " + li.lineNumber());
        }

        LocalVariableTableAttribute lvt = code.findAttribute(Attributes.localVariableTable())
                .orElseThrow(() -> new AssertionError("no LocalVariableTable attribute"));
        check(!lvt.localVariables().isEmpty(), "LocalVariableTable has entries");
        Map<String, LocalVariableInfo> byName = new HashMap<>();
        for (LocalVariableInfo lv : lvt.localVariables()) {
            int start = lv.startPc();
            int end = start + lv.length();
            check(start >= 0 && start < codeLen && boundaries.contains(start),
                    "LocalVariableTable start_pc is an opcode index: " + start);
            check(end > start && end <= codeLen
                    && (end == codeLen || boundaries.contains(end)),
                    "LocalVariableTable start_pc + length valid: " + end);
            String name = lv.name().stringValue();
            String desc = lv.type().stringValue();
            check(isUnqualifiedName(name), "local name is unqualified: " + name);
            check(isFieldDescriptor(desc), "local descriptor is a field descriptor: " + desc);
            check(lv.slot() >= 0 && lv.slot() < maxLocals,
                    "local index within max_locals: " + lv.slot());
            int slots = (desc.equals("J") || desc.equals("D")) ? 2 : 1;
            check(lv.slot() + slots <= maxLocals,
                    "long/double local fits within max_locals: " + lv.slot());
            byName.put(name, lv);
        }
        // The helper's parameters a, b and local max are all described.
        for (String name : new String[]{"a", "b", "max"}) {
            LocalVariableInfo lv = byName.get(name);
            check(lv != null, "LocalVariableTable describes " + name);
            check("I".equals(lv.type().stringValue()), name + " descriptor is I");
        }
        check(byName.get("a").slot() == 0 && byName.get("b").slot() == 1
                && byName.get("max").slot() == 2,
                "locals a, b, max occupy slots 0, 1, 2");

        // Negative: start_pc == code_length is not a valid index into the code
        // array and is rejected with ClassFormatError (JVMS 4.7.13).
        check(loadError("L", lvtClass(1, 0, 1, "x", "I", 0)) == null,
                "valid LocalVariableTable class loads");
        Throwable t1 = loadError("L", lvtClass(1, 1, 0, "x", "I", 0));
        check(t1 instanceof ClassFormatError,
                "start_pc == code_length -> ClassFormatError, got " + t1);
        // Negative: index >= max_locals is not a valid local variable index.
        Throwable t2 = loadError("L", lvtClass(1, 0, 1, "x", "I", 1));
        check(t2 instanceof ClassFormatError,
                "index >= max_locals -> ClassFormatError, got " + t2);
        // Negative: a long local at max_locals - 1 needs two slots.
        Throwable t3 = loadError("L", lvtClass(1, 0, 1, "x", "J", 0));
        check(t3 instanceof ClassFormatError,
                "long local overruns max_locals -> ClassFormatError, got " + t3);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
