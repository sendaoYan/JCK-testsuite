/*
 * @test
 * @summary JLS 12.4.2 (step 8): whether assertions are enabled for a class is
 *          determined at initialization time by querying its defining class
 *          loader; changing the loader's assertion status after initialization
 *          does not change the assertion status of the already-initialized class.
 * @compile AssertionStatusAtInit.java AssertProbe.java
 * @run main AssertionStatusAtInit
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class AssertionStatusAtInit {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class StatusLoader extends ClassLoader {
        StatusLoader(boolean defaultStatus) {
            super(AssertionStatusAtInit.class.getClassLoader());
            setDefaultAssertionStatus(defaultStatus);
        }

        Class<?> define(byte[] bytes) {
            return defineClass(null, bytes, 0, bytes.length);
        }
    }

    static byte[] probeBytes() throws Exception {
        InputStream in = AssertionStatusAtInit.class.getResourceAsStream("AssertProbe.class");
        if (in == null) throw new AssertionError("AssertProbe.class resource not found");
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    static boolean probe(Class<?> c) throws Exception {
        return (Boolean) c.getDeclaredMethod("assertionsEnabled").invoke(null);
    }

    public static void main(String[] args) throws Exception {
        byte[] bytes = probeBytes();

        // Defining loader says assertions are enabled.
        StatusLoader on = new StatusLoader(true);
        Class<?> cOn = on.define(bytes);
        check(cOn.getClassLoader() == on, "AssertProbe defined by custom loader");
        check(cOn.getName().equals("AssertProbe"), "defined class name");
        check(cOn.desiredAssertionStatus(), "desiredAssertionStatus reports true");
        check(probe(cOn), "assertion enabled when defining loader says enabled");

        // Defining loader says assertions are disabled.
        StatusLoader off = new StatusLoader(false);
        Class<?> cOff = off.define(bytes);
        check(!probe(cOff), "assertion disabled when defining loader says disabled");

        // Status is fixed when the class is initialized: changing the loader's
        // status afterwards does not enable assertions in the initialized class.
        StatusLoader late = new StatusLoader(false);
        Class<?> cLate = late.define(bytes);
        check(!probe(cLate), "class initialized with assertions disabled");
        late.setClassAssertionStatus(cLate.getName(), true);
        check(cLate.desiredAssertionStatus(), "desiredAssertionStatus now reports the new setting");
        check(!probe(cLate), "assertion status remains disabled after initialization");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
