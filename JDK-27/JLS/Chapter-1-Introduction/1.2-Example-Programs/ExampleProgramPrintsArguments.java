/*
 * @test
 * @summary JLS 1.2: the example program class Test prints its command-line
 *          arguments separated by spaces; running it with the arguments
 *          "Hello," and "world." produces the output "Hello, world.".
 * @modules jdk.compiler
 * @run main ExampleProgramPrintsArguments
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExampleProgramPrintsArguments {
    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("jls12-example");
        try {
            // Verbatim from JLS 1.2, stored in Test.java.
            String src =
                "class Test {\n" +
                "    public static void main(String[] args) {\n" +
                "        for (int i = 0; i < args.length; i++)\n" +
                "            System.out.print(i == 0 ? args[i] : \" \" + args[i]);\n" +
                "        System.out.println();\n" +
                "    }\n" +
                "}\n";
            Files.writeString(d.resolve("Test.java"), src);

            String c = run(d, javacBin(), "-d", ".", "Test.java");
            if (!c.equals("exit=0\n")) throw new AssertionError("javac failed: " + c);

            String out = run(d, javaBin(), "-cp", ".", "Test", "Hello,", "world.");
            if (!out.equals("exit=0\nHello, world.\n"))
                throw new AssertionError("unexpected output: [" + out + "]");
            System.out.println("PASS");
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
        return exit == 0 ? "exit=0\n" + outBuf
                         : "exit=" + exit + "\n" + outBuf + "\n" + errBuf;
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
