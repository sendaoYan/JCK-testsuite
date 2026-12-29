/*
 * @test
 * @summary sun.jvm.hotspot.runtime.SignatureIterator conformance: hierarchy and declared members via reflection.
 * @run main SignatureIteratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SignatureIteratorTest {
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
        Class<?> c = load("sun.jvm.hotspot.runtime.SignatureIterator");
        check(c.getName().equals("sun.jvm.hotspot.runtime.SignatureIterator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkSignatureEnd"), "declares checkSignatureEnd");
        check(ms.contains("dispatchField"), "declares dispatchField");
        check(ms.contains("doArray"), "declares doArray");
        check(ms.contains("doBool"), "declares doBool");
        check(ms.contains("doByte"), "declares doByte");
        check(ms.contains("doChar"), "declares doChar");
        check(ms.contains("doDouble"), "declares doDouble");
        check(ms.contains("doFloat"), "declares doFloat");
        check(ms.contains("doInt"), "declares doInt");
        check(ms.contains("doLong"), "declares doLong");
        check(ms.contains("doObject"), "declares doObject");
        check(ms.contains("doShort"), "declares doShort");
        check(ms.contains("doVoid"), "declares doVoid");
        check(ms.contains("expect"), "declares expect");
        check(ms.contains("isReturnType"), "declares isReturnType");
        check(ms.contains("iterate"), "declares iterate");
        check(ms.contains("iterateParameters"), "declares iterateParameters");
        check(ms.contains("iterateReturntype"), "declares iterateReturntype");
        check(ms.contains("parameterIndex"), "declares parameterIndex");
        check(ms.contains("parseType"), "declares parseType");
        check(ms.contains("skipOptionalSize"), "declares skipOptionalSize");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("_index"), "declares field _index");
        check(fs.contains("_parameter_index"), "declares field _parameter_index");
        check(fs.contains("_signature"), "declares field _signature");
        check(hasCtor(c, "sun.jvm.hotspot.oops.Symbol"), "declares ctor(sun.jvm.hotspot.oops.Symbol)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
