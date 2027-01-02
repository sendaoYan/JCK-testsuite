/*
 * @test
 * @summary JVMS 3.8: instance creation compiles to new/dup/invokespecial
 *          <init>; fields are accessed with getfield/putfield through symbolic
 *          constant-pool references; references are passed and returned with
 *          aload/areturn/ifnull.  The javac output is inspected with the
 *          ClassFile API and exercised at run time.
 * @modules jdk.compiler
 * @run main ClassInstanceCompilationTest
 */

import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.Instruction;
import java.lang.classfile.MethodModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.FieldInstruction;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.classfile.instruction.NewObjectInstruction;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class ClassInstanceCompilationTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final String SOURCE =
        "public class Spec38 {\n" +
        "    public int i;\n" +
        "    public Object create() { return new Object(); }\n" +
        "    public void setIt(int value) { i = value; }\n" +
        "    public int getIt() { return i; }\n" +
        "    public static class MyObj { }\n" +
        "    public MyObj example() { MyObj o = new MyObj(); return silly(o); }\n" +
        "    public MyObj silly(MyObj o) { if (o != null) { return o; } else { return o; } }\n" +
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

    static Instruction find(List<Instruction> ins, Opcode op) {
        for (Instruction i : ins) if (i.opcode() == op) return i;
        throw new AssertionError("no " + op + " in " + opcodes(ins));
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms38");
        try {
            Path src = dir.resolve("Spec38.java");
            Path out = dir.resolve("out");
            Files.createDirectories(out);
            Files.writeString(src, SOURCE);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null, "-d", out.toString(), src.toString());
            check(rc == 0, "Spec38 compiles (rc=" + rc + ")");

            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(out.resolve("Spec38.class")));

            // create(): new Object dup invokespecial <init> areturn.
            List<Instruction> create = instructions(cm, "create");
            check(opcodes(create).equals(List.of(Opcode.NEW, Opcode.DUP,
                            Opcode.INVOKESPECIAL, Opcode.ARETURN)),
                    "create() is new dup invokespecial areturn (got " + opcodes(create) + ")");
            NewObjectInstruction newObj = (NewObjectInstruction) find(create, Opcode.NEW);
            check(newObj.className().asInternalName().equals("java/lang/Object"),
                    "new targets java/lang/Object");
            InvokeInstruction init = (InvokeInstruction) find(create, Opcode.INVOKESPECIAL);
            check(init.owner().asInternalName().equals("java/lang/Object")
                    && init.name().stringValue().equals("<init>")
                    && init.type().stringValue().equals("()V"),
                    "invokespecial Methodref is java/lang/Object.<init>:()V (got "
                            + init.owner().asInternalName() + "." + init.name().stringValue()
                            + ":" + init.type().stringValue() + ")");

            // setIt(int): aload_0 iload_1 putfield i:I return.
            List<Instruction> setIt = instructions(cm, "setIt");
            check(opcodes(setIt).equals(List.of(Opcode.ALOAD_0, Opcode.ILOAD_1,
                            Opcode.PUTFIELD, Opcode.RETURN)),
                    "setIt is aload_0 iload_1 putfield return (got " + opcodes(setIt) + ")");
            FieldInstruction put = (FieldInstruction) find(setIt, Opcode.PUTFIELD);
            check(put.owner().asInternalName().equals("Spec38")
                    && put.name().stringValue().equals("i")
                    && put.type().stringValue().equals("I"),
                    "putfield Fieldref is Spec38.i:I (got " + put.owner().asInternalName()
                            + "." + put.name().stringValue() + ":" + put.type().stringValue() + ")");

            // getIt(): aload_0 getfield i:I ireturn.
            List<Instruction> getIt = instructions(cm, "getIt");
            check(opcodes(getIt).equals(List.of(Opcode.ALOAD_0, Opcode.GETFIELD,
                            Opcode.IRETURN)),
                    "getIt is aload_0 getfield ireturn (got " + opcodes(getIt) + ")");
            FieldInstruction get = (FieldInstruction) find(getIt, Opcode.GETFIELD);
            check(get.owner().asInternalName().equals("Spec38")
                    && get.name().stringValue().equals("i")
                    && get.type().stringValue().equals("I"),
                    "getfield Fieldref is Spec38.i:I");

            // example(): new MyObj dup invokespecial astore_1 aload_0 aload_1 invokevirtual areturn.
            List<Instruction> example = instructions(cm, "example");
            check(opcodes(example).equals(List.of(Opcode.NEW, Opcode.DUP,
                            Opcode.INVOKESPECIAL, Opcode.ASTORE_1, Opcode.ALOAD_0,
                            Opcode.ALOAD_1, Opcode.INVOKEVIRTUAL, Opcode.ARETURN)),
                    "example() creates MyObj and passes it to silly (got "
                            + opcodes(example) + ")");
            NewObjectInstruction newMy = (NewObjectInstruction) find(example, Opcode.NEW);
            check(newMy.className().asInternalName().equals("Spec38$MyObj"),
                    "new targets Spec38$MyObj");
            InvokeInstruction sillyCall = (InvokeInstruction) find(example, Opcode.INVOKEVIRTUAL);
            check(sillyCall.owner().asInternalName().equals("Spec38")
                    && sillyCall.name().stringValue().equals("silly")
                    && sillyCall.type().stringValue().equals("(LSpec38$MyObj;)LSpec38$MyObj;"),
                    "invokevirtual Methodref is Spec38.silly(LSpec38$MyObj;)LSpec38$MyObj; (got "
                            + sillyCall.owner().asInternalName() + "." + sillyCall.name().stringValue()
                            + ":" + sillyCall.type().stringValue() + ")");

            // silly(MyObj): aload_1 ifnull aload_1 areturn aload_1 areturn.
            List<Instruction> silly = instructions(cm, "silly");
            check(opcodes(silly).equals(List.of(Opcode.ALOAD_1, Opcode.IFNULL,
                            Opcode.ALOAD_1, Opcode.ARETURN, Opcode.ALOAD_1, Opcode.ARETURN)),
                    "silly uses aload_1 ifnull aload_1 areturn aload_1 areturn (got "
                            + opcodes(silly) + ")");

            // Runtime behavior.
            try (URLClassLoader cl = new URLClassLoader(
                    new URL[]{out.toUri().toURL()}, ClassInstanceCompilationTest.class.getClassLoader())) {
                Class<?> c = Class.forName("Spec38", true, cl);
                Object o = c.getDeclaredConstructor().newInstance();
                check(c.getMethod("create").invoke(o) != null, "create() returns a new Object");
                c.getMethod("setIt", int.class).invoke(o, 42);
                check(c.getMethod("getIt").invoke(o).equals(42), "setIt/getIt round-trip 42");
                Class<?> myObj = Class.forName("Spec38$MyObj", true, cl);
                Object mo = myObj.getDeclaredConstructor().newInstance();
                check(c.getMethod("silly", myObj).invoke(o, mo) == mo,
                        "silly(nonNull) returns the same reference");
                check(c.getMethod("silly", myObj).invoke(o, new Object[]{null}) == null,
                        "silly(null) returns null");
                check(c.getMethod("example").invoke(o) != null, "example() returns a MyObj");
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
