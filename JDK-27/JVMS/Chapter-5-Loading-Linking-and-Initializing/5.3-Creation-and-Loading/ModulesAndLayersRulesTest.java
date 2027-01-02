/*
 * @test
 * @summary JVMS 5.3.6: a class in the unnamed module reads every module and
 *          the unnamed module exports (and opens) all of its packages; a
 *          ModuleLayer created with defineModulesWithOneLoader can define
 *          several modules with the same class loader, each class belongs to
 *          its own runtime module, and the layer's module set is immutable.
 * @run main ModulesAndLayersRulesTest
 */

import java.lang.module.Configuration;
import java.lang.module.ModuleFinder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class ModulesAndLayersRulesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        // Unnamed module properties.
        Module mine = ModulesAndLayersRulesTest.class.getModule();
        check(!mine.isNamed(), "test class is in the unnamed module");
        check(mine.canRead(Object.class.getModule()),
                "unnamed module reads java.base");
        check(mine.canRead(java.util.logging.Logger.class.getModule()),
                "unnamed module reads java.logging");
        String pkg = ModulesAndLayersRulesTest.class.getPackageName();
        check(mine.isExported(pkg), "unnamed module exports its package");
        check(mine.isOpen(pkg), "unnamed module opens its package");

        // Two modules defined by one loader in a new layer.
        Path dir = Files.createTempDirectory("layers");
        try {
            Path src = dir.resolve("src");
            Path out = dir.resolve("out");
            Files.createDirectories(src.resolve("m1/x"));
            Files.createDirectories(src.resolve("m2/y"));
            Files.writeString(src.resolve("m1/module-info.java"), "module m1 { exports x; }");
            Files.writeString(src.resolve("m1/x/C1.java"),
                    "package x; public class C1 { public static int v() { return 1; } }");
            Files.writeString(src.resolve("m2/module-info.java"), "module m2 { exports y; }");
            Files.writeString(src.resolve("m2/y/C2.java"),
                    "package y; public class C2 { public static int v() { return 2; } }");
            String javac = System.getProperty("java.home") + "/bin/javac";
            Process p = new ProcessBuilder(javac, "-d", out.toString(),
                    "--module-source-path", src.toString(), "--module", "m1,m2")
                    .directory(dir.toFile()).redirectErrorStream(true).start();
            String outText = new String(p.getInputStream().readAllBytes());
            if (!p.waitFor(60, TimeUnit.SECONDS) || p.exitValue() != 0)
                throw new AssertionError("javac failed: " + outText);

            ModuleFinder finder = ModuleFinder.of(out);
            Configuration cf = ModuleLayer.boot().configuration()
                    .resolve(finder, ModuleFinder.of(), Set.of("m1", "m2"));
            ModuleLayer layer = ModuleLayer.boot()
                    .defineModulesWithOneLoader(cf, ClassLoader.getSystemClassLoader());

            Module m1 = layer.findModule("m1").orElseThrow();
            Module m2 = layer.findModule("m2").orElseThrow();
            check(m1.isNamed() && "m1".equals(m1.getName()), "module m1 found in layer");
            check(m2.isNamed() && "m2".equals(m2.getName()), "module m2 found in layer");
            check(m1.getLayer() == layer && m2.getLayer() == layer, "modules belong to the new layer");

            ClassLoader l1 = m1.getClassLoader();
            ClassLoader l2 = m2.getClassLoader();
            check(l1 != null && l1 == l2, "one loader defines both modules");

            Class<?> c1 = Class.forName(m1, "x.C1");
            Class<?> c2 = Class.forName(m2, "y.C2");
            check(c1.getModule() == m1, "x.C1 belongs to module m1");
            check(c2.getModule() == m2, "y.C2 belongs to module m2");
            check(c1.getClassLoader() == l1 && c2.getClassLoader() == l1,
                    "both classes have the one loader");
            check(c1.getMethod("v").invoke(null).equals(1), "x.C1.v() == 1");
            check(c2.getMethod("v").invoke(null).equals(2), "y.C2.v() == 2");

            // Layer immutability: modules() is an unmodifiable set.
            try {
                layer.modules().add(m1);
                check(false, "layer.modules() was modifiable");
            } catch (UnsupportedOperationException expected) {
                check(true, "layer.modules() is immutable");
            }
            check(layer.modules().contains(m1) && layer.modules().contains(m2),
                    "layer.modules() lists both modules");
        } finally { deleteRecursively(dir); }

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
