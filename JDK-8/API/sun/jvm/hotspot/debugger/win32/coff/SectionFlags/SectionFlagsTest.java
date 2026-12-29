/*
 * @test
 * @summary sun.jvm.hotspot.debugger.win32.coff.SectionFlags conformance: hierarchy and declared members via reflection.
 * @run main SectionFlagsTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class SectionFlagsTest {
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
        Class<?> c = load("sun.jvm.hotspot.debugger.win32.coff.SectionFlags");
        check(c.getName().equals("sun.jvm.hotspot.debugger.win32.coff.SectionFlags"), "binary name");
        check(c.isInterface() == true, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == true, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() == null, "no superclass");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("IMAGE_SCN_ALIGN_1024BYTES"), "declares field IMAGE_SCN_ALIGN_1024BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_128BYTES"), "declares field IMAGE_SCN_ALIGN_128BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_16BYTES"), "declares field IMAGE_SCN_ALIGN_16BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_1BYTES"), "declares field IMAGE_SCN_ALIGN_1BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_2048BYTES"), "declares field IMAGE_SCN_ALIGN_2048BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_256BYTES"), "declares field IMAGE_SCN_ALIGN_256BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_2BYTES"), "declares field IMAGE_SCN_ALIGN_2BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_32BYTES"), "declares field IMAGE_SCN_ALIGN_32BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_4096BYTES"), "declares field IMAGE_SCN_ALIGN_4096BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_4BYTES"), "declares field IMAGE_SCN_ALIGN_4BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_512BYTES"), "declares field IMAGE_SCN_ALIGN_512BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_64BYTES"), "declares field IMAGE_SCN_ALIGN_64BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_8192BYTES"), "declares field IMAGE_SCN_ALIGN_8192BYTES");
        check(fs.contains("IMAGE_SCN_ALIGN_8BYTES"), "declares field IMAGE_SCN_ALIGN_8BYTES");
        check(fs.contains("IMAGE_SCN_CNT_CODE"), "declares field IMAGE_SCN_CNT_CODE");
        check(fs.contains("IMAGE_SCN_CNT_INITIALIZED_DATA"), "declares field IMAGE_SCN_CNT_INITIALIZED_DATA");
        check(fs.contains("IMAGE_SCN_CNT_UNINITIALIZED_DATA"), "declares field IMAGE_SCN_CNT_UNINITIALIZED_DATA");
        check(fs.contains("IMAGE_SCN_LNK_COMDAT"), "declares field IMAGE_SCN_LNK_COMDAT");
        check(fs.contains("IMAGE_SCN_LNK_INFO"), "declares field IMAGE_SCN_LNK_INFO");
        check(fs.contains("IMAGE_SCN_LNK_NRELOC_OVFL"), "declares field IMAGE_SCN_LNK_NRELOC_OVFL");
        check(fs.contains("IMAGE_SCN_LNK_OTHER"), "declares field IMAGE_SCN_LNK_OTHER");
        check(fs.contains("IMAGE_SCN_LNK_REMOVE"), "declares field IMAGE_SCN_LNK_REMOVE");
        check(fs.contains("IMAGE_SCN_MEM_16BIT"), "declares field IMAGE_SCN_MEM_16BIT");
        check(fs.contains("IMAGE_SCN_MEM_DISCARDABLE"), "declares field IMAGE_SCN_MEM_DISCARDABLE");
        check(fs.contains("IMAGE_SCN_MEM_EXECUTE"), "declares field IMAGE_SCN_MEM_EXECUTE");
        check(fs.contains("IMAGE_SCN_MEM_FARDATA"), "declares field IMAGE_SCN_MEM_FARDATA");
        check(fs.contains("IMAGE_SCN_MEM_LOCKED"), "declares field IMAGE_SCN_MEM_LOCKED");
        check(fs.contains("IMAGE_SCN_MEM_NOT_CACHED"), "declares field IMAGE_SCN_MEM_NOT_CACHED");
        check(fs.contains("IMAGE_SCN_MEM_NOT_PAGED"), "declares field IMAGE_SCN_MEM_NOT_PAGED");
        check(fs.contains("IMAGE_SCN_MEM_PRELOAD"), "declares field IMAGE_SCN_MEM_PRELOAD");
        check(fs.contains("IMAGE_SCN_MEM_PURGEABLE"), "declares field IMAGE_SCN_MEM_PURGEABLE");
        check(fs.contains("IMAGE_SCN_MEM_READ"), "declares field IMAGE_SCN_MEM_READ");
        check(fs.contains("IMAGE_SCN_MEM_SHARED"), "declares field IMAGE_SCN_MEM_SHARED");
        check(fs.contains("IMAGE_SCN_MEM_WRITE"), "declares field IMAGE_SCN_MEM_WRITE");
        check(fs.contains("IMAGE_SCN_TYPE_COPY"), "declares field IMAGE_SCN_TYPE_COPY");
        check(fs.contains("IMAGE_SCN_TYPE_DSECT"), "declares field IMAGE_SCN_TYPE_DSECT");
        check(fs.contains("IMAGE_SCN_TYPE_GROUP"), "declares field IMAGE_SCN_TYPE_GROUP");
        check(fs.contains("IMAGE_SCN_TYPE_NOLOAD"), "declares field IMAGE_SCN_TYPE_NOLOAD");
        check(fs.contains("IMAGE_SCN_TYPE_NO_PAD"), "declares field IMAGE_SCN_TYPE_NO_PAD");
        check(fs.contains("IMAGE_SCN_TYPE_OVER"), "declares field IMAGE_SCN_TYPE_OVER");
        check(fs.contains("IMAGE_SCN_TYPE_REG"), "declares field IMAGE_SCN_TYPE_REG");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
