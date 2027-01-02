/*
 * @test
 * @summary JVMS 3.16: a module declaration compiles to a class file named
 *          module-info.class with ACC_MODULE and a Module attribute.  A module
 *          that does not declare requires java.base explicitly still gets a
 *          java.base entry flagged ACC_MANDATED, and an open module records
 *          ACC_OPEN with opens_count == 0.  The class file is read directly
 *          with the ClassFile API and also round-tripped via ModuleDescriptor.
 * @modules jdk.compiler
 * @run main ModuleAttributeTest
 */

import java.lang.classfile.AccessFlags;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.ModuleAttribute;
import java.lang.classfile.attribute.ModuleRequireInfo;
import java.lang.module.ModuleDescriptor;
import java.lang.module.ModuleFinder;
import java.lang.module.ModuleReference;
import java.lang.reflect.AccessFlag;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class ModuleAttributeTest {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static final int ACC_MODULE = 0x8000;
    static final int ACC_OPEN = 0x0020;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("jvms316");
        try {
        Path src = dir.resolve("src");
        Path out = dir.resolve("out");
        Files.createDirectories(src.resolve("api"));
        Files.createDirectories(out);

        // java.base is deliberately NOT declared: JVMS 3.16 requires the
        // compiler to emit it with ACC_MANDATED.
        Files.writeString(src.resolve("module-info.java"),
            "module m.jvms.modules {\n" +
            "    exports api;\n" +
            "    opens api;\n" +
            "    uses java.util.spi.ToolProvider;\n" +
            "    provides java.util.spi.ToolProvider with api.TP;\n" +
            "}\n");
        Files.writeString(src.resolve("api").resolve("TP.java"),
            "package api;\n" +
            "import java.io.PrintWriter;\n" +
            "public class TP implements java.util.spi.ToolProvider {\n" +
            "    public String name() { return \"tp\"; }\n" +
            "    public int run(PrintWriter out, PrintWriter err, String... args) { return 0; }\n" +
            "}\n");

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new AssertionError("no system Java compiler available (java.compiler not resolved)");
        }
        int rc = compiler.run(null, null, null,
            "-d", out.toString(),
            src.resolve("module-info.java").toString(),
            src.resolve("api").resolve("TP.java").toString());
        check(rc == 0, "module compiles (rc=" + rc + ")");

        // JVMS 3.16: convention names the compiled form module-info.class, and
        // ACC_MODULE in access_flags marks the class file as a module descriptor.
        Path moduleInfo = out.resolve("module-info.class");
        check(Files.exists(moduleInfo), "compiled file is named module-info.class");
        byte[] bytes = Files.readAllBytes(moduleInfo);
        ClassModel cm = ClassFile.of().parse(bytes);
        check(cm.isModuleInfo(), "ClassFile API recognizes module-info");
        AccessFlags classFlags = cm.flags();
        check((classFlags.flagsMask() & ACC_MODULE) != 0,
                "ClassFile access_flags has ACC_MODULE (0x8000)");
        check(cm.thisClass().asInternalName().equals("module-info"),
                "this_class is module-info (got " + cm.thisClass().asInternalName() + ")");

        ModuleAttribute ma = cm.findAttribute(Attributes.module())
            .orElseThrow(() -> new AssertionError("Module attribute missing"));

        ModuleRequireInfo baseReq = null;
        for (ModuleRequireInfo r : ma.requires()) {
            if (r.requires().name().stringValue().equals("java.base")) baseReq = r;
        }
        check(baseReq != null,
                "implicit requires java.base emitted when not declared explicitly");
        check(baseReq.has(AccessFlag.MANDATED),
                "implicit java.base requires entry is flagged ACC_MANDATED");
        check(ma.exports().stream().anyMatch(e -> e.exportedPackage().name().stringValue().equals("api")),
                "Module attribute exports api");
        check(ma.opens().stream().anyMatch(o -> o.openedPackage().name().stringValue().equals("api")),
                "Module attribute opens api");
        check(ma.uses().stream().anyMatch(u -> u.asInternalName().equals("java/util/spi/ToolProvider")),
                "Module attribute uses ToolProvider");
        check(ma.provides().stream().anyMatch(p ->
                p.provides().asInternalName().equals("java/util/spi/ToolProvider")
                && p.providesWith().stream().anyMatch(c -> c.asInternalName().equals("api/TP"))),
                "Module attribute provides ToolProvider with api/TP");

        // JVMS 3.16: the Module attribute is the class-file encoding of the
        // module declaration. Read it back and verify every clause survived.
        ModuleFinder finder = ModuleFinder.of(out);
        ModuleReference ref = finder.find("m.jvms.modules")
            .orElseThrow(() -> new AssertionError("compiled module-info.class not found"));
        ModuleDescriptor md = ref.descriptor();

        check(md.name().equals("m.jvms.modules"), "module name recorded");
        check(md.requires().stream().anyMatch(r -> r.name().equals("java.base")), "requires java.base");
        check(md.exports().stream().anyMatch(e -> e.source().equals("api")), "exports api");
        check(md.opens().stream().anyMatch(o -> o.source().equals("api")), "opens api");
        check(md.uses().contains("java.util.spi.ToolProvider"), "uses ToolProvider");
        check(md.provides().stream().anyMatch(p -> p.service().equals("java.util.spi.ToolProvider")
                && p.providers().contains("api.TP")), "provides ToolProvider with api.TP");

        // Open module: ACC_OPEN is set on the module flags and opens_count is 0
        // because all packages are opened implicitly (JVMS 3.16).
        Path openSrc = dir.resolve("open-src");
        Path openOut = dir.resolve("open-out");
        Files.createDirectories(openSrc);
        Files.createDirectories(openOut);
        Files.writeString(openSrc.resolve("module-info.java"),
            "open module m.jvms.open {\n}\n");
        int rc2 = compiler.run(null, null, null,
            "-d", openOut.toString(),
            openSrc.resolve("module-info.java").toString());
        check(rc2 == 0, "open module compiles (rc=" + rc2 + ")");
        Path openInfo = openOut.resolve("module-info.class");
        check(Files.exists(openInfo), "open module compiled to module-info.class");
        ClassModel om = ClassFile.of().parse(Files.readAllBytes(openInfo));
        check((om.flags().flagsMask() & ACC_MODULE) != 0,
                "open module class has ACC_MODULE");
        ModuleAttribute oma = om.findAttribute(Attributes.module())
            .orElseThrow(() -> new AssertionError("open module Module attribute missing"));
        check((oma.moduleFlagsMask() & ACC_OPEN) != 0,
                "open module has ACC_OPEN in module_flags");
        check(oma.opens().isEmpty(), "open module has opens_count == 0");
        check(ModuleFinder.of(openOut).find("m.jvms.open")
                .orElseThrow().descriptor().isOpen(),
                "ModuleDescriptor reports the module as open");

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
