/*
 * @test
 * @summary JVMS 3.15: an annotated package declaration compiles to an
 *          interface named package-info with ACC_INTERFACE, ACC_ABSTRACT and
 *          ACC_SYNTHETIC set, package access (no ACC_PUBLIC), no
 *          superinterfaces, no declared members, and the package annotations
 *          stored in the class-level RuntimeVisibleAnnotations /
 *          RuntimeInvisibleAnnotations attributes.
 * @modules jdk.compiler
 * @run main PackageInfoAnnotations
 */

import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.RuntimeInvisibleAnnotationsAttribute;
import java.lang.classfile.attribute.RuntimeVisibleAnnotationsAttribute;
import java.lang.reflect.AccessFlag;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class PackageInfoAnnotations {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms315");
        try {
            Path src = dir.resolve("src");
            Path out = dir.resolve("out");
            Files.createDirectories(src.resolve("p"));
            Files.createDirectories(out);

            Files.writeString(src.resolve("p").resolve("A.java"),
                "package p;\n" +
                "import java.lang.annotation.*;\n" +
                "@Retention(RetentionPolicy.RUNTIME)\n" +
                "public @interface A {}\n");
            Files.writeString(src.resolve("p").resolve("B.java"),
                "package p;\n" +
                "import java.lang.annotation.*;\n" +
                "@Retention(RetentionPolicy.CLASS)\n" +
                "public @interface B {}\n");
            Files.writeString(src.resolve("p").resolve("package-info.java"),
                "@A\n@B\npackage p;\n");

            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null)
                throw new AssertionError("no system Java compiler available");
            int rc = compiler.run(null, null, null,
                "-d", out.toString(),
                src.resolve("p").resolve("A.java").toString(),
                src.resolve("p").resolve("B.java").toString(),
                src.resolve("p").resolve("package-info.java").toString());
            check(rc == 0, "package-info compiles (rc=" + rc + ")");

            Path classFile = out.resolve("p").resolve("package-info.class");
            check(Files.exists(classFile), "compiled file is p/package-info.class");
            ClassModel cm = ClassFile.of().parse(Files.readAllBytes(classFile));

            check(cm.thisClass().asInternalName().equals("p/package-info"),
                    "interface name is p/package-info (got "
                            + cm.thisClass().asInternalName() + ")");

            check(cm.flags().has(AccessFlag.INTERFACE)
                    && cm.flags().has(AccessFlag.ABSTRACT),
                    "ACC_INTERFACE and ACC_ABSTRACT are set");
            check(cm.flags().has(AccessFlag.SYNTHETIC),
                    "ACC_SYNTHETIC is set for class-file version >= 50");
            check(!cm.flags().has(AccessFlag.PUBLIC),
                    "interface has package access (no ACC_PUBLIC)");

            check(cm.interfaces().isEmpty(), "interface has no superinterfaces");
            check(cm.fields().isEmpty() && cm.methods().isEmpty(),
                    "interface declares no fields or methods");

            RuntimeVisibleAnnotationsAttribute rva = cm
                .findAttribute(Attributes.runtimeVisibleAnnotations())
                .orElseThrow(() -> new AssertionError(
                        "class-level RuntimeVisibleAnnotations missing"));
            check(rva.annotations().stream()
                    .anyMatch(a -> a.className().stringValue().equals("Lp/A;")),
                    "RUNTIME annotation @A stored in RuntimeVisibleAnnotations");

            RuntimeInvisibleAnnotationsAttribute ria = cm
                .findAttribute(Attributes.runtimeInvisibleAnnotations())
                .orElseThrow(() -> new AssertionError(
                        "class-level RuntimeInvisibleAnnotations missing"));
            check(ria.annotations().stream()
                    .anyMatch(a -> a.className().stringValue().equals("Lp/B;")),
                    "CLASS annotation @B stored in RuntimeInvisibleAnnotations");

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
