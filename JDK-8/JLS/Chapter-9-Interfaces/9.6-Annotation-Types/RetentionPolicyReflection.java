/*
 * @test
 * @summary JLS 9.6.4.2 (Java SE 8): SOURCE retention annotations are not
 *          present in the binary representation; CLASS (and the default when
 *          Retention is absent) annotations are present in the binary
 *          representation but not available via reflection; RUNTIME retention
 *          annotations are available via reflection.
 * @run main RetentionPolicyReflection
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.annotation.*;

@Retention(RetentionPolicy.SOURCE)
@interface RetentionSourceMarker {}

@interface RetentionClassDefault {}

@Retention(RetentionPolicy.RUNTIME)
@interface RetentionRuntimeMarker {}

@RetentionSourceMarker
@RetentionClassDefault
@RetentionRuntimeMarker
class RetentionHelper {}

public class RetentionPolicyReflection {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte[] readClassFile(Class<?> c) throws Exception {
        InputStream in = c.getResourceAsStream("/" + c.getSimpleName() + ".class");
        if (in == null) throw new AssertionError("class file resource not found for " + c);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            return bos.toByteArray();
        } finally {
            in.close();
        }
    }

    static boolean contains(byte[] data, String s) {
        byte[] pat = s.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        outer:
        for (int i = 0; i + pat.length <= data.length; i++) {
            for (int j = 0; j < pat.length; j++) {
                if (data[i + j] != pat[j]) continue outer;
            }
            return true;
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        check(RetentionHelper.class.getAnnotation(RetentionSourceMarker.class) == null,
              "SOURCE annotation not available via reflection");
        check(RetentionHelper.class.getAnnotation(RetentionClassDefault.class) == null,
              "CLASS/default annotation not available via reflection");
        check(RetentionHelper.class.getAnnotation(RetentionRuntimeMarker.class) != null,
              "RUNTIME annotation available via reflection");

        byte[] bytes = readClassFile(RetentionHelper.class);
        check(!contains(bytes, "LRetentionSourceMarker;"),
              "SOURCE annotation absent from class file");
        check(contains(bytes, "LRetentionClassDefault;"),
              "CLASS/default annotation present in class file");
        check(contains(bytes, "LRetentionRuntimeMarker;"),
              "RUNTIME annotation present in class file");
        check(contains(bytes, "RuntimeInvisibleAnnotations"),
              "CLASS retention stored in RuntimeInvisibleAnnotations");
        check(contains(bytes, "RuntimeVisibleAnnotations"),
              "RUNTIME retention stored in RuntimeVisibleAnnotations");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
