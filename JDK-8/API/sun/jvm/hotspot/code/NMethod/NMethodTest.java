/*
 * @test
 * @summary sun.jvm.hotspot.code.NMethod conformance: hierarchy and declared members via reflection.
 * @run main NMethodTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NMethodTest {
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
        Class<?> c = load("sun.jvm.hotspot.code.NMethod");
        check(c.getName().equals("sun.jvm.hotspot.code.NMethod"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("sun.jvm.hotspot.code.CodeBlob"), "superclass sun.jvm.hotspot.code.CodeBlob");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("canBeDeoptimized"), "declares canBeDeoptimized");
        check(ms.contains("constantsBegin"), "declares constantsBegin");
        check(ms.contains("constantsContains"), "declares constantsContains");
        check(ms.contains("constantsEnd"), "declares constantsEnd");
        check(ms.contains("constantsSize"), "declares constantsSize");
        check(ms.contains("deoptHandlerBegin"), "declares deoptHandlerBegin");
        check(ms.contains("deoptMhHandlerBegin"), "declares deoptMhHandlerBegin");
        check(ms.contains("dependenciesBegin"), "declares dependenciesBegin");
        check(ms.contains("dependenciesEnd"), "declares dependenciesEnd");
        check(ms.contains("dependenciesSize"), "declares dependenciesSize");
        check(ms.contains("dumpReplayData"), "declares dumpReplayData");
        check(ms.contains("exceptionBegin"), "declares exceptionBegin");
        check(ms.contains("find_pc_desc"), "declares find_pc_desc");
        check(ms.contains("find_pc_desc_internal"), "declares find_pc_desc_internal");
        check(ms.contains("flagsToString"), "declares flagsToString");
        check(ms.contains("getAddress"), "declares getAddress");
        check(ms.contains("getCompLevel"), "declares getCompLevel");
        check(ms.contains("getDeoptMhOffset"), "declares getDeoptMhOffset");
        check(ms.contains("getDeoptOffset"), "declares getDeoptOffset");
        check(ms.contains("getDependenciesOffset"), "declares getDependenciesOffset");
        check(ms.contains("getEntryBCI"), "declares getEntryBCI");
        check(ms.contains("getEntryBCIOffset"), "declares getEntryBCIOffset");
        check(ms.contains("getEntryPoint"), "declares getEntryPoint");
        check(ms.contains("getEntryPointOffset"), "declares getEntryPointOffset");
        check(ms.contains("getExceptionOffset"), "declares getExceptionOffset");
        check(ms.contains("getHandlerTableOffset"), "declares getHandlerTableOffset");
        check(ms.contains("getMetadataAt"), "declares getMetadataAt");
        check(ms.contains("getMetadataLength"), "declares getMetadataLength");
        check(ms.contains("getMetadataOffset"), "declares getMetadataOffset");
        check(ms.contains("getMethod"), "declares getMethod");
        check(ms.contains("getMethodAt"), "declares getMethodAt");
        check(ms.contains("getMethodOffset"), "declares getMethodOffset");
        check(ms.contains("getNMethodEndOffset"), "declares getNMethodEndOffset");
        check(ms.contains("getName"), "declares getName");
        check(ms.contains("getNulChkTableOffset"), "declares getNulChkTableOffset");
        check(ms.contains("getOSREntryBCI"), "declares getOSREntryBCI");
        check(ms.contains("getOSREntryPointOffset"), "declares getOSREntryPointOffset");
        check(ms.contains("getOSRLink"), "declares getOSRLink");
        check(ms.contains("getOopAt"), "declares getOopAt");
        check(ms.contains("getOopsLength"), "declares getOopsLength");
        check(ms.contains("getOopsOffset"), "declares getOopsOffset");
        check(ms.contains("getPCDescAt"), "declares getPCDescAt");
        check(ms.contains("getPCDescNearDbg"), "declares getPCDescNearDbg");
        check(ms.contains("getSafepoints"), "declares getSafepoints");
        check(ms.contains("getScavengeRootLink"), "declares getScavengeRootLink");
        check(ms.contains("getScavengeRootState"), "declares getScavengeRootState");
        check(ms.contains("getScopeDescAt"), "declares getScopeDescAt");
        check(ms.contains("getScopeDescNearDbg"), "declares getScopeDescNearDbg");
        check(ms.contains("getScopesDataOffset"), "declares getScopesDataOffset");
        check(ms.contains("getScopesPCsOffset"), "declares getScopesPCsOffset");
        check(ms.contains("getStubOffset"), "declares getStubOffset");
        check(ms.contains("getVerifiedEntryPoint"), "declares getVerifiedEntryPoint");
        check(ms.contains("getVerifiedEntryPointOffset"), "declares getVerifiedEntryPointOffset");
        check(ms.contains("handlerTableBegin"), "declares handlerTableBegin");
        check(ms.contains("handlerTableContains"), "declares handlerTableContains");
        check(ms.contains("handlerTableEnd"), "declares handlerTableEnd");
        check(ms.contains("handlerTableSize"), "declares handlerTableSize");
        check(ms.contains("initialize"), "declares initialize");
        check(ms.contains("instsBegin"), "declares instsBegin");
        check(ms.contains("instsContains"), "declares instsContains");
        check(ms.contains("instsEnd"), "declares instsEnd");
        check(ms.contains("instsSize"), "declares instsSize");
        check(ms.contains("isDeoptEntry"), "declares isDeoptEntry");
        check(ms.contains("isDeoptMhEntry"), "declares isDeoptMhEntry");
        check(ms.contains("isDeoptPc"), "declares isDeoptPc");
        check(ms.contains("isJavaMethod"), "declares isJavaMethod");
        check(ms.contains("isLockedByVM"), "declares isLockedByVM");
        check(ms.contains("isMethodHandleReturn"), "declares isMethodHandleReturn");
        check(ms.contains("isNMethod"), "declares isNMethod");
        check(ms.contains("isNativeMethod"), "declares isNativeMethod");
        check(ms.contains("isOSRMethod"), "declares isOSRMethod");
        check(ms.contains("isZombie"), "declares isZombie");
        check(ms.contains("match_desc"), "declares match_desc");
        check(ms.contains("metadataBegin"), "declares metadataBegin");
        check(ms.contains("metadataContains"), "declares metadataContains");
        check(ms.contains("metadataEnd"), "declares metadataEnd");
        check(ms.contains("metadataSize"), "declares metadataSize");
        check(ms.contains("nulChkTableBegin"), "declares nulChkTableBegin");
        check(ms.contains("nulChkTableContains"), "declares nulChkTableContains");
        check(ms.contains("nulChkTableEnd"), "declares nulChkTableEnd");
        check(ms.contains("nulChkTableSize"), "declares nulChkTableSize");
        check(ms.contains("oopsBegin"), "declares oopsBegin");
        check(ms.contains("oopsContains"), "declares oopsContains");
        check(ms.contains("oopsEnd"), "declares oopsEnd");
        check(ms.contains("oopsSize"), "declares oopsSize");
        check(ms.contains("origPCOffset"), "declares origPCOffset");
        check(ms.contains("pc_desc_at"), "declares pc_desc_at");
        check(ms.contains("pc_desc_near"), "declares pc_desc_near");
        check(ms.contains("print"), "declares print");
        check(ms.contains("printComponentsOn"), "declares printComponentsOn");
        check(ms.contains("scope_desc_in"), "declares scope_desc_in");
        check(ms.contains("scopesDataBegin"), "declares scopesDataBegin");
        check(ms.contains("scopesDataContains"), "declares scopesDataContains");
        check(ms.contains("scopesDataEnd"), "declares scopesDataEnd");
        check(ms.contains("scopesDataSize"), "declares scopesDataSize");
        check(ms.contains("scopesPCsBegin"), "declares scopesPCsBegin");
        check(ms.contains("scopesPCsContains"), "declares scopesPCsContains");
        check(ms.contains("scopesPCsEnd"), "declares scopesPCsEnd");
        check(ms.contains("scopesPCsSize"), "declares scopesPCsSize");
        check(ms.contains("stubBegin"), "declares stubBegin");
        check(ms.contains("stubContains"), "declares stubContains");
        check(ms.contains("stubEnd"), "declares stubEnd");
        check(ms.contains("stubSize"), "declares stubSize");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("totalSize"), "declares totalSize");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("compLevelField"), "declares field compLevelField");
        check(fs.contains("deoptMhOffsetField"), "declares field deoptMhOffsetField");
        check(fs.contains("deoptOffsetField"), "declares field deoptOffsetField");
        check(fs.contains("dependenciesOffsetField"), "declares field dependenciesOffsetField");
        check(fs.contains("entryBCIField"), "declares field entryBCIField");
        check(fs.contains("entryPointField"), "declares field entryPointField");
        check(fs.contains("exceptionOffsetField"), "declares field exceptionOffsetField");
        check(fs.contains("handlerTableOffsetField"), "declares field handlerTableOffsetField");
        check(fs.contains("lockCountField"), "declares field lockCountField");
        check(fs.contains("metadataOffsetField"), "declares field metadataOffsetField");
        check(fs.contains("methodField"), "declares field methodField");
        check(fs.contains("nmethodEndOffsetField"), "declares field nmethodEndOffsetField");
        check(fs.contains("nulChkTableOffsetField"), "declares field nulChkTableOffsetField");
        check(fs.contains("oopsOffsetField"), "declares field oopsOffsetField");
        check(fs.contains("origPCOffsetField"), "declares field origPCOffsetField");
        check(fs.contains("osrEntryPointField"), "declares field osrEntryPointField");
        check(fs.contains("osrLinkField"), "declares field osrLinkField");
        check(fs.contains("pcDescSize"), "declares field pcDescSize");
        check(fs.contains("scavengeRootLinkField"), "declares field scavengeRootLinkField");
        check(fs.contains("scavengeRootStateField"), "declares field scavengeRootStateField");
        check(fs.contains("scopesDataOffsetField"), "declares field scopesDataOffsetField");
        check(fs.contains("scopesPCsOffsetField"), "declares field scopesPCsOffsetField");
        check(fs.contains("stackTraversalMarkField"), "declares field stackTraversalMarkField");
        check(fs.contains("stubOffsetField"), "declares field stubOffsetField");
        check(fs.contains("verifiedEntryPointField"), "declares field verifiedEntryPointField");
        check(hasCtor(c, "sun.jvm.hotspot.debugger.Address"), "declares ctor(sun.jvm.hotspot.debugger.Address)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
