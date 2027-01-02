/*
 * @test
 * @summary JLS 13.1: the binary representation of a module declaration must record the
 *          module name and whether it is open, each requires directive (with
 *          transitive and static flags), each exports and opens directive (with
 *          qualifiers), each uses directive and each provides directive; these
 *          are recovered from the compiled module-info class.
 * @modules jdk.compiler
 * @run main ModuleInfoAttributes
 */

import java.lang.module.ModuleDescriptor;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModuleInfoAttributes {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls131-mod");
        try {
            write(d, "m/module-info.java",
                    "module m {\n"
                    + "    requires transitive java.logging;\n"
                    + "    requires static java.sql;\n"
                    + "    exports p;\n"
                    + "    opens q to java.base;\n"
                    + "    uses p.S;\n"
                    + "    provides p.S with p.Impl;\n"
                    + "}");
            write(d, "m/p/S.java", "package p; public interface S { }");
            write(d, "m/p/Impl.java",
                    "package p; public class Impl implements S { public Impl() { } }");
            write(d, "m/q/Q.java", "package q; public class Q { }");
            javacArgs(d, "-d", "outm", "m/module-info.java", "m/p/S.java",
                    "m/p/Impl.java", "m/q/Q.java");

            write(d, "o/module-info.java", "open module o { exports r; }");
            write(d, "o/r/R.java", "package r; public class R { }");
            javacArgs(d, "-d", "outo", "o/module-info.java", "o/r/R.java");

            ModuleDescriptor md = ModuleDescriptor.read(
                    Files.newInputStream(d.resolve("outm/module-info.class")));
            check(md.name().equals("m"), "module name: " + md.name());
            check(!md.isOpen(), "normal module is not open");

            boolean logging = false, sql = false;
            for (ModuleDescriptor.Requires req : md.requires()) {
                if (req.name().equals("java.logging")) {
                    logging = true;
                    check(req.modifiers().contains(ModuleDescriptor.Requires.Modifier.TRANSITIVE),
                            "requires transitive java.logging: " + req.modifiers());
                }
                if (req.name().equals("java.sql")) {
                    sql = true;
                    check(req.modifiers().contains(ModuleDescriptor.Requires.Modifier.STATIC),
                            "requires static java.sql: " + req.modifiers());
                }
            }
            check(logging, "requires java.logging is recorded");
            check(sql, "requires java.sql is recorded");

            boolean exportsP = false;
            for (ModuleDescriptor.Exports ex : md.exports()) {
                if (ex.source().equals("p") && ex.targets().isEmpty()) exportsP = true;
            }
            check(md.exports().size() == 1 && exportsP,
                    "exports p recorded: " + md.exports());
            boolean opensQ = false;
            for (ModuleDescriptor.Opens op : md.opens()) {
                if (op.source().equals("q") && op.targets().contains("java.base")) opensQ = true;
            }
            check(md.opens().size() == 1 && opensQ,
                    "opens q to java.base recorded: " + md.opens());
            check(md.uses().contains("p.S"), "uses p.S recorded: " + md.uses());
            boolean providesS = false;
            for (ModuleDescriptor.Provides pr : md.provides()) {
                if (pr.service().equals("p.S") && pr.providers().contains("p.Impl")) providesS = true;
            }
            check(md.provides().size() == 1 && providesS,
                    "provides p.S with p.Impl recorded: " + md.provides());

            ModuleDescriptor od = ModuleDescriptor.read(
                    Files.newInputStream(d.resolve("outo/module-info.class")));
            check(od.name().equals("o"), "open module name: " + od.name());
            check(od.isOpen(), "open module is recorded as open");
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
}
