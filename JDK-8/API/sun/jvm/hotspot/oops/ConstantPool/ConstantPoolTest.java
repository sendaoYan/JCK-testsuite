/*
 * @test
 * @summary sun.jvm.hotspot.oops.ConstantPool conformance: hierarchy and declared members via reflection.
 * @run main ConstantPoolTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ConstantPoolTest {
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
        Class<?> c = load("sun.jvm.hotspot.oops.ConstantPool");
        check(c.getName().equals("sun.jvm.hotspot.oops.ConstantPool"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.oops.Metadata"), "superclass sun.jvm.hotspot.oops.Metadata");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("sun.jvm.hotspot.runtime.ClassConstants"), "implements sun.jvm.hotspot.runtime.ClassConstants");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("debugMessage"), "declares debugMessage");
        check(ms.contains("decodeInvokedynamicIndex"), "declares decodeInvokedynamicIndex");
        check(ms.contains("extractHighShortFromInt"), "declares extractHighShortFromInt");
        check(ms.contains("extractLowShortFromInt"), "declares extractLowShortFromInt");
        check(ms.contains("getAddressAtRaw"), "declares getAddressAtRaw");
        check(ms.contains("getBootstrapSpecifierAt"), "declares getBootstrapSpecifierAt");
        check(ms.contains("getCache"), "declares getCache");
        check(ms.contains("getDoubleAt"), "declares getDoubleAt");
        check(ms.contains("getElementSize"), "declares getElementSize");
        check(ms.contains("getFieldOrMethodAt"), "declares getFieldOrMethodAt");
        check(ms.contains("getFieldOrMethodKlassRefAt"), "declares getFieldOrMethodKlassRefAt");
        check(ms.contains("getFieldRefAt"), "declares getFieldRefAt");
        check(ms.contains("getFloatAt"), "declares getFloatAt");
        check(ms.contains("getIntAt"), "declares getIntAt");
        check(ms.contains("getKlassAt"), "declares getKlassAt");
        check(ms.contains("getKlassNameAt"), "declares getKlassNameAt");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getLongAt"), "declares getLongAt");
        check(ms.contains("getMethodHandleIndexAt"), "declares getMethodHandleIndexAt");
        check(ms.contains("getMethodHandleRefKindAt"), "declares getMethodHandleRefKindAt");
        check(ms.contains("getMethodRefAt"), "declares getMethodRefAt");
        check(ms.contains("getMethodTypeIndexAt"), "declares getMethodTypeIndexAt");
        check(ms.contains("getNameAndTypeAt"), "declares getNameAndTypeAt");
        check(ms.contains("getNameAndTypeRefIndexAt"), "declares getNameAndTypeRefIndexAt");
        check(ms.contains("getNameRefAt"), "declares getNameRefAt");
        check(ms.contains("getNameRefIndexAt"), "declares getNameRefIndexAt");
        check(ms.contains("getOperands"), "declares getOperands");
        check(ms.contains("getPoolHolder"), "declares getPoolHolder");
        check(ms.contains("getResolvedReferences"), "declares getResolvedReferences");
        check(ms.contains("getSignatureRefAt"), "declares getSignatureRefAt");
        check(ms.contains("getSignatureRefIndexAt"), "declares getSignatureRefIndexAt");
        check(ms.contains("getSize"), "declares getSize");
        check(ms.contains("getSlotAt"), "declares getSlotAt");
        check(ms.contains("getSymbolAt"), "declares getSymbolAt");
        check(ms.contains("getTagAt"), "declares getTagAt");
        check(ms.contains("getTags"), "declares getTags");
        check(ms.contains("getUnresolvedStringAt"), "declares getUnresolvedStringAt");
        check(ms.contains("implGetNameRefAt"), "declares implGetNameRefAt");
        check(ms.contains("implGetSignatureRefAt"), "declares implGetSignatureRefAt");
        check(ms.contains("implNameAndTypeRefIndexAt"), "declares implNameAndTypeRefIndexAt");
        check(ms.contains("indexOffset"), "declares indexOffset");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("invokeDynamicNameAndTypeRefIndexAt"), "declares invokeDynamicNameAndTypeRefIndexAt");
        check(ms.contains("invokedynamicCPCacheEntryAt"), "declares invokedynamicCPCacheEntryAt");
        check(ms.contains("invokedynamicCPCacheIndex"), "declares invokedynamicCPCacheIndex");
        check(ms.contains("isConstantPool"), "declares isConstantPool");
        check(ms.contains("isInvokedynamicIndex"), "declares isInvokedynamicIndex");
        check(ms.contains("iterateFields"), "declares iterateFields");
        check(ms.contains("nameForTag"), "declares nameForTag");
        check(ms.contains("objectToCPIndex"), "declares objectToCPIndex");
        check(ms.contains("printValueOn"), "declares printValueOn");
        check(ms.contains("referenceMap"), "declares referenceMap");
        check(ms.contains("remapInstructionOperandFromCache"), "declares remapInstructionOperandFromCache");
        check(ms.contains("uncachedGetNameRefAt"), "declares uncachedGetNameRefAt");
        check(ms.contains("uncachedGetSignatureRefAt"), "declares uncachedGetSignatureRefAt");
        check(ms.contains("writeBytes"), "declares writeBytes");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("DEBUG"), "declares field DEBUG");
        check(fs.contains("INDY_ARGC_OFFSET"), "declares field INDY_ARGC_OFFSET");
        check(fs.contains("INDY_ARGV_OFFSET"), "declares field INDY_ARGV_OFFSET");
        check(fs.contains("INDY_BSM_OFFSET"), "declares field INDY_BSM_OFFSET");
        check(fs.contains("cache"), "declares field cache");
        check(fs.contains("elementSize"), "declares field elementSize");
        check(fs.contains("headerSize"), "declares field headerSize");
        check(fs.contains("length"), "declares field length");
        check(fs.contains("nameForTag"), "declares field nameForTag");
        check(fs.contains("operands"), "declares field operands");
        check(fs.contains("poolHolder"), "declares field poolHolder");
        check(fs.contains("referenceMap"), "declares field referenceMap");
        check(fs.contains("resolvedReferences"), "declares field resolvedReferences");
        check(fs.contains("tags"), "declares field tags");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
