/*
 * @test
 * @summary JLS 1.5.1: implementations disable preview features at both compile
 *          time and run time unless explicitly enabled; a reference to a
 *          preview language feature or to a class compiled with preview features
 *          is a compile-time error when preview is disabled, and a class file
 *          with preview features cannot be run without --enable-preview.
 * @modules jdk.compiler
 * @run main PreviewFeatureRestrictions
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class PreviewFeatureRestrictions {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls151-preview");
        try {
            // P uses a preview language feature: primitive type pattern in instanceof.
            String pSrc =
                "public class P {\n" +
                "    public static void main(String[] a) { System.out.println(\"P\"); }\n" +
                "    static int m(Object o) {\n" +
                "        if (o instanceof int i) return i;\n" +
                "        return 0;\n" +
                "    }\n" +
                "}\n";
            Files.writeString(d.resolve("P.java"), pSrc);

            // (a) preview disabled: the preview language feature is a compile-time error.
            String a = run(d, javacBin(), "-XDrawDiagnostics",
                    "-J-Duser.language=en", "-J-Duser.country=US", "-d", "noPv", "P.java");
            check(a.startsWith("exit=1"), "preview disabled must fail: " + a);
            check(a.contains("compiler.err.preview.feature.disabled.plural"),
                    "expected preview.feature.disabled.plural: " + a);
            check(a.contains("primitive.patterns"),
                    "expected primitive patterns feature name: " + a);

            // (b) preview enabled: compiles, with a preview warning under -Xlint:preview.
            String b = run(d, javacBin(), "-XDrawDiagnostics",
                    "-J-Duser.language=en", "-J-Duser.country=US",
                    "--enable-preview", "-source", "27", "-Xlint:preview",
                    "-d", "pv", "P.java");
            check(b.startsWith("exit=0"), "preview enabled must compile: " + b);
            check(b.contains("compiler.warn.preview.feature.use.plural"),
                    "expected preview use warning: " + b);

            // Ref references P, a class declared using a preview language feature.
            String refSrc =
                "public class Ref {\n" +
                "    static int r() { return P.m(42); }\n" +
                "}\n";
            Files.writeString(d.resolve("Ref.java"), refSrc);

            // (c) preview disabled: referencing the preview class is an error.
            String c = run(d, javacBin(), "-XDrawDiagnostics",
                    "-J-Duser.language=en", "-J-Duser.country=US",
                    "-cp", "pv", "-d", "refNoPv", "Ref.java");
            check(c.startsWith("exit=1"), "reference with preview disabled must fail: " + c);
            check(c.contains("compiler.err.preview.feature.disabled.classfile"),
                    "expected preview.feature.disabled.classfile: " + c);

            // (d) preview enabled: reference compiles, with a preview warning
            //     (javac reports preview warnings under -Xlint:preview).
            String e = run(d, javacBin(), "-XDrawDiagnostics",
                    "-J-Duser.language=en", "-J-Duser.country=US",
                    "--enable-preview", "-source", "27", "-Xlint:preview",
                    "-cp", "pv", "-d", "refPv", "Ref.java");
            check(e.startsWith("exit=0"), "reference with preview enabled must compile: " + e);
            check(e.contains("compiler.warn.preview.feature.use.classfile"),
                    "expected preview classfile warning: " + e);

            // Run-time: a preview class cannot be run without --enable-preview.
            String r1 = run(d, javaBin(), "-cp", "pv", "P");
            check(!r1.startsWith("exit=0"), "running preview class without preview must fail: " + r1);
            check(r1.contains("Preview features are not enabled") || r1.contains("UnsupportedClassVersionError"),
                    "expected preview runtime rejection: " + r1);
            String r2 = run(d, javaBin(), "--enable-preview", "-cp", "pv", "P");
            check(r2.equals("exit=0\nP\n"), "running preview class with preview: " + r2);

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

    static String run(Path d, String... cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd).directory(d.toFile());
        pb.environment().remove("JAVA_TOOL_OPTIONS");
        pb.environment().remove("_JAVA_OPTIONS");
        Process p = pb.start();
        StringBuilder outBuf = new StringBuilder();
        StringBuilder errBuf = new StringBuilder();
        Thread outT = new Thread(() -> { try { outBuf.append(readAll(p.getInputStream())); } catch (IOException ignore) { } });
        Thread errT = new Thread(() -> { try { errBuf.append(readAll(p.getErrorStream())); } catch (IOException ignore) { } });
        outT.start();
        errT.start();
        if (!p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new AssertionError("subprocess timed out: " + java.util.Arrays.toString(cmd));
        }
        outT.join(5000);
        errT.join(5000);
        int exit = p.exitValue();
        return "exit=" + exit + "\n" + outBuf + errBuf;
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
