/*
 * @test
 * @summary jdk.nashorn.internal.runtime.options.Options conformance: hierarchy and declared members via reflection.
 * @run main OptionsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class OptionsTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.options.Options");
        check(c.getName().equals("jdk.nashorn.internal.runtime.options.Options"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addSystemProperties"), "declares addSystemProperties");
        check(ms.contains("checkPropertyName"), "declares checkPropertyName");
        check(ms.contains("createOption"), "declares createOption");
        check(ms.contains("createPropertyReadAccCtxt"), "declares createPropertyReadAccCtxt");
        check(ms.contains("displayHelp"), "declares displayHelp");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getArguments"), "declares getArguments");
        check(ms.contains("getBoolean"), "declares getBoolean");
        check(ms.contains("getBooleanProperty"), "declares getBooleanProperty");
        check(ms.contains("getFiles"), "declares getFiles");
        check(ms.contains("getIntProperty"), "declares getIntProperty");
        check(ms.contains("getInteger"), "declares getInteger");
        check(ms.contains("getMsg"), "declares getMsg");
        check(ms.contains("getOptionTemplateByKey"), "declares getOptionTemplateByKey");
        check(ms.contains("getOptionTemplateByName"), "declares getOptionTemplateByName");
        check(ms.contains("getResource"), "declares getResource");
        check(ms.contains("getString"), "declares getString");
        check(ms.contains("getStringProperty"), "declares getStringProperty");
        check(ms.contains("getValidOptions"), "declares getValidOptions");
        check(ms.contains("initProps"), "declares initProps");
        check(ms.contains("key"), "declares key");
        check(ms.contains("process"), "declares process");
        check(ms.contains("processArgList"), "declares processArgList");
        check(ms.contains("set"), "declares set");
        check(ms.contains("toString"), "declares toString");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("MESSAGES_RESOURCE"), "declares field MESSAGES_RESOURCE");
        check(fs.contains("NASHORN_ARGS_PREPEND_PROPERTY"), "declares field NASHORN_ARGS_PREPEND_PROPERTY");
        check(fs.contains("NASHORN_ARGS_PROPERTY"), "declares field NASHORN_ARGS_PROPERTY");
        check(fs.contains("READ_PROPERTY_ACC_CTXT"), "declares field READ_PROPERTY_ACC_CTXT");
        check(fs.contains("arguments"), "declares field arguments");
        check(fs.contains("bundle"), "declares field bundle");
        check(fs.contains("definePropPrefix"), "declares field definePropPrefix");
        check(fs.contains("definePropTemplate"), "declares field definePropTemplate");
        check(fs.contains("err"), "declares field err");
        check(fs.contains("files"), "declares field files");
        check(fs.contains("helpOptionTemplate"), "declares field helpOptionTemplate");
        check(fs.contains("options"), "declares field options");
        check(fs.contains("resource"), "declares field resource");
        check(fs.contains("usage"), "declares field usage");
        check(fs.contains("validOptions"), "declares field validOptions");
        check(hasCtor(c, "java.lang.String"), "declares ctor(java.lang.String)");
        check(hasCtor(c, "java.lang.String", "java.io.PrintWriter"), "declares ctor(java.lang.String,java.io.PrintWriter)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
