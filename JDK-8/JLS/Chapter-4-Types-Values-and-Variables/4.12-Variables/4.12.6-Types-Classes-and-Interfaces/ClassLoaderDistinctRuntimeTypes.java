/*
 * @test
 * @summary JLS 4.12.6 (Java SE 8): classes loaded by different class loaders
 *          are distinct run-time classes even if loaded from the same class
 *          file; code that compiled correctly fails with ClassCastException
 *          when a value loaded by another loader is cast to the original type.
 * @run main ClassLoaderDistinctRuntimeTypes
 */

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

class DupLoader extends ClassLoader {
    private static final String NAME = "ClassLoaderDistinctRuntimeTypes$Loaded";

    DupLoader(ClassLoader parent) { super(parent); }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (name.equals(NAME)) {
            Class<?> c = findLoadedClass(name);
            if (c == null) {
                try (InputStream in =
                        ClassLoaderDistinctRuntimeTypes.class.getResourceAsStream(
                                "ClassLoaderDistinctRuntimeTypes$Loaded.class")) {
                    if (in == null) throw new ClassNotFoundException(name);
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
                    byte[] b = bos.toByteArray();
                    c = defineClass(name, b, 0, b.length);
                } catch (IOException e) {
                    throw new ClassNotFoundException(name, e);
                }
            }
            if (resolve) resolveClass(c);
            return c;
        }
        return super.loadClass(name, resolve);
    }
}

public class ClassLoaderDistinctRuntimeTypes {
    public static class Loaded { }

    public static void main(String[] args) throws Exception {
        DupLoader loader = new DupLoader(ClassLoaderDistinctRuntimeTypes.class.getClassLoader());
        Class<?> dup = Class.forName("ClassLoaderDistinctRuntimeTypes$Loaded", true, loader);
        if (dup == Loaded.class) throw new AssertionError("different loaders must define distinct classes");
        Object o = dup.newInstance();
        try {
            Loaded cast = (Loaded) o;   // statically correct, fails at run time
            throw new AssertionError("expected ClassCastException, got " + cast);
        } catch (ClassCastException expected) {
            // expected
        }
        System.out.println("PASS");
    }
}
