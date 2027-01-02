/*
 * @test
 * @summary JLS 13.5.5: the effects of changes to the type parameters of an
 *          interface are the same as those of analogous changes to the type
 *          parameters of a class. Renaming a type parameter has no effect on
 *          pre-existing binaries; changing its first bound changes the erasure
 *          of members using it, so an old binary can fail with
 *          NoSuchMethodError.
 * @modules jdk.compiler
 * @run main RenameInterfaceTypeParameter
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class RenameInterfaceTypeParameter {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls1355-ritp");
        try {
            // Renaming a type parameter: pre-existing binary keeps working.
            Path s1 = Files.createDirectories(d.resolve("rename"));
            write(s1, "I.java", "interface I<T> { T get(); }");
            write(s1, "C.java",
                    "class C implements I<String> { public String get(){ return \"x\"; } }");
            write(s1, "Client.java",
                    "public class Client { public static void main(String[] a){ I<String> i = new C(); System.out.println(i.get()); } }");
            javac(s1, "I.java", "C.java", "Client.java");
            write(s1, "I.java", "interface I<U> { U get(); }");
            javac(s1, "I.java");
            String out1 = run(s1, javaBin(), "-cp", ".", "Client");
            check(out1.equals("exit=0\nx\n"), "renaming a type parameter keeps binary compatible: " + out1);

            // Changing the first bound changes the erasure of the member type.
            Path s2 = Files.createDirectories(d.resolve("bound"));
            write(s2, "I.java", "interface I<T extends Number> { T id(T x); }");
            write(s2, "C.java",
                    "class C implements I<Integer> { public Integer id(Integer x) { return x; } }");
            write(s2, "Client.java",
                    "public class Client { public static void main(String[] a){ I<Integer> i = new C(); System.out.println(i.id(7)); } }");
            javac(s2, "I.java", "C.java", "Client.java");
            String before = run(s2, javaBin(), "-cp", ".", "Client");
            check(before.equals("exit=0\n7\n"), "before bound change: " + before);
            write(s2, "I.java", "interface I<T extends Object> { T id(T x); }");
            javac(s2, "I.java");
            String after = run(s2, javaBin(), "-cp", ".", "Client");
            check(!after.startsWith("exit=0"), "bound change breaks old binary: " + after);
            check(after.contains("NoSuchMethodError"), "output contains NoSuchMethodError: " + after);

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
