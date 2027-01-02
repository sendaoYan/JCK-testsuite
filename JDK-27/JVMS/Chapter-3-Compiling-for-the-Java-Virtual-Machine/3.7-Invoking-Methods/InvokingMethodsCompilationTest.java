/*
 * @test
 * @summary JVMS 3.7: an instance call compiles to aload_0 + arguments +
 *          invokevirtual with a symbolic Methodref; a static call compiles to
 *          arguments + invokestatic without this; super.m() compiles to
 *          invokespecial with the superclass Methodref; and a method handle
 *          call carries the actual argument and return types in the
 *          descriptor (invokeExact/invoke).
 * @modules jdk.compiler
 * @run main InvokingMethodsCompilationTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class InvokingMethodsCompilationTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "import java.lang.invoke.MethodHandle;\n" +
        "public class Spec37 {\n" +
        "    public int addTwo(int i, int j) { return i + j; }\n" +
        "    public static int addTwoStatic(int i, int j) { return i + j; }\n" +
        "    public int add12and13() { return addTwo(12, 13); }\n" +
        "    public static int add12and13Static() { return addTwoStatic(12, 13); }\n" +
        "    public static class Near { public int it; public int getItNear() { return it; } }\n" +
        "    public static class Far extends Near {\n" +
        "        public int getItFar() { return super.getItNear(); }\n" +
        "    }\n" +
        "    public static int mh(MethodHandle mh) throws Throwable { return (int) mh.invokeExact(3, 4); }\n" +
        "    public static int mhInvoke(MethodHandle mh) throws Throwable { return (int) mh.invoke(3, 4); }\n" +
        "}\n";

    static List<Instruction> instructions(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals(name)) continue;
            List<Instruction> list = new ArrayList<>();
            for (CodeElement ce : mm.code().orElseThrow()) {
                if (ce instanceof Instruction ins) list.add(ins);
            }
            return list;
        }
        throw new AssertionError("method not found: " + name);
    }

    static List<Opcode> opcodes(List<Instruction> ins) {
        List<Opcode> ops = new ArrayList<>();
        for (Instruction i : ins) ops.add(i.opcode());
        return ops;
    }

    static InvokeInstruction onlyInvoke(List<Instruction> ins, Opcode op) {
        InvokeInstruction found = null;
        for (Instruction i : ins) {
            if (i instanceof InvokeInstruction inv && i.opcode() == op) {
                if (found != null) throw new AssertionError("more than one " + op);
                found = inv;
            }
        }
        if (found == null) throw new AssertionError("no " + op + " in " + opcodes(ins));
        return found;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms37");
        try {
            Path src = dir.resolve("Spec37.java");
            Path out = dir.resolve("out");
            Files.createDirectories(out);
            Files.writeString(src, SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(), src.toString());
            check(rc == 0, "Spec37 compiles (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec37.class")));

            // Instance call: aload_0, bipush 12, bipush 13, invokevirtual addTwo(II)I, ireturn.
            List<Instruction> a = instructions(cm, "add12and13");
            check(opcodes(a).equals(List.of(Opcode.ALOAD_0, Opcode.BIPUSH, Opcode.BIPUSH,
                            Opcode.INVOKEVIRTUAL, Opcode.IRETURN)),
                    "add12and13 uses aload_0 bipush bipush invokevirtual ireturn (got "
                            + opcodes(a) + ")");
            InvokeInstruction iv = onlyInvoke(a, Opcode.INVOKEVIRTUAL);
            check(iv.owner().asInternalName().equals("Spec37")
                    && iv.name().stringValue().equals("addTwo")
                    && iv.type().stringValue().equals("(II)I"),
                    "invokevirtual Methodref is Spec37.addTwo:(II)I (got "
                            + iv.owner().asInternalName() + "." + iv.name().stringValue()
                            + ":" + iv.type().stringValue() + ")");

            // Static call: bipush, bipush, invokestatic addTwoStatic(II)I, ireturn.
            List<Instruction> s = instructions(cm, "add12and13Static");
            check(opcodes(s).equals(List.of(Opcode.BIPUSH, Opcode.BIPUSH,
                            Opcode.INVOKESTATIC, Opcode.IRETURN)),
                    "add12and13Static omits this and uses invokestatic (got " + opcodes(s) + ")");
            InvokeInstruction is = onlyInvoke(s, Opcode.INVOKESTATIC);
            check(is.owner().asInternalName().equals("Spec37")
                    && is.name().stringValue().equals("addTwoStatic")
                    && is.type().stringValue().equals("(II)I"),
                    "invokestatic Methodref is Spec37.addTwoStatic:(II)I");

            // super.getItNear(): aload_0, invokespecial Near.getItNear()I, ireturn.
            ClassModel farCm = ClassFile.of().parse(
                    Files.readAllBytes(out.resolve("Spec37$Far.class")));
            List<Instruction> f = instructions(farCm, "getItFar");
            check(opcodes(f).equals(List.of(Opcode.ALOAD_0, Opcode.INVOKESPECIAL,
                            Opcode.IRETURN)),
                    "super call uses aload_0 invokespecial ireturn (got " + opcodes(f) + ")");
            InvokeInstruction sp = onlyInvoke(f, Opcode.INVOKESPECIAL);
            check(sp.owner().asInternalName().equals("Spec37$Near")
                    && sp.name().stringValue().equals("getItNear")
                    && sp.type().stringValue().equals("()I"),
                    "invokespecial Methodref is Spec37$Near.getItNear:()I (got "
                            + sp.owner().asInternalName() + "." + sp.name().stringValue()
                            + ":" + sp.type().stringValue() + ")");

            // Method handle calls carry actual types in the descriptor.
            List<Instruction> m = instructions(cm, "mh");
            check(opcodes(m).equals(List.of(Opcode.ALOAD_0, Opcode.ICONST_3,
                            Opcode.ICONST_4, Opcode.INVOKEVIRTUAL, Opcode.IRETURN)),
                    "mh pushes handle and args then invokevirtual (got " + opcodes(m) + ")");
            InvokeInstruction mhInv = onlyInvoke(m, Opcode.INVOKEVIRTUAL);
            check(mhInv.owner().asInternalName().equals("java/lang/invoke/MethodHandle")
                    && mhInv.name().stringValue().equals("invokeExact")
                    && mhInv.type().stringValue().equals("(II)I"),
                    "invokeExact descriptor carries actual types (II)I (got "
                            + mhInv.type().stringValue() + ")");

            List<Instruction> mi = instructions(cm, "mhInvoke");
            InvokeInstruction mhInv2 = onlyInvoke(mi, Opcode.INVOKEVIRTUAL);
            check(mhInv2.owner().asInternalName().equals("java/lang/invoke/MethodHandle")
                    && mhInv2.name().stringValue().equals("invoke")
                    && mhInv2.type().stringValue().equals("(II)I"),
                    "invoke descriptor carries actual types (II)I (got "
                            + mhInv2.type().stringValue() + ")");

            // Runtime behavior.
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{out.toUri().toURL()}, InvokingMethodsCompilationTest.class.getClassLoader())) {
                Class<?> c = Class.forName("Spec37", true, cl);
                Object o = c.getDeclaredConstructor().newInstance();
                check(c.getMethod("add12and13").invoke(o).equals(25),
                        "add12and13() == 25");
                check(c.getMethod("add12and13Static").invoke(null).equals(25),
                        "add12and13Static() == 25");
                Class<?> far = Class.forName("Spec37$Far", true, cl);
                Object fo = far.getDeclaredConstructor().newInstance();
                check(far.getMethod("getItFar").invoke(fo).equals(0),
                        "Far.getItFar() invokes super method and returns 0");
                MethodHandle add = MethodHandles.lookup().findStatic(c, "addTwoStatic",
                        MethodType.methodType(int.class, int.class, int.class));
                check(c.getMethod("mh", MethodHandle.class).invoke(null, add).equals(7),
                        "mh.invokeExact(3,4) == 7");
                check(c.getMethod("mhInvoke", MethodHandle.class).invoke(null, add).equals(7),
                        "mh.invoke(3,4) == 7");
            }

            System.out.println("PASS (" + passed + " assertions)");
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
}
