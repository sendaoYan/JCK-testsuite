/*
 * @test
 * @summary jdk.nashorn.internal.objects.NativeArray conformance: hierarchy and declared members via reflection.
 * @run main NativeArrayTest
 */

import java.io.File;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;

public class NativeArrayTest {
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
        Class<?> c = load("jdk.nashorn.internal.objects.NativeArray");
        check(c.getName().equals("jdk.nashorn.internal.objects.NativeArray"), "binary name");
        check(c.isInterface() == false, "is interface");
        check(c.isEnum() == false, "is enum");
        check(c.isAnnotation() == false, "is annotation");
        check(Modifier.isAbstract(c.getModifiers()) == false, "is abstract");
        check(Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers()), "public/protected");
        check(c.getSuperclass() != null && c.getSuperclass().getName().equals("jdk.nashorn.internal.runtime.ScriptObject"), "superclass jdk.nashorn.internal.runtime.ScriptObject");
        Set<String> in = new HashSet<String>();
        for (Class<?> i : c.getInterfaces()) in.add(i.getName());
        check(in.contains("jdk.nashorn.internal.runtime.OptimisticBuiltins"), "implements jdk.nashorn.internal.runtime.OptimisticBuiltins");
        Set<String> ms = new HashSet<String>();
        for (Method m : c.getDeclaredMethods()) if (!m.isSynthetic() && !m.isBridge()) ms.add(m.getName());
        check(ms.contains("$clinit$"), "declares $clinit$");
        check(ms.contains("applyEvery"), "declares applyEvery");
        check(ms.contains("asObjectArray"), "declares asObjectArray");
        check(ms.contains("assertNumeric"), "declares assertNumeric");
        check(ms.contains("bulkable"), "declares bulkable");
        check(ms.contains("compareFunction"), "declares compareFunction");
        check(ms.contains("concat"), "declares concat");
        check(ms.contains("concatToList"), "declares concatToList");
        check(ms.contains("construct"), "declares construct");
        check(ms.contains("createIteratorCallbackInvoker"), "declares createIteratorCallbackInvoker");
        check(ms.contains("defineLength"), "declares defineLength");
        check(ms.contains("defineOwnProperty"), "declares defineOwnProperty");
        check(ms.contains("every"), "declares every");
        check(ms.contains("filter"), "declares filter");
        check(ms.contains("findGetIndexMethod"), "declares findGetIndexMethod");
        check(ms.contains("findGetMethod"), "declares findGetMethod");
        check(ms.contains("findSetIndexMethod"), "declares findSetIndexMethod");
        check(ms.contains("forEach"), "declares forEach");
        check(ms.contains("getCALL_CMP"), "declares getCALL_CMP");
        check(ms.contains("getClassName"), "declares getClassName");
        check(ms.contains("getContinuousArrayDataCCE"), "declares getContinuousArrayDataCCE");
        check(ms.contains("getContinuousNonEmptyArrayDataCCE"), "declares getContinuousNonEmptyArrayDataCCE");
        check(ms.contains("getEVERY_CALLBACK_INVOKER"), "declares getEVERY_CALLBACK_INVOKER");
        check(ms.contains("getFILTER_CALLBACK_INVOKER"), "declares getFILTER_CALLBACK_INVOKER");
        check(ms.contains("getFOREACH_CALLBACK_INVOKER"), "declares getFOREACH_CALLBACK_INVOKER");
        check(ms.contains("getJOIN"), "declares getJOIN");
        check(ms.contains("getLength"), "declares getLength");
        check(ms.contains("getLinkLogic"), "declares getLinkLogic");
        check(ms.contains("getMAP_CALLBACK_INVOKER"), "declares getMAP_CALLBACK_INVOKER");
        check(ms.contains("getProtoLength"), "declares getProtoLength");
        check(ms.contains("getREDUCE_CALLBACK_INVOKER"), "declares getREDUCE_CALLBACK_INVOKER");
        check(ms.contains("getSOME_CALLBACK_INVOKER"), "declares getSOME_CALLBACK_INVOKER");
        check(ms.contains("getTO_LOCALE_STRING"), "declares getTO_LOCALE_STRING");
        check(ms.contains("hasInheritedArrayEntries"), "declares hasInheritedArrayEntries");
        check(ms.contains("hasPerInstanceAssumptions"), "declares hasPerInstanceAssumptions");
        check(ms.contains("indexOf"), "declares indexOf");
        check(ms.contains("isArray"), "declares isArray");
        check(ms.contains("join"), "declares join");
        check(ms.contains("lastIndexOf"), "declares lastIndexOf");
        check(ms.contains("length"), "declares length");
        check(ms.contains("map"), "declares map");
        check(ms.contains("pop"), "declares pop");
        check(ms.contains("popDouble"), "declares popDouble");
        check(ms.contains("popInt"), "declares popInt");
        check(ms.contains("popObject"), "declares popObject");
        check(ms.contains("push"), "declares push");
        check(ms.contains("pushObject"), "declares pushObject");
        check(ms.contains("reduce"), "declares reduce");
        check(ms.contains("reduceInner"), "declares reduceInner");
        check(ms.contains("reduceRight"), "declares reduceRight");
        check(ms.contains("reverse"), "declares reverse");
        check(ms.contains("setIsLengthNotWritable"), "declares setIsLengthNotWritable");
        check(ms.contains("setProtoLength"), "declares setProtoLength");
        check(ms.contains("shift"), "declares shift");
        check(ms.contains("slice"), "declares slice");
        check(ms.contains("slowSplice"), "declares slowSplice");
        check(ms.contains("some"), "declares some");
        check(ms.contains("sort"), "declares sort");
        check(ms.contains("splice"), "declares splice");
        check(ms.contains("toLocaleString"), "declares toLocaleString");
        check(ms.contains("toString"), "declares toString");
        check(ms.contains("unshift"), "declares unshift");
        check(ms.contains("validLength"), "declares validLength");
        Set<String> fs = new HashSet<String>();
        for (Field f : c.getDeclaredFields()) if (!f.isSynthetic()) fs.add(f.getName());
        check(fs.contains("$nasgenmap$"), "declares field $nasgenmap$");
        check(fs.contains("CALL_CMP"), "declares field CALL_CMP");
        check(fs.contains("EVERY_CALLBACK_INVOKER"), "declares field EVERY_CALLBACK_INVOKER");
        check(fs.contains("FILTER_CALLBACK_INVOKER"), "declares field FILTER_CALLBACK_INVOKER");
        check(fs.contains("FOREACH_CALLBACK_INVOKER"), "declares field FOREACH_CALLBACK_INVOKER");
        check(fs.contains("JOIN"), "declares field JOIN");
        check(fs.contains("MAP_CALLBACK_INVOKER"), "declares field MAP_CALLBACK_INVOKER");
        check(fs.contains("REDUCE_CALLBACK_INVOKER"), "declares field REDUCE_CALLBACK_INVOKER");
        check(fs.contains("SOME_CALLBACK_INVOKER"), "declares field SOME_CALLBACK_INVOKER");
        check(fs.contains("TO_LOCALE_STRING"), "declares field TO_LOCALE_STRING");
        check(hasCtor(c), "declares ctor()");
        check(hasCtor(c, "[D"), "declares ctor([D)");
        check(hasCtor(c, "[I"), "declares ctor([I)");
        check(hasCtor(c, "[J"), "declares ctor([J)");
        check(hasCtor(c, "[Ljava.lang.Object;"), "declares ctor([Ljava.lang.Object;)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.arrays.ArrayData"), "declares ctor(jdk.nashorn.internal.runtime.arrays.ArrayData)");
        check(hasCtor(c, "jdk.nashorn.internal.runtime.arrays.ArrayData", "jdk.nashorn.internal.objects.Global"), "declares ctor(jdk.nashorn.internal.runtime.arrays.ArrayData,jdk.nashorn.internal.objects.Global)");
        check(hasCtor(c, "long"), "declares ctor(long)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
