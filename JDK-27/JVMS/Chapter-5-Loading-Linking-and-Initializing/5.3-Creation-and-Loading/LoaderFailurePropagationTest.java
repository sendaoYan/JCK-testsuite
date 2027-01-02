/*
 * @test
 * @summary JVMS 5.3.2: when a user-defined class loader's loadClass returns
 *          null or a Class with a different name, loading fails with
 *          NoClassDefFoundError; an exception other than ClassNotFoundException
 *          thrown by loadClass propagates unchanged; a ClassNotFoundException
 *          results in NoClassDefFoundError whose cause is the
 *          ClassNotFoundException.
 * @compile LoaderFailurePropagation.jasm
 * @run main LoaderFailurePropagationTest
 */

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class LoaderFailurePropagationTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    enum Mode { NORMAL, NULL, WRONG_NAME, THROW_ISE, THROW_CNFE }

    static class ModeLoader extends ClassLoader {
        final Mode mode;
        final Map<String, byte[]> bytes = new HashMap<>();
        ModeLoader(Mode mode) { super(ClassLoader.getPlatformClassLoader()); this.mode = mode; }
        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (!name.startsWith("p.")) return super.loadClass(name, resolve);
            if (name.equals("p.Target")) {
                switch (mode) {
                    case NULL: return null;
                    case WRONG_NAME: return String.class;
                    case THROW_ISE: throw new IllegalStateException("loader failure");
                    case THROW_CNFE: throw new ClassNotFoundException("target missing");
                    case NORMAL: break;
                }
            }
            synchronized (getClassLoadingLock(name)) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    byte[] b = bytes.get(name);
                    if (b == null) throw new ClassNotFoundException(name);
                    c = defineClass(name, b, 0, b.length);
                }
                if (resolve) resolveClass(c);
                return c;
            }
        }
    }

    static byte[] resource(String name) throws Exception {
        try (InputStream in = LoaderFailurePropagationTest.class.getResourceAsStream(name)) {
            if (in == null) throw new AssertionError("missing resource " + name);
            return in.readAllBytes();
        }
    }

    static Throwable useError(Mode mode, String method) throws Exception {
        ModeLoader l = new ModeLoader(mode);
        l.bytes.put("p.User", resource("/p/User.class"));
        l.bytes.put("p.Target", resource("/p/Target.class"));
        Class<?> user = l.loadClass("p.User");
        try {
            return user.getMethod(method).invoke(null) == null ? null : null;
        } catch (InvocationTargetException ite) {
            return ite.getCause();
        }
    }

    public static void main(String[] args) throws Exception {
        // Positive control: loader supplies p.Target.
        ModeLoader ok = new ModeLoader(Mode.NORMAL);
        ok.bytes.put("p.User", resource("/p/User.class"));
        ok.bytes.put("p.Target", resource("/p/Target.class"));
        Class<?> okUser = ok.loadClass("p.User");
        Object instance = okUser.getMethod("use").invoke(null);
        check(instance.getClass().getName().equals("p.Target"), "normal load creates p.Target");
        check(okUser.getMethod("read").invoke(null).equals(0), "read returns default 0");

        Throwable tNull = useError(Mode.NULL, "use");
        check(tNull instanceof NoClassDefFoundError,
                "loadClass returning null -> NoClassDefFoundError, got " + tNull);

        Throwable tWrong = useError(Mode.WRONG_NAME, "use");
        check(tWrong instanceof NoClassDefFoundError,
                "loadClass returning wrong class name -> NoClassDefFoundError, got " + tWrong);

        Throwable tIse = useError(Mode.THROW_ISE, "use");
        check(tIse instanceof IllegalStateException && "loader failure".equals(tIse.getMessage()),
                "non-CNFE loader exception propagates unchanged, got " + tIse);

        Throwable tCnfe = useError(Mode.THROW_CNFE, "use");
        check(tCnfe instanceof NoClassDefFoundError,
                "loadClass throwing CNFE -> NoClassDefFoundError, got " + tCnfe);
        check(tCnfe.getCause() instanceof ClassNotFoundException,
                "NoClassDefFoundError cause is ClassNotFoundException, got " + tCnfe.getCause());

        Throwable tRead = useError(Mode.NULL, "read");
        check(tRead instanceof NoClassDefFoundError,
                "getstatic on missing class -> NoClassDefFoundError, got " + tRead);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
