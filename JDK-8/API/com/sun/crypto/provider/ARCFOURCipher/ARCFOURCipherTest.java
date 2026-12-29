/*
 * @test
 * @summary com.sun.crypto.provider.ARCFOURCipher conformance: hierarchy and declared members via reflection.
 * @run main ARCFOURCipherTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ARCFOURCipherTest {
    static int passed;
    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); passed++; }
    static Class<?> load(String n) throws Exception {
        try { return Class.forName(n, false, null); } catch (Throwable t) {}
        try { return Class.forName(n, false, ClassLoader.getSystemClassLoader()); } catch (Throwable t) {}
        File jdk = new File(System.getProperty("java.home")).getParentFile();
        File sa = new File(new File(jdk, "lib"), "sa-jdi.jar");
        return Class.forName(n, false, new URLClassLoader(new URL[]{sa.toURI().toURL()}, ClassLoader.getSystemClassLoader()));
    }
    static boolean hasCtor(Class<?> c, String... p) {
        for (Constructor<?> k : c.getDeclaredConstructors()) {
            if (k.isSynthetic()) continue;
            Class<?>[] a = k.getParameterTypes();
            if (a.length != p.length) continue;
            boolean ok = true;
            for (int i = 0; i < a.length; i++) if (!a[i].getName().equals(p[i])) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }
    public static void main(String[] args) throws Exception {
        Class<?> c = load("com.sun.crypto.provider.ARCFOURCipher");
        check(c.getName().equals("com.sun.crypto.provider.ARCFOURCipher"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("javax.crypto.CipherSpi"), "superclass javax.crypto.CipherSpi");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("crypt"), "declares crypt");
        check(ms.contains("engineDoFinal"), "declares engineDoFinal");
        check(ms.contains("engineGetBlockSize"), "declares engineGetBlockSize");
        check(ms.contains("engineGetIV"), "declares engineGetIV");
        check(ms.contains("engineGetKeySize"), "declares engineGetKeySize");
        check(ms.contains("engineGetOutputSize"), "declares engineGetOutputSize");
        check(ms.contains("engineGetParameters"), "declares engineGetParameters");
        check(ms.contains("engineInit"), "declares engineInit");
        check(ms.contains("engineSetMode"), "declares engineSetMode");
        check(ms.contains("engineSetPadding"), "declares engineSetPadding");
        check(ms.contains("engineUnwrap"), "declares engineUnwrap");
        check(ms.contains("engineUpdate"), "declares engineUpdate");
        check(ms.contains("engineWrap"), "declares engineWrap");
        check(ms.contains("getEncodedKey"), "declares getEncodedKey");
        check(ms.contains("init"), "declares init");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("S"), "declares field S");
        check(fs.contains("is"), "declares field is");
        check(fs.contains("js"), "declares field js");
        check(fs.contains("lastKey"), "declares field lastKey");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
