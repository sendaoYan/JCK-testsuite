/*
 * @test
 * @summary JVMS 5.4.1: if verification of a class fails with VerifyError, a
 *          later attempt to verify the same class (Class.forName again, or
 *          initialization of the Class object obtained by loadClass) fails
 *          with the same error.
 * @compile VerificationFailureCache.jasm
 * @run main VerificationFailureCacheTest
 */

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class VerificationFailureCacheTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("vfc");
        try {
            byte[] bytes;
            try (InputStream in = VerificationFailureCacheTest.class
                    .getResourceAsStream("/VerificationFailureCache.class")) {
                bytes = in.readAllBytes();
            }
            Files.write(dir.resolve("VerificationFailureCache.class"), bytes);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()},
                    ClassLoader.getPlatformClassLoader())) {
                Throwable first = null;
                for (int i = 0; i < 3; i++) {
                    try {
                        Class.forName("VerificationFailureCache", true, cl);
                        check(false, "attempt " + i + " loaded the invalid class");
                    } catch (VerifyError e) {
                        if (first == null) {
                            first = e;
                        } else {
                            check(e.getMessage() != null
                                            && e.getMessage().equals(first.getMessage()),
                                    "attempt " + i + " reports the same VerifyError message");
                        }
                    }
                }
                check(first != null, "first verification failed with VerifyError");

                // Obtain the Class object without linking, then force linking
                // by instantiation: verification fails with VerifyError again.
                Class<?> k = cl.loadClass("VerificationFailureCache");
                try {
                    k.getDeclaredConstructor().newInstance();
                    check(false, "instantiation of unverified class succeeded");
                } catch (VerifyError e) {
                    check(e.getMessage() != null && e.getMessage().equals(first.getMessage()),
                            "instantiation triggers the same VerifyError");
                } catch (InvocationTargetException ite) {
                    check(ite.getCause() instanceof VerifyError,
                            "instantiation cause is VerifyError, got " + ite.getCause());
                    check(ite.getCause().getMessage().equals(first.getMessage()),
                            "same VerifyError message from instantiation");
                }
            }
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
