/*
 * @test
 * @summary JVMS 4.7.23: a method reference compiles to an invokedynamic
 *          instruction with a CONSTANT_InvokeDynamic entry and a
 *          BootstrapMethods attribute.  The attribute is resolved, not merely
 *          counted: bootstrap_method_ref is a CONSTANT_MethodHandle of kind 6
 *          (REF_invokeStatic) naming LambdaMetafactory.metafactory, and its
 *          three bootstrap arguments are the SAM MethodType, the impl
 *          MethodHandle (naming the exact impl method of this class) and the
 *          instantiated MethodType.  Behaviourally the lambda runs, and
 *          resolving LambdaMetafactory.metafactory through MethodHandles with
 *          the same arguments produces a CallSite whose target is a working
 *          Runnable.
 * @run main BootstrapMethodsTest
 */

import java.io.InputStream;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.attribute.BootstrapMethodsAttribute;
import java.lang.classfile.BootstrapMethodEntry;
import java.lang.classfile.constantpool.LoadableConstantEntry;
import java.lang.classfile.constantpool.MethodHandleEntry;
import java.lang.classfile.constantpool.MethodTypeEntry;
import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandleInfo;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;

public class BootstrapMethodsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    // Non-capturing method reference: the impl method is BootstrapMethodsTest.impl()V.
    static int calls;
    static void impl() { calls++; }

    static final Runnable LAMBDA = BootstrapMethodsTest::impl;

    public static void main(String[] args) throws Throwable {
        // Behavioural: the lambda body runs.
        LAMBDA.run();
        check(calls == 1, "lambda body runs (behavioral), got calls=" + calls);

        // Read this class and resolve the BootstrapMethods attribute.
        byte[] self;
        try (InputStream in = BootstrapMethodsTest.class
                .getResourceAsStream("BootstrapMethodsTest.class")) {
            self = in.readAllBytes();
        }
        ClassModel cm = ClassFile.of().parse(self);
        java.util.Optional<BootstrapMethodsAttribute> attrOpt = cm.findAttribute(Attributes.bootstrapMethods());
        check(attrOpt.isPresent(), "method-reference class has a BootstrapMethods attribute");
        BootstrapMethodsAttribute attr = attrOpt.get();
        check(attr.bootstrapMethodsSize() >= 1,
                "num_bootstrap_methods >= 1, got " + attr.bootstrapMethodsSize());

        // Locate the entry whose bootstrap method is LambdaMetafactory.metafactory.
        BootstrapMethodEntry target = null;
        for (BootstrapMethodEntry e : attr.bootstrapMethods()) {
            MethodHandleEntry bsm = e.bootstrapMethod();
            if (bsm.reference().owner().asInternalName().equals("java/lang/invoke/LambdaMetafactory")
                    && bsm.reference().name().stringValue().equals("metafactory")) {
                target = e;
                break;
            }
        }
        check(target != null, "BootstrapMethods entry names LambdaMetafactory.metafactory");

        MethodHandleEntry bsm = target.bootstrapMethod();
        check(bsm.kind() == MethodHandleInfo.REF_invokeStatic,
                "bootstrap_method_ref reference_kind is REF_invokeStatic (6), got " + bsm.kind());
        check(bsm.reference().name().stringValue().equals("metafactory"),
                "bootstrap method name is metafactory");

        // Three bootstrap arguments: SAM MethodType, impl MethodHandle, instantiated MethodType.
        java.util.List<LoadableConstantEntry> bsmArgs = target.arguments();
        check(bsmArgs.size() == 3, "LambdaMetafactory.metafactory has 3 static arguments, got " + bsmArgs.size());
        check(bsmArgs.get(0) instanceof MethodTypeEntry, "argument 0 is a CONSTANT_MethodType");
        check(bsmArgs.get(1) instanceof MethodHandleEntry, "argument 1 is a CONSTANT_MethodHandle");
        check(bsmArgs.get(2) instanceof MethodTypeEntry, "argument 2 is a CONSTANT_MethodType");
        check(((MethodTypeEntry) bsmArgs.get(0)).descriptor().stringValue().equals("()V"),
                "SAM method type is ()V, got " + ((MethodTypeEntry) bsmArgs.get(0)).descriptor().stringValue());
        check(((MethodTypeEntry) bsmArgs.get(2)).descriptor().stringValue().equals("()V"),
                "instantiated method type is ()V, got " + ((MethodTypeEntry) bsmArgs.get(2)).descriptor().stringValue());

        MethodHandleEntry implRef = (MethodHandleEntry) bsmArgs.get(1);
        check(implRef.kind() == MethodHandleInfo.REF_invokeStatic,
                "impl method handle reference_kind is REF_invokeStatic (6), got " + implRef.kind());
        check(implRef.reference().owner().asInternalName().equals("BootstrapMethodsTest"),
                "impl method handle owner is BootstrapMethodsTest, got " + implRef.reference().owner().asInternalName());
        check(implRef.reference().name().stringValue().equals("impl"),
                "impl method handle name is impl, got " + implRef.reference().name().stringValue());
        check(implRef.reference().type().stringValue().equals("()V"),
                "impl method handle descriptor is ()V, got " + implRef.reference().type().stringValue());

        // Real resolution: obtain LambdaMetafactory.metafactory through
        // MethodHandles and link a call site with the same arguments.
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle metafactory = lookup.findStatic(LambdaMetafactory.class, "metafactory",
                MethodType.methodType(CallSite.class,
                        MethodHandles.Lookup.class, String.class, MethodType.class,
                        MethodType.class, MethodHandle.class, MethodType.class));
        Method implMethod = BootstrapMethodsTest.class.getDeclaredMethod("impl");
        MethodHandle implMH = lookup.unreflect(implMethod);
        CallSite cs = (CallSite) metafactory.invoke(lookup, "run",
                MethodType.methodType(Runnable.class),   // invokedType
                MethodType.methodType(void.class),       // samMethodType (Runnable.run()V)
                implMH,                                  // implMethod
                MethodType.methodType(void.class));      // instantiatedMethodType
        check(cs != null, "metafactory resolves a non-null CallSite");
        Runnable linked = (Runnable) cs.getTarget().invoke();
        linked.run();
        check(calls == 2, "CallSite target runs the impl body (behavioral), got calls=" + calls);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
