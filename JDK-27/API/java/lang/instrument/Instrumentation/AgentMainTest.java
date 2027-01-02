/*
 * @test
 * @summary java.lang.instrument dynamic attach: build an agent jar declaring
 *          Agent-Class, spawn a live target JVM, attach via com.sun.tools.attach
 *          and verify agentmain(String, Instrumentation) runs inside the running
 *          JVM (fills the JDK-27 agentmain gap; premain path is covered elsewhere).
 * @library /lib
 * @modules jdk.attach
 * @run main AgentMainTest
 */

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

public class AgentMainTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }

    // The dynamic agent: loaded into a live JVM via VirtualMachine.loadAgent.
    public static class AgentMain {
        public static void agentmain(String agentArgs, java.lang.instrument.Instrumentation inst) throws Exception {
            Path dir = Path.of(agentArgs);
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("agentmain.ran"),
                    "instrumentation=" + (inst != null) + "\n");
        }
    }

    // The target JVM: signals readiness, then waits (bounded) for the agent to run.
    public static class Target {
        public static void main(String[] args) throws Exception {
            Path dir = Path.of(args[0]);
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("ready"), "ok\n");
            long deadline = System.currentTimeMillis() + 30_000;
            while (System.currentTimeMillis() < deadline) {
                if (Files.exists(dir.resolve("agentmain.ran"))) {
                    System.out.println("TARGET agentmain-observed");
                    return;
                }
                Thread.sleep(100);
            }
            System.exit(2); // agentmain never ran
        }
    }

    public static void main(String[] args) throws Exception {
        String classesDir = System.getProperty("test.classes", ".");
        check(new File(classesDir, "AgentMainTest$AgentMain.class").isFile(),
                "AgentMain.class compiled into test.classes");
        check(new File(classesDir, "AgentMainTest$Target.class").isFile(),
                "Target.class compiled into test.classes");

        Path tmp = Files.createTempDirectory("jck-agentmain");
        try {
            // ---- build the agent jar with Agent-Class manifest ----
            File jar = tmp.resolve("agent.jar").toFile();
            Manifest mf = new Manifest();
            mf.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
            mf.getMainAttributes().putValue("Agent-Class", "AgentMainTest$AgentMain");
            try (JarOutputStream jos = new JarOutputStream(new FileOutputStream(jar), mf)) {
                writeEntry(jos, "AgentMainTest$AgentMain.class",
                        readClassBytes(classesDir, "AgentMainTest$AgentMain.class"));
            }
            check(jar.length() > 0, "agent jar built");

            // ---- spawn the target JVM and attach ----
            String javaBin = new File(new File(System.getProperty("java.home"), "bin"), "java").getAbsolutePath();
            Process proc = new ProcessBuilder(javaBin, "-cp", classesDir,
                    "AgentMainTest$Target", tmp.toString())
                    .redirectErrorStream(true).start();
            try {
                boolean ready = waitForFile(tmp.resolve("ready"), proc, 30_000);
                check(ready, "target JVM reached ready state");

                com.sun.tools.attach.VirtualMachine vm;
                try {
                    vm = com.sun.tools.attach.VirtualMachine.attach(String.valueOf(proc.pid()));
                } catch (Exception e) {
                    throw new jtreg.SkippedException("dynamic attach unsupported: " + e);
                }
                try {
                    vm.loadAgent(jar.getAbsolutePath(), tmp.toString());
                } finally {
                    vm.detach();
                }

                check(proc.waitFor(60, TimeUnit.SECONDS), "target JVM terminated");
                check(proc.exitValue() == 0, "target JVM exit code 0");
                String ran = Files.readString(tmp.resolve("agentmain.ran"));
                check(ran.contains("instrumentation=true"), "agentmain received a live Instrumentation");
            } finally {
                proc.destroyForcibly();
            }
        } finally {
            deleteRecursively(tmp.toFile());
        }
        System.out.println("PASS (" + passed + " assertions)");
    }

    static boolean waitForFile(Path p, Process proc, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (Files.exists(p)) return true;
            if (!proc.isAlive()) return false;
            Thread.sleep(100);
        }
        return Files.exists(p);
    }

    static byte[] readClassBytes(String classesDir, String name) throws Exception {
        try (FileInputStream in = new FileInputStream(new File(classesDir, name))) {
            return in.readAllBytes();
        }
    }

    static void writeEntry(JarOutputStream jos, String name, byte[] bytes) throws Exception {
        jos.putNextEntry(new JarEntry(name));
        jos.write(bytes, 0, bytes.length);
        jos.closeEntry();
    }

    static void deleteRecursively(File f) {
        File[] children = f.listFiles();
        if (children != null) for (File c : children) deleteRecursively(c);
        f.delete();
    }
}
