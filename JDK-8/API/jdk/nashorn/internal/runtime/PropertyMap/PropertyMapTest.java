/*
 * @test
 * @summary jdk.nashorn.internal.runtime.PropertyMap conformance: hierarchy and declared members via reflection.
 * @run main PropertyMapTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class PropertyMapTest {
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
        Class<?> c = load("jdk.nashorn.internal.runtime.PropertyMap");
        check(c.getName().equals("jdk.nashorn.internal.runtime.PropertyMap"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("java.lang.Object"), "superclass java.lang.Object");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("java.io.Serializable"), "implements java.io.Serializable");
        check(in.contains("java.lang.Iterable"), "implements java.lang.Iterable");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("addAll"), "declares addAll");
        check(ms.contains("addListener"), "declares addListener");
        check(ms.contains("addProperty"), "declares addProperty");
        check(ms.contains("addPropertyBind"), "declares addPropertyBind");
        check(ms.contains("addPropertyInternal"), "declares addPropertyInternal");
        check(ms.contains("addPropertyNoHistory"), "declares addPropertyNoHistory");
        check(ms.contains("addToHistory"), "declares addToHistory");
        check(ms.contains("addToProtoHistory"), "declares addToProtoHistory");
        check(ms.contains("allFrozen"), "declares allFrozen");
        check(ms.contains("anyConfigurable"), "declares anyConfigurable");
        check(ms.contains("changeProto"), "declares changeProto");
        check(ms.contains("checkHistory"), "declares checkHistory");
        check(ms.contains("checkProtoHistory"), "declares checkProtoHistory");
        check(ms.contains("containsArrayKeys"), "declares containsArrayKeys");
        check(ms.contains("deleteProperty"), "declares deleteProperty");
        check(ms.contains("deriveMap"), "declares deriveMap");
        check(ms.contains("diff"), "declares diff");
        check(ms.contains("equalsWithoutType"), "declares equalsWithoutType");
        check(ms.contains("findProperty"), "declares findProperty");
        check(ms.contains("freeze"), "declares freeze");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getClonedCount"), "declares getClonedCount");
        check(ms.contains("getCount"), "declares getCount");
        check(ms.contains("getFreeFieldSlot"), "declares getFreeFieldSlot");
        check(ms.contains("getFreeSpillSlot"), "declares getFreeSpillSlot");
        check(ms.contains("getHistoryHit"), "declares getHistoryHit");
        check(ms.contains("getListenerCount"), "declares getListenerCount");
        check(ms.contains("getProperties"), "declares getProperties");
        check(ms.contains("getProtoHistoryHit"), "declares getProtoHistoryHit");
        check(ms.contains("getProtoInvalidations"), "declares getProtoInvalidations");
        check(ms.contains("getSetProtoNewMapCount"), "declares getSetProtoNewMapCount");
        check(ms.contains("getSharedProtoMap"), "declares getSharedProtoMap");
        check(ms.contains("getSharedProtoSwitchPoint"), "declares getSharedProtoSwitchPoint");
        check(ms.contains("getSwitchPoint"), "declares getSwitchPoint");
        check(ms.contains("invalidateAllProtoSwitchPoints"), "declares invalidateAllProtoSwitchPoints");
        check(ms.contains("invalidateProtoSwitchPoint"), "declares invalidateProtoSwitchPoint");
        check(ms.contains("isExtensible"), "declares isExtensible");
        check(ms.contains("isFrozen"), "declares isFrozen");
        check(ms.contains("isInvalidSharedMapFor"), "declares isInvalidSharedMapFor");
        check(ms.contains("isSealed"), "declares isSealed");
        check(ms.contains("isValidSharedProtoMap"), "declares isValidSharedProtoMap");
        check(ms.contains("iterator"), "declares iterator");
        check(ms.contains("logicalSlotIndex"), "declares logicalSlotIndex");
        check(ms.contains("makeUnsharedCopy"), "declares makeUnsharedCopy");
        check(ms.contains("newFieldCount"), "declares newFieldCount");
        check(ms.contains("newFlags"), "declares newFlags");
        check(ms.contains("newMap"), "declares newMap");
        check(ms.contains("newSpillLength"), "declares newSpillLength");
        check(ms.contains("newUserAccessors"), "declares newUserAccessors");
        check(ms.contains("preventExtensions"), "declares preventExtensions");
        check(ms.contains("propertyAdded"), "declares propertyAdded");
        check(ms.contains("propertyDeleted"), "declares propertyDeleted");
        check(ms.contains("propertyModified"), "declares propertyModified");
        check(ms.contains("protoChanged"), "declares protoChanged");
        check(ms.contains("readObject"), "declares readObject");
        check(ms.contains("replaceProperty"), "declares replaceProperty");
        check(ms.contains("seal"), "declares seal");
        check(ms.contains("setSharedProtoMap"), "declares setSharedProtoMap");
        check(ms.contains("size"), "declares size");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("updateFreeSlots"), "declares updateFreeSlots");
        check(ms.contains("writeObject"), "declares writeObject");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("CONTAINS_ARRAY_KEYS"), "declares field CONTAINS_ARRAY_KEYS");
        check(fs.contains("INITIAL_SOFT_REFERENCE_DERIVATION_LIMIT"), "declares field INITIAL_SOFT_REFERENCE_DERIVATION_LIMIT");
        check(fs.contains("NOT_EXTENSIBLE"), "declares field NOT_EXTENSIBLE");
        check(fs.contains("className"), "declares field className");
        check(fs.contains("clonedCount"), "declares field clonedCount");
        check(fs.contains("count"), "declares field count");
        check(fs.contains("fieldCount"), "declares field fieldCount");
        check(fs.contains("fieldMaximum"), "declares field fieldMaximum");
        check(fs.contains("flags"), "declares field flags");
        check(fs.contains("freeSlots"), "declares field freeSlots");
        check(fs.contains("history"), "declares field history");
        check(fs.contains("historyHit"), "declares field historyHit");
        check(fs.contains("listeners"), "declares field listeners");
        check(fs.contains("properties"), "declares field properties");
        check(fs.contains("protoHistory"), "declares field protoHistory");
        check(fs.contains("protoHistoryHit"), "declares field protoHistoryHit");
        check(fs.contains("protoInvalidations"), "declares field protoInvalidations");
        check(fs.contains("protoSwitches"), "declares field protoSwitches");
        check(fs.contains("serialVersionUID"), "declares field serialVersionUID");
        check(fs.contains("setProtoNewMapCount"), "declares field setProtoNewMapCount");
        check(fs.contains("sharedProtoMap"), "declares field sharedProtoMap");
        check(fs.contains("softReferenceDerivationLimit"), "declares field softReferenceDerivationLimit");
        check(fs.contains("spillLength"), "declares field spillLength");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.PropertyHashMap", "int", "java.lang.String", "int", "int", "int"), "declares ctor(jdk.nashorn.internal.runtime.PropertyHashMap,int,java.lang.String,int,int,int)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.PropertyMap"), "declares ctor(jdk.nashorn.internal.runtime.PropertyMap)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.PropertyMap", "jdk.nashorn.internal.runtime.PropertyHashMap", "int", "int", "int", "int"), "declares ctor(jdk.nashorn.internal.runtime.PropertyMap,jdk.nashorn.internal.runtime.PropertyHashMap,int,int,int,int)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
