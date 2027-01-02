/*
 * @test
 * @summary JLS 13.3: changing a module that did not export a package to export it does not
 *          break compatibility with pre-existing binaries, but may prevent the
 *          program from starting, since a module that reads the module may also
 *          read some other module that exports a package with the same name.
 * @modules jdk.compiler
 * @run main ModuleExportAddedSplitPackageMayPreventStartup
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModuleExportAddedSplitPackageMayPreventStartup {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls133-expsp");
        try {
            String sep = java.io.File.pathSeparator;
            write(d, "m1x/module-info.java", "module m1x { }");
            write(d, "m1x/p/A.java",
                    "package p; public class A { public static String s() { return \"A\"; } }");
            write(d, "m2x/module-info.java", "module m2x { exports p; }");
            write(d, "m2x/p/C.java",
                    "package p; public class C { public static String s() { return \"C\"; } }");
            write(d, "cx/module-info.java",
                    "open module cx { requires m1x; requires m2x; }");
            write(d, "cx/cpkg/Client.java",
                    "package cpkg; public class Client { public static void main(String[] a) {"
                    + " System.out.println(p.C.s()); } }");
            javacArgs(d, "-d", "o1", "m1x/module-info.java", "m1x/p/A.java");
            javacArgs(d, "-d", "o2", "m2x/module-info.java", "m2x/p/C.java");
            javacArgs(d, "-p", "o1" + sep + "o2", "-d", "oc",
                    "cx/module-info.java", "cx/cpkg/Client.java");

            // Before m1x exports p, only m2x exports package p to cx, so the
            // layer resolves and the program starts normally.
            String before = runInChildLayer(d);
            check(before.equals("C" + System.lineSeparator()), "before: program starts and prints C: " + before);

            // Change m1x to also export package p; recompile only m1x.
            write(d, "m1x/module-info.java", "module m1x { exports p; }");
            javacArgs(d, "-d", "o1", "m1x/module-info.java", "m1x/p/A.java");
            boolean failed = false;
            String message = "";
            try {
                runInChildLayer(d);
            } catch (java.lang.module.ResolutionException expected) {
                failed = true;
                message = expected.getMessage();
            }
            check(failed, "after m1x exports p: resolving module cx fails because m1x and m2x both export package p to cx");
            check(message != null && message.contains("export package p"),
                    "ResolutionException message: " + message);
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
    static void javacArgs(Path d, String... args) throws Exception {
        String[] c = new String[args.length + 1];
        c[0] = javacBin();
        System.arraycopy(args, 0, c, 1, args.length);
        String out = run(d, c);
        if (!out.startsWith("exit=0")) throw new AssertionError("javac failed:\n" + out);
    }
    static String run(Path d, String... cmd) throws Exception {
        // Keep stdout separate from stderr: launcher notices on stderr must not
        // satisfy stdout assertions; drop JAVA_TOOL_OPTIONS/_JAVA_OPTIONS so
        // child behaviour is host-independent.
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
        boolean finished = p.waitFor(60, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            throw new AssertionError("subprocess timed out after 60s: "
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

    static String runInChildLayer(Path d) throws Exception {
        java.lang.module.ModuleFinder finder = java.lang.module.ModuleFinder.of(
                d.resolve("o1"), d.resolve("o2"), d.resolve("oc"));
        java.lang.module.Configuration cfg = java.lang.module.Configuration.resolve(
                finder, java.util.List.of(java.lang.ModuleLayer.boot().configuration()),
                java.lang.module.ModuleFinder.of(), java.util.Set.of("cx"));
        java.lang.ModuleLayer layer = java.lang.ModuleLayer.boot()
                .defineModulesWithManyLoaders(cfg,
                        ModuleExportAddedSplitPackageMayPreventStartup.class.getClassLoader());
        Class<?> client = layer.findLoader("cx").loadClass("cpkg.Client");
        java.lang.reflect.Method main = client.getMethod("main", String[].class);
        main.setAccessible(true);
        java.io.PrintStream old = System.out;
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(baos));
        try {
            main.invoke(null, (Object) new String[0]);
        } finally {
            System.setOut(old);
        }
        return baos.toString();
    }
}
