/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): local variable declarations allow declaration
 *          annotations and type annotations in source code, but only type
 *          annotations can be stored in the class file.
 * @run main LocalVariableAnnotationsOnlyTypeStored
 */

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public class LocalVariableAnnotationsOnlyTypeStored {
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
        byte[] pat = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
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
        byte[] cls = readClassFile(LocalVarHelper.class);
        check(contains(cls, "RuntimeVisibleTypeAnnotations"), "type annotation attribute present in class file");
        check(contains(cls, "LLocalVarTypeUse;"),
              "TYPE_USE annotation on local variable stored in class file");
        check(!contains(cls, "LLocalVarDeclOnly;"),
              "LOCAL_VARIABLE declaration annotation not stored in class file");
        new LocalVarHelper().m();
        System.out.println("PASS (" + passed + " assertions)");
    }
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.LOCAL_VARIABLE)
@interface LocalVarDeclOnly {}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@interface LocalVarTypeUse {}

class LocalVarHelper {
    void m() {
        @LocalVarDeclOnly String a = "a";    // declaration annotation on local variable
        @LocalVarTypeUse String b = "b";     // type annotation on local variable
        if (a.length() + b.length() != 2) throw new AssertionError("local variables");
    }
}
