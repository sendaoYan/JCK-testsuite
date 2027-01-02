/*
 * @test
 * @summary JVMS 3.6: instance method arguments are received in local variables
 *          1..n (local 0 holds this), static method arguments in local
 *          variables 0..n-1.  addTwo uses iload_1/iload_2, addTwoStatic uses
 *          iload_0/iload_1, and an instance method (long, int, double) reads
 *          its arguments from slots 1, 3 and 4.
 * @modules jdk.compiler
 * @run main ReceivingArgumentsTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.TypeKind;
import java.lang.classfile.instruction.LoadInstruction;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class ReceivingArgumentsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "public class Spec36 {\n" +
        "    public int addTwo(int i, int j) { return i + j; }\n" +
        "    public static int addTwoStatic(int i, int j) { return i + j; }\n" +
        "    public int mixed(long a, int b, double c) { return (int) (a + b + c); }\n" +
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

    static List<String> loads(List<Instruction> ins) {
        List<String> result = new ArrayList<>();
        for (Instruction i : ins) {
            if (i instanceof LoadInstruction l) {
                result.add(l.typeKind() + "@" + l.slot());
            }
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms36");
        try {
            Path src = dir.resolve("Spec36.java");
            Path out = dir.resolve("out");
            Files.createDirectories(out);
            Files.writeString(src, SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(), src.toString());
            check(rc == 0, "Spec36 compiles (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec36.class")));

            List<Instruction> inst = instructions(cm, "addTwo");
            check(opcodes(inst).equals(List.of(Opcode.ILOAD_1, Opcode.ILOAD_2,
                            Opcode.IADD, Opcode.IRETURN)),
                    "addTwo is iload_1 iload_2 iadd ireturn (got " + opcodes(inst) + ")");
            check(loads(inst).equals(List.of("INT@1", "INT@2")),
                    "instance arguments arrive in locals 1 and 2 (got " + loads(inst) + ")");

            List<Instruction> stat = instructions(cm, "addTwoStatic");
            check(opcodes(stat).equals(List.of(Opcode.ILOAD_0, Opcode.ILOAD_1,
                            Opcode.IADD, Opcode.IRETURN)),
                    "addTwoStatic is iload_0 iload_1 iadd ireturn (got " + opcodes(stat) + ")");
            check(loads(stat).equals(List.of("INT@0", "INT@1")),
                    "static arguments arrive in locals 0 and 1 (got " + loads(stat) + ")");

            List<Instruction> mixed = instructions(cm, "mixed");
            check(loads(mixed).equals(List.of("LONG@1", "INT@3", "DOUBLE@4")),
                    "mixed(long,int,double) reads locals 1, 3, 4 (got " + loads(mixed) + ")");
            check(mixed.stream().anyMatch(i -> i.opcode() == Opcode.DLOAD),
                    "double argument in local 4 is loaded with dload 4");

            // Runtime verification of the argument passing.
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{out.toUri().toURL()}, ReceivingArgumentsTest.class.getClassLoader())) {
                Class<?> c = Class.forName("Spec36", true, cl);
                Object o = c.getDeclaredConstructor().newInstance();
                check(c.getMethod("addTwo", int.class, int.class).invoke(o, 2, 3).equals(5),
                        "addTwo(2,3) == 5");
                check(c.getMethod("addTwoStatic", int.class, int.class).invoke(null, 4, 6).equals(10),
                        "addTwoStatic(4,6) == 10");
                check(c.getMethod("mixed", long.class, int.class, double.class)
                        .invoke(o, 10L, 3, 2.5).equals(15),
                        "mixed(10L,3,2.5) == 15");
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
