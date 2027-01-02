/*
 * @test
 * @summary JVMS 5.4.3.6: resolving a dynamically-computed call site invokes
 *          the bootstrap method with (Lookup of the site's class, name,
 *          MethodType, static args boxed as Integer/String/Class/MethodHandle),
 *          each invokedynamic instruction resolves separately (even when two
 *          instructions share one constant pool entry) and the bootstrap is
 *          not re-invoked on later executions; a bootstrap that throws a
 *          non-Error, returns null, or returns a CallSite of the wrong type
 *          yields BootstrapMethodError.  For a dynamically-computed constant
 *          the bootstrap receives (Lookup, name, Class); a non-Lookup first
 *          parameter or a value that cannot convert to the field type yields
 *          BootstrapMethodError.
 * @compile BootstrapMethodResolution.jasm
 * @run main BootstrapMethodResolutionTest
 */

import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.MethodModel;
import java.lang.classfile.constantpool.InvokeDynamicEntry;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.instruction.InvokeDynamicInstruction;
import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BootstrapMethodResolutionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static final Map<String, Integer> counts = new LinkedHashMap<>();
    static int condyCalls;

    public static String target() { return "ok"; }

    public static void voidTarget() { }

    public static CallSite bsmOk(MethodHandles.Lookup lookup, String name, MethodType type,
                                 MethodHandle mh, Object i, String s, Class<?> c, Object z)
            throws Throwable {
        counts.merge(name, 1, Integer::sum);
        check(lookup.lookupClass().getName().equals("BootstrapSites"),
                "lookup class is the site class, got " + lookup.lookupClass());
        check(type.equals(MethodType.methodType(String.class)),
                "call site type ()String, got " + type);
        check(i instanceof Integer && ((Integer) i).intValue() == 7,
                "int static arg boxed as Integer 7, got " + i);
        check("hi".equals(s), "String static arg, got " + s);
        check(c == String.class, "Class static arg String.class, got " + c);
        check(z instanceof Integer && ((Integer) z).intValue() == 0,
                "second int static arg boxed as Integer 0, got " + z);
        check(mh.type().equals(MethodType.methodType(String.class)),
                "MethodHandle static arg has type ()String, got " + mh.type());
        check("ok".equals((String) mh.invoke()),
                "MethodHandle static arg invokes target(), got " + mh);
        return new ConstantCallSite(lookup.findStatic(
                BootstrapMethodResolutionTest.class, "target", type));
    }

    public static CallSite bsmThrow(MethodHandles.Lookup lookup, String name, MethodType type) {
        throw new RuntimeException("boom");
    }

    public static CallSite bsmNull(MethodHandles.Lookup lookup, String name, MethodType type) {
        return null;
    }

    public static CallSite bsmWrongType(MethodHandles.Lookup lookup, String name, MethodType type)
            throws Throwable {
        return new ConstantCallSite(lookup.findStatic(
                BootstrapMethodResolutionTest.class, "voidTarget", MethodType.methodType(void.class)));
    }

    public static Object condyOk(MethodHandles.Lookup lookup, String name, Class<?> type) {
        condyCalls++;
        check(lookup.lookupClass().getName().equals("CondyOk"),
                "condy lookup class is CondyOk, got " + lookup.lookupClass());
        check("hello".equals(name), "condy name hello, got " + name);
        check(type == String.class, "condy type is Class<String>, got " + type);
        return "hello";
    }

    public static Object condyBadFirst(String first, String name, Class<?> type) {
        return "x";
    }

    public static Object condyWrongType(MethodHandles.Lookup lookup, String name, Class<?> type) {
        return Integer.valueOf(5);
    }

    static Object invokeStatic(String cls, String method) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            return c.getMethod(method).invoke(null);
        } catch (InvocationTargetException ite) {
            throw new AssertionError(cls + "." + method + " threw " + ite.getCause(), ite.getCause());
        }
    }

    static Throwable invokeError(String cls, String method) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            c.getMethod(method).invoke(null);
            return null;
        } catch (InvocationTargetException ite) {
            return ite.getCause();
        }
    }

    public static void main(String[] args) throws Exception {
        // Two invokedynamic instructions in call2 share one constant pool entry.
        byte[] siteBytes;
        try (InputStream in = BootstrapMethodResolutionTest.class
                .getResourceAsStream("/BootstrapSites.class")) {
            siteBytes = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(siteBytes);
        int indyEntries = 0;
        for (PoolEntry e : cm.constantPool()) {
            if (e instanceof InvokeDynamicEntry) indyEntries++;
        }
        check(indyEntries == 2, "BootstrapSites has 2 InvokeDynamic CP entries, got " + indyEntries);
        for (MethodModel mm : cm.methods()) {
            if (!mm.methodName().stringValue().equals("call2")) continue;
            List<InvokeDynamicInstruction> ops = new ArrayList<>();
            for (CodeElement ce : mm.code().orElseThrow()) {
                if (ce instanceof InvokeDynamicInstruction inv) ops.add(inv);
            }
            check(ops.size() == 2, "call2 has two invokedynamic instructions");
            check(ops.get(0).invokedynamic().asSymbol().equals(ops.get(1).invokedynamic().asSymbol()),
                    "both call2 instructions reference the same InvokeDynamic entry");
        }

        // Positive: resolution and static argument delivery.
        check("ok".equals(invokeStatic("BootstrapSites", "call1")), "call1 returns ok");
        check(counts.get("call1") == 1, "bsm invoked once for call1, got " + counts.get("call1"));
        check("ok".equals(invokeStatic("BootstrapSites", "call1")), "call1 again returns ok");
        check(counts.get("call1") == 1, "bsm not re-invoked for resolved call1");

        check("ok".equals(invokeStatic("BootstrapSites", "call2")), "call2 returns ok");
        check(counts.get("call2") == 2,
                "each of the two call2 instructions invokes bsm once, got " + counts.get("call2"));
        check("ok".equals(invokeStatic("BootstrapSites", "call2")), "call2 again returns ok");
        check(counts.get("call2") == 2, "bsm not re-invoked for resolved call2 instructions");

        // Negative call site results.
        Throwable t1 = invokeError("ThrowBsm", "call");
        check(t1 instanceof BootstrapMethodError, "throwing bsm -> BootstrapMethodError, got " + t1);
        check(t1.getCause() instanceof RuntimeException
                        && "boom".equals(t1.getCause().getMessage()),
                "BootstrapMethodError cause is the thrown RuntimeException, got " + t1.getCause());

        Throwable t2 = invokeError("NullBsm", "call");
        check(t2 instanceof BootstrapMethodError, "null result -> BootstrapMethodError, got " + t2);

        Throwable t3 = invokeError("WrongTypeBsm", "call");
        check(t3 instanceof BootstrapMethodError,
                "wrong CallSite type -> BootstrapMethodError, got " + t3);

        // Dynamically-computed constant.
        check("hello".equals(invokeStatic("CondyOk", "get")), "condy returns hello");
        check(condyCalls == 1, "condy bootstrap invoked once, got " + condyCalls);
        check("hello".equals(invokeStatic("CondyOk", "get")), "condy again returns hello");
        check(condyCalls == 1, "condy bootstrap not re-invoked");

        Throwable t4 = invokeError("CondyBadFirst", "get");
        check(t4 instanceof BootstrapMethodError,
                "condy bsm with non-Lookup first param -> BootstrapMethodError, got " + t4);

        Throwable t5 = invokeError("CondyWrongType", "get");
        check(t5 instanceof BootstrapMethodError,
                "condy result not convertible to field type -> BootstrapMethodError, got " + t5);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
