/*
 * @test
 * @summary com.sun.tools.internal.ws.processor.generator.JwsImplGenerator conformance: hierarchy and declared members via reflection.
 * @run main JwsImplGeneratorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class JwsImplGeneratorTest {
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
        Class<?> c = load("com.sun.tools.internal.ws.processor.generator.JwsImplGenerator");
        check(c.getName().equals("com.sun.tools.internal.ws.processor.generator.JwsImplGenerator"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.tools.internal.ws.processor.generator.GeneratorBase"), "superclass com.sun.tools.internal.ws.processor.generator.GeneratorBase");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("equalsNSOptional"), "declares equalsNSOptional");
        check(ms.contains("findFile"), "declares findFile");
        check(ms.contains("generate"), "declares generate");
        check(ms.contains("getBindingType"), "declares getBindingType");
        check(ms.contains("getQualifiedFileName"), "declares getQualifiedFileName");
        check(ms.contains("getReturnString"), "declares getReturnString");
        check(ms.contains("makePackageDir"), "declares makePackageDir");
        check(ms.contains("makePackageQualified"), "declares makePackageQualified");
        check(ms.contains("moveToImplDestDir"), "declares moveToImplDestDir");
        check(ms.contains("resolveBindingValue"), "declares resolveBindingValue");
        check(ms.contains("transToValidJavaIdentifier"), "declares transToValidJavaIdentifier");
        check(ms.contains("visit"), "declares visit");
        check(ms.contains("writeBindingTypeAnnotation"), "declares writeBindingTypeAnnotation");
        check(ms.contains("writeWebServiceAnnotation"), "declares writeWebServiceAnnotation");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("TRANSLATION_MAP"), "declares field TRANSLATION_MAP");
        check(fs.contains("implFiles"), "declares field implFiles");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
