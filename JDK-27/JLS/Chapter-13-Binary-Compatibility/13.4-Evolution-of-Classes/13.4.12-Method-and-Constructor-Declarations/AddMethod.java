/*
 * @test
 * @summary JLS 13.4.12: adding a method to a class will not break compatibility
 *          with pre-existing binaries, even where the class could no longer be
 *          recompiled because an invocation previously referenced a method of a
 *          superclass with an incompatible type; the pre-existing binary keeps
 *          referencing the superclass method.
 * @modules jdk.compiler
 * @run main AddMethod
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;
import java.nio.file.Files;
import java.nio.file.Path;

public class AddMethod {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls13412-am");
        try {
            write(d, "A.java", "class A { int m(){ return 1; } }");
            write(d, "C.java", "class C extends A { }");
            write(d, "Client.java",
                    "public class Client { public static void main(String[] a){ System.out.println(new C().m()); } }");
            javac(d, "A.java", "C.java", "Client.java");

            String before = run(d, javaBin(), "-cp", ".", "Client");
            check(before.equals("exit=0\n1\n"), "pre-existing binary prints 1: " + before);

            // New C declares String m(), which is not compatible with A's int m():
            // the source for C can no longer be compiled.
            write(d, "C.java", "class C extends A { String m(){ return \"x\"; } }");
            javacFail(d, "C.java");

            // Simulate the binary of the changed C (as if produced by an older
            // compiler) by adding the incompatible method to the existing class.
            ClassFile cf = ClassFile.of();
            ClassModel cm = cf.parse(Files.readAllBytes(d.resolve("C.class")));
            byte[] patched = cf.build(cm.thisClass().asSymbol(), cb -> {
                cb.withVersion(cm.majorVersion(), cm.minorVersion());
                cb.withFlags(cm.flags().flagsMask());
                cm.superclass().ifPresent(cb::withSuperclass);
                cb.withInterfaces(cm.interfaces());
                for (var f : cm.fields()) cb.with(f);
                for (var m : cm.methods()) cb.with(m);
                cb.withMethod("m", MethodTypeDesc.of(ConstantDescs.CD_String),
                        ClassFile.ACC_PUBLIC,
                        mb -> mb.withCode(code -> code.ldc("x").areturn()));
            });
            boolean declaresIncompatible = cf.parse(patched).methods().stream()
                    .anyMatch(mm -> mm.methodName().stringValue().equals("m")
                            && mm.methodType().stringValue().equals("()Ljava/lang/String;"));
            check(declaresIncompatible, "patched C declares String m()");
            Files.write(d.resolve("C.class"), patched);

            String after = run(d, javaBin(), "-cp", ".", "Client");
            check(after.equals("exit=0\n1\n"),
                    "old Client still invokes A.m() and prints 1: " + after);
            System.out.println("PASS (" + passed + " assertions)");
        } finally {
            deleteRecursively(d);
        }
    }

    static String jdkHome() {
        String h = System.getProperty("java.home");
        java.io.File f = new java.io.File(h);
        return "jre".equals(f.getName()) ? f.getParent() : h;
    }
    static String javaBin() { return jdkHome() + "/bin/java"; }
    static String javacBin() { return jdkHome() + "/bin/javac"; }
    static void write(Path d, String name, String content) throws IOException {
        Path p = d.resolve(name);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.write(p, content.getBytes("UTF-8"));
    }
    static void javac(Path d, String... files) throws Exception {
        String[] c = new String[files.length + 5];
        c[0] = javacBin(); c[1] = "-cp"; c[2] = "."; c[3] = "-d"; c[4] = ".";
        System.arraycopy(files, 0, c, 5, files.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static void javacFail(Path d, String... files) throws Exception {
        String[] c = new String[files.length + 5];
        c[0] = javacBin(); c[1] = "-cp"; c[2] = "."; c[3] = "-d"; c[4] = ".";
        System.arraycopy(files, 0, c, 5, files.length);
        String out = run(d, c);
        if (out.startsWith("exit=0"))
            throw new AssertionError("javac unexpectedly succeeded:\n" + out);
    }
    static String run(Path d, String... cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(d.toFile());
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        final java.io.InputStream outIn = p.getInputStream();
        final java.io.InputStream errIn = p.getErrorStream();
        final StringBuilder outBuf = new StringBuilder();
        final StringBuilder errBuf = new StringBuilder();
        Thread outT = new Thread(new Runnable() {
            public void run() {
                try { outBuf.append(readAll(outIn)); } catch (IOException ignore) { }
            }
        });
        Thread errT = new Thread(new Runnable() {
            public void run() {
                try { errBuf.append(readAll(errIn)); } catch (IOException ignore) { }
            }
        });
        outT.start();
        errT.start();
        boolean finished = p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("subprocess timed out after 30s: "
                    + java.util.Arrays.toString(cmd));
        }
        outT.join(5000);
        errT.join(5000);
        String out = outBuf.toString();
        String err = errBuf.toString();
        int exit = p.exitValue();
        return exit == 0 ? "exit=" + exit + "\n" + out
                         : "exit=" + exit + "\n" + out + "\n" + err;
    }
    static String readAll(java.io.InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }
    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
