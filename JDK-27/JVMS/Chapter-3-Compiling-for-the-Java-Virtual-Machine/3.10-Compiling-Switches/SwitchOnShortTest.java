/*
 * @test
 * @summary JVMS 3.10: tableswitch and lookupswitch operate only on int data.
 *          A switch whose expression has type short is promoted to int and
 *          compiles to exactly the same Java Virtual Machine instructions as
 *          the equivalent int switch (both tableswitch and lookupswitch
 *          forms); values outside the case range including MIN/MAX values
 *          take the default target.
 * @modules jdk.compiler
 * @run main SwitchOnShortTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.LookupSwitchInstruction;
import java.lang.classfile.instruction.SwitchCase;
import java.lang.classfile.instruction.TableSwitchInstruction;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class SwitchOnShortTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "public class Spec310 {\n" +
        "    public int chooseNear(int i) { switch (i) {\n" +
        "        case 0: return 0; case 1: return 1; case 2: return 2; default: return -1; } }\n" +
        "    public int chooseNearShort(short s) { switch (s) {\n" +
        "        case 0: return 0; case 1: return 1; case 2: return 2; default: return -1; } }\n" +
        "    public int chooseFar(int i) { switch (i) {\n" +
        "        case -100: return -1; case 0: return 0; case 100: return 1; default: return -2; } }\n" +
        "    public int chooseFarShort(short s) { switch (s) {\n" +
        "        case -100: return -1; case 0: return 0; case 100: return 1; default: return -2; } }\n" +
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

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms310");
        try {
            Path src = dir.resolve("Spec310.java");
            Path out = dir.resolve("out");
            Files.createDirectories(out);
            Files.writeString(src, SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(), src.toString());
            check(rc == 0, "Spec310 compiles (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec310.class")));

            // Dense switches: int and short compile to identical instructions.
            List<Instruction> nearInt = instructions(cm, "chooseNear");
            List<Instruction> nearShort = instructions(cm, "chooseNearShort");
            check(opcodes(nearInt).equals(opcodes(nearShort)),
                    "short dense switch compiles like int dense switch (int="
                            + opcodes(nearInt) + ", short=" + opcodes(nearShort) + ")");
            TableSwitchInstruction table = null;
            for (Instruction i : nearShort) {
                if (i instanceof TableSwitchInstruction ts) table = ts;
            }
            check(table != null && table.lowValue() == 0 && table.highValue() == 2,
                    "chooseNearShort uses tableswitch 0 to 2");

            // Sparse switches: int and short compile to identical instructions.
            List<Instruction> farInt = instructions(cm, "chooseFar");
            List<Instruction> farShort = instructions(cm, "chooseFarShort");
            check(opcodes(farInt).equals(opcodes(farShort)),
                    "short sparse switch compiles like int sparse switch");
            LookupSwitchInstruction lookup = null;
            for (Instruction i : farShort) {
                if (i instanceof LookupSwitchInstruction ls) lookup = ls;
            }
            check(lookup != null, "chooseFarShort uses lookupswitch");
            List<Integer> keys = new ArrayList<>();
            for (SwitchCase sc : lookup.cases()) keys.add(sc.caseValue());
            check(keys.equals(List.of(-100, 0, 100)),
                    "lookupswitch keys sorted -100, 0, 100 (got " + keys + ")");

            // Runtime: boundary values take the default target.
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{out.toUri().toURL()}, SwitchOnShortTest.class.getClassLoader())) {
                Class<?> c = Class.forName("Spec310", true, cl);
                Object o = c.getDeclaredConstructor().newInstance();
                var near = c.getMethod("chooseNear", int.class);
                check(near.invoke(o, 0).equals(0) && near.invoke(o, 1).equals(1)
                        && near.invoke(o, 2).equals(2), "chooseNear cases 0,1,2");
                check(near.invoke(o, -1).equals(-1), "chooseNear(-1) default");
                check(near.invoke(o, Integer.MIN_VALUE).equals(-1),
                        "chooseNear(Integer.MIN_VALUE) default");
                check(near.invoke(o, Integer.MAX_VALUE).equals(-1),
                        "chooseNear(Integer.MAX_VALUE) default");

                var nearS = c.getMethod("chooseNearShort", short.class);
                check(nearS.invoke(o, (short) 0).equals(0)
                        && nearS.invoke(o, (short) 2).equals(2), "chooseNearShort cases");
                check(nearS.invoke(o, (short) -1).equals(-1), "chooseNearShort(-1) default");
                check(nearS.invoke(o, Short.MIN_VALUE).equals(-1),
                        "chooseNearShort(Short.MIN_VALUE) default");
                check(nearS.invoke(o, Short.MAX_VALUE).equals(-1),
                        "chooseNearShort(Short.MAX_VALUE) default");

                var farS = c.getMethod("chooseFarShort", short.class);
                check(farS.invoke(o, (short) -100).equals(-1)
                        && farS.invoke(o, (short) 0).equals(0)
                        && farS.invoke(o, (short) 100).equals(1), "chooseFarShort cases");
                check(farS.invoke(o, (short) -1).equals(-2)
                        && farS.invoke(o, Short.MIN_VALUE).equals(-2)
                        && farS.invoke(o, Short.MAX_VALUE).equals(-2),
                        "chooseFarShort out-of-range values take default");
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
