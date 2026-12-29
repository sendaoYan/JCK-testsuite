/*
 * @test
 * @summary sun.jvm.hotspot.code.Location conformance: hierarchy and declared members via reflection.
 * @run main LocationTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class LocationTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.Location");
        check(c.getName().equals("sun.jvm.hotspot.code.Location"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("getOffset"), "declares getOffset");
        check(ms.contains("getRegisterNumber"), "declares getRegisterNumber");
        check(ms.contains("getStackOffset"), "declares getStackOffset");
        check(ms.contains("getType"), "declares getType");
        check(ms.contains("getWhere"), "declares getWhere");
        check(ms.contains("holdsAddr"), "declares holdsAddr");
        check(ms.contains("holdsDouble"), "declares holdsDouble");
        check(ms.contains("holdsFloat"), "declares holdsFloat");
        check(ms.contains("holdsInt"), "declares holdsInt");
        check(ms.contains("holdsLong"), "declares holdsLong");
        check(ms.contains("holdsNarrowOop"), "declares holdsNarrowOop");
        check(ms.contains("holdsOop"), "declares holdsOop");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("isIllegal"), "declares isIllegal");
        check(ms.contains("isRegister"), "declares isRegister");
        check(ms.contains("isStack"), "declares isStack");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printOn"), "declares printOn");
        check(ms.contains("setOffset"), "declares setOffset");
        check(ms.contains("setType"), "declares setType");
        check(ms.contains("setWhere"), "declares setWhere");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("OFFSET_MASK"), "declares field OFFSET_MASK");
        check(fs.contains("OFFSET_SHIFT"), "declares field OFFSET_SHIFT");
        check(fs.contains("TYPE_ADDR"), "declares field TYPE_ADDR");
        check(fs.contains("TYPE_DBL"), "declares field TYPE_DBL");
        check(fs.contains("TYPE_FLOAT_IN_DBL"), "declares field TYPE_FLOAT_IN_DBL");
        check(fs.contains("TYPE_INT_IN_LONG"), "declares field TYPE_INT_IN_LONG");
        check(fs.contains("TYPE_INVALID"), "declares field TYPE_INVALID");
        check(fs.contains("TYPE_LNG"), "declares field TYPE_LNG");
        check(fs.contains("TYPE_MASK"), "declares field TYPE_MASK");
        check(fs.contains("TYPE_NARROWOOP"), "declares field TYPE_NARROWOOP");
        check(fs.contains("TYPE_NORMAL"), "declares field TYPE_NORMAL");
        check(fs.contains("TYPE_OOP"), "declares field TYPE_OOP");
        check(fs.contains("TYPE_SHIFT"), "declares field TYPE_SHIFT");
        check(fs.contains("WHERE_IN_REGISTER"), "declares field WHERE_IN_REGISTER");
        check(fs.contains("WHERE_MASK"), "declares field WHERE_MASK");
        check(fs.contains("WHERE_ON_STACK"), "declares field WHERE_ON_STACK");
        check(fs.contains("WHERE_SHIFT"), "declares field WHERE_SHIFT");
        check(fs.contains("value"), "declares field value");
        check(hasCtor(c, "sun.jvm.hotspot.code.DebugInfoReadStream"), "declares ctor(sun.jvm.hotspot.code.DebugInfoReadStream)");
        check(hasCtor(c, "sun.jvm.hotspot.code.Location$Where", "sun.jvm.hotspot.code.Location$Type", "int"), "declares ctor(sun.jvm.hotspot.code.Location$Where,sun.jvm.hotspot.code.Location$Type,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
