/*
 * @test
 * @summary JVMS 5.3.1: the bootstrap class loader initiates loading of classes
 *          referenced from classes it defined.  With BootA on the boot class
 *          path, (1) BootA is defined by the bootstrap loader (null loader),
 *          (2) repeated loading through different loaders returns the same
 *          Class object (already recorded as an initiating loader),
 *          (3) Class.forName with the bootstrap loader throws
 *          ClassNotFoundException for a missing class, and (4) a missing
 *          dependency BootB fails at the point of use with
 *          NoClassDefFoundError.
 * @modules jdk.compiler
 * @run main BootstrapClassLoaderLoading
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class BootstrapClassLoaderLoading {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String javaBin() { return System.getProperty("java.home") + "/bin/java"; }
    static String javacBin() { return System.getProperty("java.home") + "/bin/javac"; }

    static void javac(Path dir, String... files) throws Exception {
        String[] cmd = new String[files.length + 1];
        cmd[0] = javacBin();
        System.arraycopy(files, 0, cmd, 1, files.length);
        Process p = new ProcessBuilder(cmd).directory(dir.toFile())
            .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        if (!p.waitFor(30, TimeUnit.SECONDS)) { p.destroyForcibly(); throw new AssertionError("child did not exit"); }
        if (p.exitValue() != 0) throw new AssertionError("javac failed: " + out);
    }

    static final class RunResult {
        final int exit;
        final String out;
        RunResult(int exit, String out) { this.exit = exit; this.out = out; }
    }

    static RunResult runBoot(Path dir, String mainClass) throws Exception {
        Process p = new ProcessBuilder(javaBin(),
                "-Xbootclasspath/a:" + dir.toString(), mainClass, dir.toString())
            .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes());
        if (!p.waitFor(30, TimeUnit.SECONDS)) { p.destroyForcibly(); throw new AssertionError("child did not exit"); }
        return new RunResult(p.exitValue(), out);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("bootloader");
        try {
            String bootASrc = String.join("\n",
                "import java.net.URL;",
                "import java.net.URLClassLoader;",
                "public class BootA {",
                "    public static void main(String[] args) throws Exception {",
                "        System.out.println(\"BOOT_A_START\");",
                "        System.out.println(\"LOADER_NULL=\" + (BootA.class.getClassLoader() == null));",
                "        System.out.println(\"SAME=\" + (Class.forName(\"BootA\") == BootA.class));",
                "        URL u = new java.io.File(args[0]).toURI().toURL();",
                "        try (URLClassLoader l1 = new URLClassLoader(new URL[]{u}, null);",
                "             URLClassLoader l2 = new URLClassLoader(new URL[]{u}, null)) {",
                "            Class<?> c1 = l1.loadClass(\"BootA\");",
                "            Class<?> c2 = l2.loadClass(\"BootA\");",
                "            System.out.println(\"SAME_CLASS=\" + (c1 == c2 && c1 == BootA.class));",
                "            System.out.println(\"DEFINING_NULL=\" + (c1.getClassLoader() == null));",
                "        }",
                "        try {",
                "            Class.forName(\"BootB\", false, null);",
                "            System.out.println(\"UNEXPECTED_FORNAME\");",
                "        } catch (ClassNotFoundException e) {",
                "            System.out.println(\"CNFE_DIRECT=true\");",
                "        }",
                "        System.out.println(\"BEFORE_USE\");",
                "        try {",
                "            new BootB();",
                "            System.out.println(\"UNEXPECTED_SUCCESS\");",
                "        } catch (NoClassDefFoundError e) {",
                "            System.out.println(\"CAUGHT_NCDFE\");",
                "        }",
                "    }",
                "}");
            Files.writeString(dir.resolve("BootA.java"), bootASrc);
            Files.writeString(dir.resolve("BootB.java"), "public class BootB {}");
            javac(dir, "BootA.java", "BootB.java");

            // Remove the dependency that the bootstrap loader would have to find.
            Files.delete(dir.resolve("BootB.class"));

            RunResult r = runBoot(dir, "BootA");
            check(r.out.contains("BOOT_A_START"), "BootA main started (out=" + r.out + ")");
            check(r.out.contains("LOADER_NULL=true"),
                    "BootA is defined by the bootstrap loader (out=" + r.out + ")");
            check(r.out.contains("SAME=true"),
                    "Class.forName returns the already recorded bootstrap class");
            check(r.out.contains("SAME_CLASS=true"),
                    "different initiators reuse the bootstrap-defined class");
            check(r.out.contains("DEFINING_NULL=true"),
                    "class loaded through child loaders is still bootstrap-defined");
            check(r.out.contains("CNFE_DIRECT=true"),
                    "bootstrap loader throws ClassNotFoundException for a missing class");
            int before = r.out.indexOf("BEFORE_USE");
            int caught = r.out.indexOf("CAUGHT_NCDFE");
            check(before >= 0 && caught > before,
                    "missing dependency fails at new BootB() with NoClassDefFoundError, "
                            + "after BootA started (out=" + r.out + ")");
            check(!r.out.contains("UNEXPECTED_SUCCESS"),
                    "missing dependency was not silently loaded");
            check(r.exit == 0, "BootA exited normally (exit=" + r.exit
                    + ", out=" + r.out + ")");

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
