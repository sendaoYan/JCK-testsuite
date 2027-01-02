/*
 * @test
 * @summary JVMS 3.14: a synchronized block compiles to aload/dup/astore/
 *          monitorenter ... aload/monitorexit/goto with an 'any' exception
 *          handler that re-exits the monitor and rethrows.  The javac output
 *          for onlyMe(Object f) has the exact instruction sequence and two
 *          catch-all exception table entries covering the protected block and
 *          the handler itself.
 * @modules jdk.compiler
 * @run main SynchronizedBlockHandlerTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.CodeModel;
import java.lang.classfile.Instruction;
import java.lang.classfile.Label;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.ExceptionCatch;
import java.lang.classfile.instruction.LabelTarget;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class SynchronizedBlockHandlerTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "public class Spec314 {\n" +
        "    void doSomething() { }\n" +
        "    void onlyMe(Object f) {\n" +
        "        synchronized (f) {\n" +
        "            doSomething();\n" +
        "        }\n" +
        "    }\n" +
        "}\n";

    static CodeModel codeOf(ClassModel cm, String name) {
        for (MethodModel mm : cm.methods()) {
            if (mm.methodName().stringValue().equals(name)) return mm.code().orElseThrow();
        }
        throw new AssertionError("method not found: " + name);
    }

    static List<Opcode> opcodes(CodeModel code) {
        List<Opcode> ops = new ArrayList<>();
        for (CodeElement ce : code) {
            if (ce instanceof Instruction ins) ops.add(ins.opcode());
        }
        return ops;
    }

    static Map<Label, Integer> positions(CodeModel code) {
        Map<Label, Integer> pos = new HashMap<>();
        int idx = 0;
        for (CodeElement ce : code) {
            if (ce instanceof LabelTarget lt) pos.put(lt.label(), idx);
            else if (ce instanceof Instruction) idx++;
        }
        return pos;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms314");
        try {
            Path src = dir.resolve("Spec314.java");
            Path out = dir.resolve("out");
            Files.createDirectories(out);
            Files.writeString(src, SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(), src.toString());
            check(rc == 0, "Spec314 compiles (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec314.class")));
            CodeModel code = codeOf(cm, "onlyMe");

            List<Opcode> expected = List.of(
                Opcode.ALOAD_1, Opcode.DUP, Opcode.ASTORE_2, Opcode.MONITORENTER,
                Opcode.ALOAD_0, Opcode.INVOKEVIRTUAL,
                Opcode.ALOAD_2, Opcode.MONITOREXIT, Opcode.GOTO,
                Opcode.ASTORE_3, Opcode.ALOAD_2, Opcode.MONITOREXIT,
                Opcode.ALOAD_3, Opcode.ATHROW, Opcode.RETURN);
            check(opcodes(code).equals(expected),
                    "onlyMe matches the synchronized block instruction sequence (got "
                            + opcodes(code) + ")");

            List<ExceptionCatch> handlers = code.exceptionHandlers();
            check(handlers.size() == 2,
                    "onlyMe has exactly 2 exception table entries (got " + handlers.size() + ")");
            Map<Label, Integer> pos = positions(code);
            for (int i = 0; i < handlers.size(); i++) {
                ExceptionCatch ec = handlers.get(i);
                check(ec.catchType().isEmpty(),
                        "exception table entry " + i + " has type any (catchType absent)");
            }
            ExceptionCatch h0 = handlers.get(0);
            check(pos.get(h0.tryStart()) == 4 && pos.get(h0.tryEnd()) == 8
                    && pos.get(h0.handler()) == 9,
                    "first entry covers instructions [4,8) and targets 9 (got "
                            + pos.get(h0.tryStart()) + "," + pos.get(h0.tryEnd())
                            + "," + pos.get(h0.handler()) + ")");
            ExceptionCatch h1 = handlers.get(1);
            check(pos.get(h1.tryStart()) == 9 && pos.get(h1.tryEnd()) == 12
                    && pos.get(h1.handler()) == 9,
                    "second entry covers handler [9,12) and targets 9 (got "
                            + pos.get(h1.tryStart()) + "," + pos.get(h1.tryEnd())
                            + "," + pos.get(h1.handler()) + ")");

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
