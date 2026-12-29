/*
 * @test
 * @summary sun.jvm.hotspot.debugger.DebuggerBase conformance: hierarchy and declared members via reflection.
 * @run main DebuggerBaseTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class DebuggerBaseTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.DebuggerBase");
        check(c.getName().equals("sun.jvm.hotspot.debugger.DebuggerBase"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.debugger.Debugger"), "implements sun.jvm.hotspot.debugger.Debugger");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("checkConfigured"), "declares checkConfigured");
        check(ms.contains("checkJavaConfigured"), "declares checkJavaConfigured");
        check(ms.contains("clearCache"), "declares clearCache");
        check(ms.contains("configureJavaPrimitiveTypeSizes"), "declares configureJavaPrimitiveTypeSizes");
        check(ms.contains("disableCache"), "declares disableCache");
        check(ms.contains("enableCache"), "declares enableCache");
        check(ms.contains("getHeapOopSize"), "declares getHeapOopSize");
        check(ms.contains("getJBooleanSize"), "declares getJBooleanSize");
        check(ms.contains("getJByteSize"), "declares getJByteSize");
        check(ms.contains("getJCharSize"), "declares getJCharSize");
        check(ms.contains("getJDoubleSize"), "declares getJDoubleSize");
        check(ms.contains("getJFloatSize"), "declares getJFloatSize");
        check(ms.contains("getJIntSize"), "declares getJIntSize");
        check(ms.contains("getJLongSize"), "declares getJLongSize");
        check(ms.contains("getJShortSize"), "declares getJShortSize");
        check(ms.contains("getKlassPtrSize"), "declares getKlassPtrSize");
        check(ms.contains("getNarrowKlassBase"), "declares getNarrowKlassBase");
        check(ms.contains("getNarrowKlassShift"), "declares getNarrowKlassShift");
        check(ms.contains("getNarrowOopBase"), "declares getNarrowOopBase");
        check(ms.contains("getNarrowOopShift"), "declares getNarrowOopShift");
        check(ms.contains("initCache"), "declares initCache");
        check(ms.contains("invalidatePageCache"), "declares invalidatePageCache");
        check(ms.contains("parseCacheNumPagesProperty"), "declares parseCacheNumPagesProperty");
        check(ms.contains("putHeapConst"), "declares putHeapConst");
        check(ms.contains("readAddressValue"), "declares readAddressValue");
        check(ms.contains("readBytes"), "declares readBytes");
        check(ms.contains("readCInteger"), "declares readCInteger");
        check(ms.contains("readCompKlassAddressValue"), "declares readCompKlassAddressValue");
        check(ms.contains("readCompOopAddressValue"), "declares readCompOopAddressValue");
        check(ms.contains("readJBoolean"), "declares readJBoolean");
        check(ms.contains("readJByte"), "declares readJByte");
        check(ms.contains("readJChar"), "declares readJChar");
        check(ms.contains("readJDouble"), "declares readJDouble");
        check(ms.contains("readJFloat"), "declares readJFloat");
        check(ms.contains("readJInt"), "declares readJInt");
        check(ms.contains("readJLong"), "declares readJLong");
        check(ms.contains("readJShort"), "declares readJShort");
        check(ms.contains("setBigEndian"), "declares setBigEndian");
        check(ms.contains("writeAddressValue"), "declares writeAddressValue");
        check(ms.contains("writeBytes"), "declares writeBytes");
        check(ms.contains("writeCInteger"), "declares writeCInteger");
        check(ms.contains("writeJBoolean"), "declares writeJBoolean");
        check(ms.contains("writeJByte"), "declares writeJByte");
        check(ms.contains("writeJChar"), "declares writeJChar");
        check(ms.contains("writeJDouble"), "declares writeJDouble");
        check(ms.contains("writeJFloat"), "declares writeJFloat");
        check(ms.contains("writeJInt"), "declares writeJInt");
        check(ms.contains("writeJLong"), "declares writeJLong");
        check(ms.contains("writeJShort"), "declares writeJShort");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("bigEndian"), "declares field bigEndian");
        check(fs.contains("cache"), "declares field cache");
        check(fs.contains("heapOopSize"), "declares field heapOopSize");
        check(fs.contains("javaPrimitiveTypesConfigured"), "declares field javaPrimitiveTypesConfigured");
        check(fs.contains("jbooleanSize"), "declares field jbooleanSize");
        check(fs.contains("jbyteSize"), "declares field jbyteSize");
        check(fs.contains("jcharSize"), "declares field jcharSize");
        check(fs.contains("jdoubleSize"), "declares field jdoubleSize");
        check(fs.contains("jfloatSize"), "declares field jfloatSize");
        check(fs.contains("jintSize"), "declares field jintSize");
        check(fs.contains("jlongSize"), "declares field jlongSize");
        check(fs.contains("jshortSize"), "declares field jshortSize");
        check(fs.contains("klassPtrSize"), "declares field klassPtrSize");
        check(fs.contains("machDesc"), "declares field machDesc");
        check(fs.contains("narrowKlassBase"), "declares field narrowKlassBase");
        check(fs.contains("narrowKlassShift"), "declares field narrowKlassShift");
        check(fs.contains("narrowOopBase"), "declares field narrowOopBase");
        check(fs.contains("narrowOopShift"), "declares field narrowOopShift");
        check(fs.contains("oopSize"), "declares field oopSize");
        check(fs.contains("useFastAccessors"), "declares field useFastAccessors");
        check(fs.contains("utils"), "declares field utils");
        check(hasCtor(c), "declares ctor()");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
