/*
 * @test
 * @summary JVMS 5.3.5 deriving a class from a class file representation:
 *          (2) the bytes do not represent the requested name -> NoClassDefFoundError;
 *          (3) direct superclass is an interface -> IncompatibleClassChangeError;
 *          (4) direct superinterface is not an interface -> IncompatibleClassChangeError,
 *              circular superinterface -> ClassCircularityError;
 *          (1) a second definition of the same name in the same loader -> LinkageError.
 * @compile ../../Chapter-4-The-class-File-Format/4.10-Verification-of-class-Files/ClassFileBuilder.java
 * @run main ClassDerivationErrorsTest
 */

public class ClassDerivationErrorsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static class Loader extends ClassLoader {
        Loader() { super(ClassDerivationErrorsTest.class.getClassLoader()); }
        Class<?> def(String name, byte[] b) { return defineClass(name, b, 0, b.length); }
    }

    static byte[] simple(String name) {
        ClassFileBuilder b = new ClassFileBuilder(name);
        b.addDefaultInit();
        return b.build();
    }

    public static void main(String[] args) throws Exception {
        // (a) name mismatch
        try {
            new Loader().def("RequestedName", simple("ActualName"));
            throw new AssertionError("name mismatch not rejected");
        } catch (NoClassDefFoundError e) {
            passed++;
        }

        // (b) extends an interface
        ClassFileBuilder ext = new ClassFileBuilder("ExtendsInterface");
        ext.superName("java/lang/Runnable");
        try {
            new Loader().def("ExtendsInterface", ext.build());
            throw new AssertionError("extends interface not rejected");
        } catch (IncompatibleClassChangeError e) {
            passed++;
        }

        // (c) implements a class
        ClassFileBuilder impl = new ClassFileBuilder("ImplementsClass");
        impl.addInterface("java/lang/Object");
        try {
            new Loader().def("ImplementsClass", impl.build());
            throw new AssertionError("implements class not rejected");
        } catch (IncompatibleClassChangeError e) {
            passed++;
        }

        // (d) circular superinterfaces CircI extends CircJ, CircJ extends CircI
        ClassFileBuilder ci = new ClassFileBuilder("CircI");
        ci.access(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_INTERFACE
                | ClassFileBuilder.ACC_ABSTRACT);
        ci.addInterface("CircJ");
        ClassFileBuilder cj = new ClassFileBuilder("CircJ");
        cj.access(ClassFileBuilder.ACC_PUBLIC | ClassFileBuilder.ACC_INTERFACE
                | ClassFileBuilder.ACC_ABSTRACT);
        cj.addInterface("CircI");
        final byte[] iBytes = ci.build();
        final byte[] jBytes = cj.build();
        ClassLoader pair = new ClassLoader(ClassDerivationErrorsTest.class.getClassLoader()) {
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                if (name.equals("CircI")) return defineClass(name, iBytes, 0, iBytes.length);
                if (name.equals("CircJ")) return defineClass(name, jBytes, 0, jBytes.length);
                throw new ClassNotFoundException(name);
            }
        };
        try {
            Class.forName("CircI", true, pair);
            throw new AssertionError("circular interfaces not rejected");
        } catch (ClassCircularityError e) {
            passed++;
        }

        // (e) duplicate definition in the same loader
        Loader l = new Loader();
        l.def("Dup", simple("Dup"));
        try {
            l.def("Dup", simple("Dup"));
            throw new AssertionError("duplicate definition not rejected");
        } catch (LinkageError e) {
            passed++;
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
