/*
 * @test
 * @summary JVMS 2.5.5: the run-time constant pool is derived from the class
 *          file's constant pool when a class is created.  This class's
 *          constant pool contains CONSTANT_String entries, and an ldc of the
 *          same string from another class resolves to the same interned
 *          String instance as the literal; class literals and Class.forName
 *          resolve to the same Class object.
 * @compile RunTimeConstantPoolLdc.jasm
 * @run main RunTimeConstantPoolInterning
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.ConstantPool;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.constantpool.StringEntry;

public class RunTimeConstantPoolInterning {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        // A string literal is interned and shared with intern().
        String lit = "abc";
        check(lit == "abc", "string literal is canonical");
        check(lit == lit.intern(), "intern() returns the same instance");

        // JVMS 2.5.5: class creation constructs the run-time constant pool
        // from the class file's constant pool, which contains CONSTANT_String.
        byte[] self;
        try (InputStream in = RunTimeConstantPoolInterning.class
                .getResourceAsStream("RunTimeConstantPoolInterning.class")) {
            self = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(self);
        ConstantPool cp = cm.constantPool();
        boolean hasStringEntry = false;
        for (PoolEntry e : cp) {
            if (e instanceof StringEntry se && "abc".equals(se.stringValue())) {
                hasStringEntry = true;
            }
        }
        check(hasStringEntry, "constant pool contains CONSTANT_String \"abc\"");

        // ldc of a CONSTANT_String resolves to the same interned instance as
        // the Java literal.
        Class<?> ldcClass = Class.forName("RunTimeConstantPoolLdc");
        String fromLdc = (String) ldcClass.getMethod("abc").invoke(null);
        check(fromLdc == lit, "ldc string constant resolves to the same interned String");

        // A class literal and Class.forName resolve to the same Class object.
        check(String.class == Class.forName("java.lang.String"),
                "class literal and Class.forName denote the same Class");
        check(int[].class == Class.forName("[I"),
                "array class literal and Class.forName denote the same Class");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
