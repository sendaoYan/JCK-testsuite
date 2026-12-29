/*
 * @test
 * @summary com.sun.xml.internal.xsom.impl.parser.state.Schema conformance: hierarchy and declared members via reflection.
 * @run main SchemaTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SchemaTest {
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
        Class<?> c = load("com.sun.xml.internal.xsom.impl.parser.state.Schema");
        check(c.getName().equals("com.sun.xml.internal.xsom.impl.parser.state.Schema"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler"), "superclass com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("accepted"), "declares accepted");
        check(ms.contains("action0"), "declares action0");
        check(ms.contains("action1"), "declares action1");
        check(ms.contains("action10"), "declares action10");
        check(ms.contains("action11"), "declares action11");
        check(ms.contains("action12"), "declares action12");
        check(ms.contains("action13"), "declares action13");
        check(ms.contains("action14"), "declares action14");
        check(ms.contains("action15"), "declares action15");
        check(ms.contains("action2"), "declares action2");
        check(ms.contains("action3"), "declares action3");
        check(ms.contains("action4"), "declares action4");
        check(ms.contains("action5"), "declares action5");
        check(ms.contains("action6"), "declares action6");
        check(ms.contains("action7"), "declares action7");
        check(ms.contains("action8"), "declares action8");
        check(ms.contains("action9"), "declares action9");
        check(ms.contains("enterAttribute"), "declares enterAttribute");
        check(ms.contains("enterElement"), "declares enterElement");
        check(ms.contains("getRuntime"), "declares getRuntime");
        check(ms.contains("leaveAttribute"), "declares leaveAttribute");
        check(ms.contains("leaveElement"), "declares leaveElement");
        check(ms.contains("onChildCompleted"), "declares onChildCompleted");
        check(ms.contains("text"), "declares text");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$_ngcc_current_state"), "declares field $_ngcc_current_state");
        check(fs.contains("$localName"), "declares field $localName");
        check(fs.contains("$qname"), "declares field $qname");
        check(fs.contains("$runtime"), "declares field $runtime");
        check(fs.contains("$uri"), "declares field $uri");
        check(fs.contains("ad"), "declares field ad");
        check(fs.contains("afd"), "declares field afd");
        check(fs.contains("ag"), "declares field ag");
        check(fs.contains("anno"), "declares field anno");
        check(fs.contains("blockDefault"), "declares field blockDefault");
        check(fs.contains("ct"), "declares field ct");
        check(fs.contains("defaultValue"), "declares field defaultValue");
        check(fs.contains("e"), "declares field e");
        check(fs.contains("efd"), "declares field efd");
        check(fs.contains("expectedNamespace"), "declares field expectedNamespace");
        check(fs.contains("fa"), "declares field fa");
        check(fs.contains("finalDefault"), "declares field finalDefault");
        check(fs.contains("fixedValue"), "declares field fixedValue");
        check(fs.contains("group"), "declares field group");
        check(fs.contains("includeMode"), "declares field includeMode");
        check(fs.contains("locator"), "declares field locator");
        check(fs.contains("notation"), "declares field notation");
        check(fs.contains("st"), "declares field st");
        check(fs.contains("tns"), "declares field tns");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx", "boolean", "java.lang.String"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx,boolean,java.lang.String)");
        check(hasCtor(c, "com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler", "com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource", "com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx", "int", "boolean", "java.lang.String"), "declares ctor(com.sun.xml.internal.xsom.impl.parser.state.NGCCHandler,com.sun.xml.internal.xsom.impl.parser.state.NGCCEventSource,com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx,int,boolean,java.lang.String)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
