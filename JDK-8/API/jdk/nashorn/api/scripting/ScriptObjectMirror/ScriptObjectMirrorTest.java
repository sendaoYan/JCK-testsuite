/*
 * @test
 * @summary jdk.nashorn.api.scripting.ScriptObjectMirror conformance: hierarchy and declared members via reflection.
 * @run main ScriptObjectMirrorTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class ScriptObjectMirrorTest {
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
        Class<?> c = load("jdk.nashorn.api.scripting.ScriptObjectMirror");
        check(c.getName().equals("jdk.nashorn.api.scripting.ScriptObjectMirror"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.api.scripting.AbstractJSObject"), "superclass jdk.nashorn.api.scripting.AbstractJSObject");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("javax.script.Bindings"), "implements javax.script.Bindings");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("asJSONCompatible"), "declares asJSONCompatible");
        check(ms.contains("call"), "declares call");
        check(ms.contains("callMember"), "declares callMember");
        check(ms.contains("checkKey"), "declares checkKey");
        check(ms.contains("clear"), "declares clear");
        check(ms.contains("containsKey"), "declares containsKey");
        check(ms.contains("containsValue"), "declares containsValue");
        check(ms.contains("delete"), "declares delete");
        check(ms.contains("entrySet"), "declares entrySet");
        check(ms.contains("equals"), "declares equals");
        check(ms.contains("eval"), "declares eval");
        check(ms.contains("freeze"), "declares freeze");
        check(ms.contains("get"), "declares get");
        check(ms.contains("getCallSiteFlags"), "declares getCallSiteFlags");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getContextAccCtxt"), "declares getContextAccCtxt");
        check(ms.contains("getDefaultValue"), "declares getDefaultValue");
        check(ms.contains("getHomeGlobal"), "declares getHomeGlobal");
        check(ms.contains("getMember"), "declares getMember");
        check(ms.contains("getOwnKeys"), "declares getOwnKeys");
        check(ms.contains("getOwnPropertyDescriptor"), "declares getOwnPropertyDescriptor");
        check(ms.contains("getProto"), "declares getProto");
        check(ms.contains("getScriptObject"), "declares getScriptObject");
        check(ms.contains("getSlot"), "declares getSlot");
        check(ms.contains("hasMember"), "declares hasMember");
        check(ms.contains("hasSlot"), "declares hasSlot");
        check(ms.contains("hashCode"), "declares hashCode");
        check(ms.contains("identical"), "declares identical");
        check(ms.contains("inGlobal"), "declares inGlobal");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("isEmpty"), "declares isEmpty");
        check(ms.contains("isExtensible"), "declares isExtensible");
        check(ms.contains("isFrozen"), "declares isFrozen");
        check(ms.contains("isFunction"), "declares isFunction");
        check(ms.contains("isInstance"), "declares isInstance");
        check(ms.contains("isSealed"), "declares isSealed");
        check(ms.contains("isStrictFunction"), "declares isStrictFunction");
        check(ms.contains("isUndefined"), "declares isUndefined");
        check(ms.contains("keySet"), "declares keySet");
        check(ms.contains("newObject"), "declares newObject");
        check(ms.contains("preventExtensions"), "declares preventExtensions");
        check(ms.contains("put"), "declares put");
        check(ms.contains("putAll"), "declares putAll");
        check(ms.contains("remove"), "declares remove");
        check(ms.contains("removeMember"), "declares removeMember");
        check(ms.contains("seal"), "declares seal");
        check(ms.contains("setIndexedPropertiesToExternalArrayData"), "declares setIndexedPropertiesToExternalArrayData");
        check(ms.contains("setMember"), "declares setMember");
        check(ms.contains("setProto"), "declares setProto");
        check(ms.contains("setSlot"), "declares setSlot");
        check(ms.contains("size"), "declares size");
        check(ms.contains("to"), "declares to");
        check(ms.contains("toNumber"), "declares toNumber");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("translateUndefined"), "declares translateUndefined");
        check(ms.contains("unwrap"), "declares unwrap");
        check(ms.contains("unwrapArray"), "declares unwrapArray");
        check(ms.contains("values"), "declares values");
        check(ms.contains("wrap"), "declares wrap");
        check(ms.contains("wrapArray"), "declares wrapArray");
        check(ms.contains("wrapArrayLikeMe"), "declares wrapArrayLikeMe");
        check(ms.contains("wrapAsJSONCompatible"), "declares wrapAsJSONCompatible");
        check(ms.contains("wrapLikeMe"), "declares wrapLikeMe");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("GET_CONTEXT_ACC_CTXT"), "declares field GET_CONTEXT_ACC_CTXT");
        check(fs.contains("global"), "declares field global");
        check(fs.contains("jsonCompatible"), "declares field jsonCompatible");
        check(fs.contains("sobj"), "declares field sobj");
        check(fs.contains("strict"), "declares field strict");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.objects.Global"), "declares ctor(jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.ScriptObject", "jdk.nashorn.internal.objects.Global", "boolean"), "declares ctor(jdk.nashorn.internal.runtime.ScriptObject,jdk.nashorn.internal.objects.Global,boolean)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
