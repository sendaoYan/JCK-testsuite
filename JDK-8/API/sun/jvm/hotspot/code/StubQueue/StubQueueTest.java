/*
 * @test
 * @summary sun.jvm.hotspot.code.StubQueue conformance: hierarchy and declared members via reflection.
 * @run main StubQueueTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class StubQueueTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.StubQueue");
        check(c.getName().equals("sun.jvm.hotspot.code.StubQueue"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.runtime.VMObject"), "superclass sun.jvm.hotspot.runtime.VMObject");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkIndex"), "declares checkIndex");
        check(ms.contains("contains"), "declares contains");
        check(ms.contains("getBufferLimit"), "declares getBufferLimit");
        check(ms.contains("getFirst"), "declares getFirst");
        check(ms.contains("getIndexOf"), "declares getIndexOf");
        check(ms.contains("getNext"), "declares getNext");
        check(ms.contains("getNumberOfStubs"), "declares getNumberOfStubs");
        check(ms.contains("getPrev"), "declares getPrev");
        check(ms.contains("getQueueBegin"), "declares getQueueBegin");
        check(ms.contains("getQueueEnd"), "declares getQueueEnd");
        check(ms.contains("getStubAt"), "declares getStubAt");
        check(ms.contains("getStubBuffer"), "declares getStubBuffer");
        check(ms.contains("getStubContaining"), "declares getStubContaining");
        check(ms.contains("getStubSize"), "declares getStubSize");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("stubContains"), "declares stubContains");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bufferLimitField"), "declares field bufferLimitField");
        check(fs.contains("numberOfStubsField"), "declares field numberOfStubsField");
        check(fs.contains("queueBeginField"), "declares field queueBeginField");
        check(fs.contains("queueEndField"), "declares field queueEndField");
        check(fs.contains("stubBufferField"), "declares field stubBufferField");
        check(fs.contains("stubType"), "declares field stubType");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address", "java.lang.Class"), "declares ctor(sun.jvm.hotspot.debugger.Address,java.lang.Class)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
