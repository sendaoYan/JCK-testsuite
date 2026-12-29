/*
 * @test
 * @summary jdk.nashorn.internal.runtime.PropertyHashMap conformance: hierarchy and declared members via reflection.
 * @run main PropertyHashMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PropertyHashMapTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.PropertyHashMap");
        check(c.getName().equals("jdk.nashorn.internal.runtime.PropertyHashMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.util.Map"), "implements java.util.Map");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addNoClone"), "declares addNoClone");
        check(ms.contains("binIndex"), "declares binIndex");
        check(ms.contains("binsNeeded"), "declares binsNeeded");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("cloneMap"), "declares cloneMap");
        check(ms.contains("containsKey"), "declares containsKey");
        check(ms.contains("containsValue"), "declares containsValue");
        check(ms.contains("entrySet"), "declares entrySet");
        check(ms.contains("find"), "declares find");
        check(ms.contains("findElement"), "declares findElement");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getProperties"), "declares getProperties");
        check(ms.contains("immutableAdd"), "declares immutableAdd");
        check(ms.contains("immutableRemove"), "declares immutableRemove");
        check(ms.contains("immutableReplace"), "declares immutableReplace");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("keySet"), "declares keySet");
        check(ms.contains("put"), "declares put");
        check(ms.contains("putAll"), "declares putAll");
        check(ms.contains("rehash"), "declares rehash");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeFromList"), "declares removeFromList");
        check(ms.contains("replaceInList"), "declares replaceInList");
        check(ms.contains("replaceNoClone"), "declares replaceNoClone");
        check(ms.contains("size"), "declares size");
        check(ms.contains("threeQuarters"), "declares threeQuarters");
        check(ms.contains("values"), "declares values");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("EMPTY_HASHMAP"), "declares field EMPTY_HASHMAP");
        check(fs.contains("INITIAL_BINS"), "declares field INITIAL_BINS");
        check(fs.contains("LIST_THRESHOLD"), "declares field LIST_THRESHOLD");
        check(fs.contains("bins"), "declares field bins");
        check(fs.contains("list"), "declares field list");
        check(fs.contains("properties"), "declares field properties");
        check(fs.contains("size"), "declares field size");
        check(fs.contains("threshold"), "declares field threshold");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "int", "[Ljdk.nashorn.internal.runtime.PropertyHashMap$Element;", "jdk.nashorn.internal.runtime.PropertyHashMap$Element"), "declares ctor(int,[Ljdk.nashorn.internal.runtime.PropertyHashMap$Element;,jdk.nashorn.internal.runtime.PropertyHashMap$Element)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.PropertyHashMap"), "declares ctor(jdk.nashorn.internal.runtime.PropertyHashMap)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
