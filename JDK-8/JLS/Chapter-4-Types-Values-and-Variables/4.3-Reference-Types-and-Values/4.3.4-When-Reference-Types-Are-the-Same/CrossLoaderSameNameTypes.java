/*
 * @test
 * @summary JLS 4.3.4 (Java SE 8): two reference types are the same run-time
 *          type only if they are defined by the same class loader and have
 *          the same binary name; the same class file loaded by different
 *          class loaders yields distinct run-time classes, isInstance returns
 *          false across loaders, and casts throw ClassCastException.
 * @run main CrossLoaderSameNameTypes
 */

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

class CrossLoaderDupLoader extends ClassLoader {
    private static final String NAME = "CrossLoaderSameNameTypes$Loaded";

    CrossLoaderDupLoader(ClassLoader parent) { super(parent); }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (name.equals(NAME)) {
            Class<?> c = findLoadedClass(name);
            if (c == null) {
                try (InputStream in =
                        CrossLoaderSameNameTypes.class.getResourceAsStream(
                                "CrossLoaderSameNameTypes$Loaded.class")) {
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

public class CrossLoaderSameNameTypes {
    public static class Loaded { }

    public static void main(String[] args) throws Exception {
        CrossLoaderDupLoader l1 = new CrossLoaderDupLoader(CrossLoaderSameNameTypes.class.getClassLoader());
        CrossLoaderDupLoader l2 = new CrossLoaderDupLoader(CrossLoaderSameNameTypes.class.getClassLoader());
        Class<?> c1 = Class.forName("CrossLoaderSameNameTypes$Loaded", true, l1);
        Class<?> c2 = Class.forName("CrossLoaderSameNameTypes$Loaded", true, l2);
        if (c1 == c2) throw new AssertionError("different loaders must define distinct types");
        if (!c1.getName().equals(c2.getName())) throw new AssertionError("same binary name expected");
        if (c1 == Loaded.class) throw new AssertionError("distinct from test loader's class");

        Object o1 = c1.newInstance();
        Object o2 = c2.newInstance();
        if (!c1.isInstance(o1)) throw new AssertionError("c1.isInstance(o1) must be true");
        if (c1.isInstance(o2)) throw new AssertionError("c1.isInstance(o2) must be false");
        if (c2.isInstance(o1)) throw new AssertionError("c2.isInstance(o1) must be false");
        try {
            c1.cast(o2);
            throw new AssertionError("expected ClassCastException from c1.cast(o2)");
        } catch (ClassCastException expected) {
            // expected
        }
        try {
            Loaded bad = (Loaded) o2;
            throw new AssertionError("expected ClassCastException, got " + bad);
        } catch (ClassCastException expected) {
            // expected
        }
        System.out.println("PASS");
    }
}
