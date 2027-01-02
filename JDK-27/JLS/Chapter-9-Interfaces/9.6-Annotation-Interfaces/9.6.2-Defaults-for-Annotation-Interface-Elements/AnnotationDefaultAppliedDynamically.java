/*
 * @test
 * @summary JLS 9.6.2: default values are not compiled into annotations but
 *          applied dynamically when annotations are read; changing the default
 *          value of an element affects annotations in classes compiled before
 *          the change.
 * @run main AnnotationDefaultAppliedDynamically
 */

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

public class AnnotationDefaultAppliedDynamically {
    static void compile(Path srcDir, Path outDir, String... names) throws Exception {
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        if (jc == null) throw new AssertionError("system Java compiler unavailable");
        List<String> options = new ArrayList<>();
        options.add("-d");
        options.add(outDir.toString());
        List<File> sources = new ArrayList<>();
        for (String n : names) sources.add(srcDir.resolve(n).toFile());
        StringWriter sw = new StringWriter();
        try (StandardJavaFileManager fm = jc.getStandardFileManager(null, null, null)) {
            boolean ok = jc.getTask(sw, fm, null, options, null,
                    fm.getJavaFileObjectsFromFiles(sources)).call();
            if (!ok) throw new AssertionError("compilation failed:\n" + sw);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object annotationValue(Class<?> user, Class<?> annType) throws Exception {
        Object ann = user.getAnnotation((Class) annType);
        if (ann == null) throw new AssertionError("annotation missing");
        return ann.getClass().getMethod("value").invoke(ann);
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("ann-default");
        Path src = root.resolve("src");
        Path out = root.resolve("out");
        Files.createDirectories(src);
        Files.createDirectories(out);

        String oldA = "import java.lang.annotation.*;\n"
                + "@Retention(RetentionPolicy.RUNTIME)\n"
                + "public @interface A { String value() default \"[unassigned]\"; }\n";
        String userU = "@A public class U {}\n";
        Files.writeString(src.resolve("A.java"), oldA);
        Files.writeString(src.resolve("U.java"), userU);
        compile(src, out, "A.java", "U.java");

        // Change only the default value of A and recompile only A.
        String newA = "import java.lang.annotation.*;\n"
                + "@Retention(RetentionPolicy.RUNTIME)\n"
                + "public @interface A { String value() default \"[changed]\"; }\n";
        Files.writeString(src.resolve("A.java"), newA);
        compile(src, out, "A.java");

        try (URLClassLoader cl = new URLClassLoader(new URL[] { out.toUri().toURL() }, null)) {
            Class<?> u = cl.loadClass("U");
            Class<?> a = cl.loadClass("A");
            Object v = annotationValue(u, a);
            if (!"[changed]".equals(v))
                throw new AssertionError("default value: " + v);
        }
        System.out.println("PASS");
    }
}
