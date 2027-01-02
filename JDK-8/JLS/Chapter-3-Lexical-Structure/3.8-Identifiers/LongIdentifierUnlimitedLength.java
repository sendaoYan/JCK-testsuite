/*
 * @test
 * @summary JLS 3.8 (Java SE 8): an identifier is an unlimited-length sequence
 *          of Java letters and Java digits; a 60000-character identifier
 *          compiles and is usable as a field name.
 * @run main LongIdentifierUnlimitedLength
 */

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class LongIdentifierUnlimitedLength {
    public static void main(String[] args) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 60000; i++) sb.append('a');
        String id = sb.toString();
        String source = "public class LongId { public static int " + id + " = 42; }";

        Path dir = Files.createTempDirectory("jls38-longid");
        try {
            Path srcFile = dir.resolve("LongId.java");
            Files.write(srcFile, source.getBytes(StandardCharsets.UTF_8));

            JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
            if (jc == null) throw new AssertionError("no system Java compiler");
            int rc = jc.run(null, null, null, "-d", dir.toString(), srcFile.toString());
            if (rc != 0) throw new AssertionError("javac failed: rc=" + rc);

            URLClassLoader cl = new URLClassLoader(new URL[] { dir.toUri().toURL() }, null);
            try {
                Class<?> c = cl.loadClass("LongId");
                Field f = c.getDeclaredField(id);
                if (f.getInt(null) != 42) throw new AssertionError("field value");
            } finally {
                cl.close();
            }
        } finally {
            Files.deleteIfExists(dir.resolve("LongId.java"));
            Files.deleteIfExists(dir.resolve("LongId.class"));
            Files.deleteIfExists(dir);
        }
        System.out.println("PASS");
    }
}
